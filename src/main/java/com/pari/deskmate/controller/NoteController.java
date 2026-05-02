package com.pari.deskmate.controller;

import com.pari.deskmate.model.Note;
import com.pari.deskmate.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public ResponseEntity<?> createNote(@RequestBody NoteRequest request,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Note created = noteService.createNote(
                    request.getTitle(), request.getContent(), request.getTags(), userDetails.getUsername()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(new NoteResponse(created));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getNotes(@RequestParam(required = false) String search,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Note> notes = noteService.getNotes(userDetails.getUsername(), search);
            List<NoteResponse> response = notes.stream()
                    .map(NoteResponse::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getNote(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Note note = noteService.getNoteById(id, userDetails.getUsername());
            return ResponseEntity.ok(new NoteResponse(note));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id,
                                        @RequestBody NoteRequest request,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Note updated = noteService.updateNote(
                    id, request.getTitle(), request.getContent(), request.getTags(), userDetails.getUsername()
            );
            return ResponseEntity.ok(new NoteResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            noteService.deleteNote(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "Note deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<?> togglePin(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Note updated = noteService.togglePin(id, userDetails.getUsername());
            return ResponseEntity.ok(new NoteResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}

// Internal DTOs for NoteController
class NoteRequest {
    private String title;
    private String content;
    private String tags;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
}

class NoteResponse {
    private Long id;
    private String title;
    private String content;
    private Boolean isPinned;
    private String tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public NoteResponse(Note note) {
        this.id = note.getId();
        this.title = note.getTitle();
        this.content = note.getContent();
        this.isPinned = note.getIsPinned();
        this.tags = note.getTags();
        this.createdAt = note.getCreatedAt();
        this.updatedAt = note.getUpdatedAt();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Boolean getIsPinned() { return isPinned; }
    public String getTags() { return tags; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
