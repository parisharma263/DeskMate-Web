package com.pari.deskmate.controller;

import com.pari.deskmate.model.BoardColumn;
import com.pari.deskmate.service.BoardColumnService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class BoardColumnController {

    private final BoardColumnService columnService;

    public BoardColumnController(BoardColumnService columnService) {
        this.columnService = columnService;
    }

    @PostMapping("/api/boards/{boardId}/columns")
    public ResponseEntity<?> createColumn(@PathVariable Long boardId,
                                          @RequestBody ColumnRequest request,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
            }
            BoardColumn created = columnService.createColumn(boardId, request.getTitle(), request.getPosition(), userDetails.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(new ColumnResponse(created));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/api/boards/{boardId}/columns")
    public ResponseEntity<?> getColumns(@PathVariable Long boardId,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<BoardColumn> columns = columnService.getColumns(boardId, userDetails.getUsername());
            List<ColumnResponse> response = columns.stream()
                    .map(ColumnResponse::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/columns/{id}")
    public ResponseEntity<?> renameColumn(@PathVariable Long id,
                                          @RequestBody ColumnRequest request,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
            }
            BoardColumn updated = columnService.renameColumn(id, request.getTitle(), userDetails.getUsername());
            return ResponseEntity.ok(new ColumnResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/columns/{id}")
    public ResponseEntity<?> deleteColumn(@PathVariable Long id,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            columnService.deleteColumn(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "Column deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/columns/{id}/reorder")
    public ResponseEntity<?> reorderColumn(@PathVariable Long id,
                                           @RequestBody ColumnRequest request,
                                           @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getPosition() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Position is required"));
            }
            BoardColumn updated = columnService.reorderColumn(id, request.getPosition(), userDetails.getUsername());
            return ResponseEntity.ok(new ColumnResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}

// Internal DTOs for the BoardColumnController
class ColumnRequest {
    private String title;
    private Integer position;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
}

class ColumnResponse {
    private Long id;
    private String title;
    private Integer position;
    private Long boardId;

    public ColumnResponse(BoardColumn column) {
        this.id = column.getId();
        this.title = column.getTitle();
        this.position = column.getPosition();
        this.boardId = column.getBoard() != null ? column.getBoard().getId() : null;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Integer getPosition() { return position; }
    public Long getBoardId() { return boardId; }
}
