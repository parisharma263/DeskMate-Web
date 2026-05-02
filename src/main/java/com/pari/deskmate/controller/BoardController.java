package com.pari.deskmate.controller;

import com.pari.deskmate.model.Board;
import com.pari.deskmate.service.BoardService;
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
@RequestMapping("/api/boards")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @PostMapping
    public ResponseEntity<?> createBoard(@RequestBody BoardRequest request,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
        }
        Board createdBoard = boardService.createBoard(request.getTitle(), userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(new BoardResponse(createdBoard));
    }

    @GetMapping
    public ResponseEntity<List<BoardResponse>> getBoards(@AuthenticationPrincipal UserDetails userDetails) {
        List<Board> boards = boardService.getBoardsByUser(userDetails.getUsername());
        
        // Map to Response DTO to prevent leaking the full User entity (and their password hash)
        List<BoardResponse> response = boards.stream()
                .map(BoardResponse::new)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBoard(@PathVariable Long id,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        boolean deleted = boardService.deleteBoard(id, userDetails.getUsername());
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Board deleted successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Board not found or access denied"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> renameBoard(@PathVariable Long id,
                                         @RequestBody BoardRequest request,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
        }
        
        Board updatedBoard = boardService.renameBoard(id, request.getTitle(), userDetails.getUsername());
        if (updatedBoard != null) {
            return ResponseEntity.ok(new BoardResponse(updatedBoard));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Board not found or access denied"));
        }
    }

    @GetMapping("/{id}/full")
    public ResponseEntity<?> getFullBoard(@PathVariable Long id,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        Map<String, Object> fullBoard = boardService.getFullBoard(id, userDetails.getUsername());
        if (fullBoard != null) {
            return ResponseEntity.ok(fullBoard);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Board not found or access denied"));
        }
    }
}

// Internal DTOs for the BoardController
class BoardRequest {
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

class BoardResponse {
    private Long id;
    private String title;
    private LocalDateTime createdAt;

    public BoardResponse(Board board) {
        this.id = board.getId();
        this.title = board.getTitle();
        this.createdAt = board.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
