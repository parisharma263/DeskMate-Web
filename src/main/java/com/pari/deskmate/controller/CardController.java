package com.pari.deskmate.controller;

import com.pari.deskmate.model.Card;
import com.pari.deskmate.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/api/columns/{columnId}/cards")
    public ResponseEntity<?> createCard(@PathVariable Long columnId,
                                        @RequestBody CardRequest request,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
            }
            Card created = cardService.createCard(
                    columnId, request.getTitle(), request.getDescription(), request.getColor(),
                    request.getPosition(), request.getDueDate(), request.getPriority(), userDetails.getUsername()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(new CardResponse(created));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/api/columns/{columnId}/cards")
    public ResponseEntity<?> getCardsByColumn(@PathVariable Long columnId,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        try {
            java.util.List<Card> cards = cardService.getCards(columnId, userDetails.getUsername());
            java.util.List<CardResponse> response = cards.stream()
                    .map(CardResponse::new)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/cards/{id}")
    public ResponseEntity<?> editCard(@PathVariable Long id,
                                      @RequestBody CardRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Card updated = cardService.editCard(
                    id, request.getTitle(), request.getDescription(), request.getColor(), 
                    request.getDueDate(), request.getPriority(), userDetails.getUsername()
            );
            return ResponseEntity.ok(new CardResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/cards/{id}")
    public ResponseEntity<?> deleteCard(@PathVariable Long id,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            cardService.deleteCard(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "Card deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/cards/{id}/move")
    public ResponseEntity<?> moveCard(@PathVariable Long id,
                                      @RequestBody MoveCardRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getNewColumnId() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "newColumnId is required"));
            }
            Card updated = cardService.moveCard(id, request.getNewColumnId(), userDetails.getUsername());
            return ResponseEntity.ok(new CardResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/cards/{id}/reorder")
    public ResponseEntity<?> reorderCard(@PathVariable Long id,
                                         @RequestBody CardRequest request,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getPosition() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Position is required"));
            }
            Card updated = cardService.reorderCard(id, request.getPosition(), userDetails.getUsername());
            return ResponseEntity.ok(new CardResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}

// Internal DTOs for CardController
class CardRequest {
    private String title;
    private String description;
    private String color;
    private Integer position;
    private java.time.LocalDate dueDate;
    private String priority;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
    public java.time.LocalDate getDueDate() { return dueDate; }
    public void setDueDate(java.time.LocalDate dueDate) { this.dueDate = dueDate; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}

class MoveCardRequest {
    private Long newColumnId;
    public Long getNewColumnId() { return newColumnId; }
    public void setNewColumnId(Long newColumnId) { this.newColumnId = newColumnId; }
}

class CardResponse {
    private Long id;
    private String title;
    private String description;
    private String color;
    private Integer position;
    private Long columnId;
    private java.time.LocalDate dueDate;
    private String priority;

    public CardResponse(Card card) {
        this.id = card.getId();
        this.title = card.getTitle();
        this.description = card.getDescription();
        this.color = card.getColor();
        this.position = card.getPosition();
        this.columnId = card.getBoardColumn() != null ? card.getBoardColumn().getId() : null;
        this.dueDate = card.getDueDate();
        this.priority = card.getPriority();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getColor() { return color; }
    public Integer getPosition() { return position; }
    public Long getColumnId() { return columnId; }
    public java.time.LocalDate getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
}
