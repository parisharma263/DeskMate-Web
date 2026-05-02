package com.pari.deskmate.controller;

import com.pari.deskmate.model.FileAttachment;
import com.pari.deskmate.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/files/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "noteId", required = false) Long noteId,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            FileAttachment attachment = fileService.uploadFile(file, noteId, userDetails.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(new FileResponse(attachment));
        } catch (IllegalArgumentException e) {
            if ("FILE_TOO_LARGE".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("message", "File size exceeds 5MB limit"));
            } else if ("INVALID_FILE_TYPE".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid file type. Only PDF, JPG, PNG, and DOCX are allowed."));
            }
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (RuntimeException | IOException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/files/{id}/download")
    public ResponseEntity<?> downloadFile(@PathVariable Long id,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            FileAttachment metadata = fileService.getFileMetadata(id, userDetails.getUsername());
            Resource resource = fileService.downloadFile(id, userDetails.getUsername());

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(metadata.getFileType() != null ? metadata.getFileType() : "application/octet-stream"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + metadata.getFileName() + "\"")
                    .body(resource);
        } catch (RuntimeException | MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/files/{id}")
    public ResponseEntity<?> deleteFile(@PathVariable Long id,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            fileService.deleteFile(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "File deleted successfully"));
        } catch (RuntimeException | IOException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/notes/{noteId}/files")
    public ResponseEntity<?> getFilesByNote(@PathVariable Long noteId,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<FileAttachment> files = fileService.getFilesByNote(noteId, userDetails.getUsername());
            List<FileResponse> response = files.stream().map(FileResponse::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}

// Internal DTOs
class FileResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private Long noteId;
    private LocalDateTime uploadedAt;

    public FileResponse(FileAttachment file) {
        this.id = file.getId();
        this.fileName = file.getFileName();
        this.fileType = file.getFileType();
        this.fileSize = file.getFileSize();
        this.noteId = file.getNote() != null ? file.getNote().getId() : null;
        this.uploadedAt = file.getUploadedAt();
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getFileType() { return fileType; }
    public Long getFileSize() { return fileSize; }
    public Long getNoteId() { return noteId; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
}
