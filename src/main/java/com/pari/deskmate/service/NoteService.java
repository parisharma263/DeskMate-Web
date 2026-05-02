package com.pari.deskmate.service;

import com.pari.deskmate.model.Note;
import com.pari.deskmate.model.User;
import com.pari.deskmate.repository.NoteRepository;
import com.pari.deskmate.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public NoteService(NoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Note getNoteIfOwner(Long noteId, String userEmail) {
        return noteRepository.findById(noteId)
                .filter(note -> note.getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Note not found or access denied"));
    }

    public Note createNote(String title, String content, String tags, String userEmail) {
        User user = getUser(userEmail);

        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setTags(tags);
        note.setUser(user);

        return noteRepository.save(note);
    }

    public List<Note> getNotes(String userEmail, String search) {
        User user = getUser(userEmail);

        if (search != null && !search.trim().isEmpty()) {
            return noteRepository.findByUserAndTitleContainingOrContentContaining(user, search, search);
        }

        // Return all notes, naturally ordered by pinned state first, then created date
        return noteRepository.findByUserOrderByIsPinnedDescCreatedAtDesc(user);
    }

    public Note getNoteById(Long noteId, String userEmail) {
        return getNoteIfOwner(noteId, userEmail);
    }

    public Note updateNote(Long noteId, String title, String content, String tags, String userEmail) {
        Note note = getNoteIfOwner(noteId, userEmail);
        
        if (title != null) note.setTitle(title);
        if (content != null) note.setContent(content);
        if (tags != null) note.setTags(tags);
        
        return noteRepository.save(note);
    }

    public void deleteNote(Long noteId, String userEmail) {
        Note note = getNoteIfOwner(noteId, userEmail);
        noteRepository.delete(note);
    }

    public Note togglePin(Long noteId, String userEmail) {
        Note note = getNoteIfOwner(noteId, userEmail);
        // Toggle the boolean pin value
        note.setIsPinned(note.getIsPinned() != null ? !note.getIsPinned() : true);
        return noteRepository.save(note);
    }
}
