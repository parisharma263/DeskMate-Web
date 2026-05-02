package com.pari.deskmate.service;

import com.pari.deskmate.model.FileAttachment;
import com.pari.deskmate.model.Note;
import com.pari.deskmate.model.User;
import com.pari.deskmate.repository.FileAttachmentRepository;
import com.pari.deskmate.repository.NoteRepository;
import com.pari.deskmate.repository.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileService {

    private final FileAttachmentRepository fileRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final Path storageLocation = Paths.get("uploads");

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" // DOCX
    );

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    public FileService(FileAttachmentRepository fileRepository, NoteRepository noteRepository, UserRepository userRepository) {
        this.fileRepository = fileRepository;
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        try {
            Files.createDirectories(storageLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    private User getUser(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public FileAttachment uploadFile(MultipartFile file, Long noteId, String userEmail) throws IOException {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("FILE_TOO_LARGE");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("INVALID_FILE_TYPE");
        }

        User user = getUser(userEmail);
        Note note = null;

        if (noteId != null) {
            note = noteRepository.findById(noteId)
                    .filter(n -> n.getUser().getEmail().equals(userEmail))
                    .orElseThrow(() -> new RuntimeException("Note not found or access denied"));
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            originalFilename = "unknown_file";
        }
        
        String extension = "";
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFilename.substring(lastDotIndex);
        }

        String storedFileName = UUID.randomUUID().toString() + extension;
        Path targetLocation = storageLocation.resolve(storedFileName);

        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        FileAttachment attachment = new FileAttachment();
        attachment.setFileName(originalFilename);
        attachment.setStoredFileName(storedFileName);
        attachment.setFileType(contentType);
        attachment.setFileSize(file.getSize());
        attachment.setFilePath(targetLocation.toString());
        attachment.setUser(user);
        attachment.setNote(note);

        return fileRepository.save(attachment);
    }

    public Resource downloadFile(Long fileId, String userEmail) throws MalformedURLException {
        FileAttachment attachment = getFileMetadata(fileId, userEmail);

        Path filePath = storageLocation.resolve(attachment.getStoredFileName()).normalize();
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new RuntimeException("File not found on server storage");
        }
    }

    public FileAttachment getFileMetadata(Long fileId, String userEmail) {
        return fileRepository.findById(fileId)
                .filter(f -> f.getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("File metadata not found or access denied"));
    }

    public void deleteFile(Long fileId, String userEmail) throws IOException {
        FileAttachment attachment = getFileMetadata(fileId, userEmail);

        Path filePath = storageLocation.resolve(attachment.getStoredFileName()).normalize();
        Files.deleteIfExists(filePath);

        fileRepository.delete(attachment);
    }

    public List<FileAttachment> getFilesByNote(Long noteId, String userEmail) {
        Note note = noteRepository.findById(noteId)
                .filter(n -> n.getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Note not found or access denied"));
                
        return fileRepository.findByNote(note);
    }
}
