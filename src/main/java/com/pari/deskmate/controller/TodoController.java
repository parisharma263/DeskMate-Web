package com.pari.deskmate.controller;

import com.pari.deskmate.model.Todo;
import com.pari.deskmate.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<?> createTodo(@RequestBody TodoRequest request,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
            }
            Todo created = todoService.createTodo(
                    request.getTitle(), request.getPriority(), request.getSubject(),
                    request.getDueDate(), userDetails.getUsername()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(new TodoResponse(created));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getTodos(@RequestParam(required = false) String status,
                                      @RequestParam(required = false) String subject,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Todo> todos = todoService.getTodos(userDetails.getUsername(), status, subject);
            List<TodoResponse> response = todos.stream().map(TodoResponse::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Map<String, Long> summary = todoService.getSummary(userDetails.getUsername());
            return ResponseEntity.ok(summary);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Todo updated = todoService.toggleStatus(id, userDetails.getUsername());
            return ResponseEntity.ok(new TodoResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editTodo(@PathVariable Long id,
                                      @RequestBody TodoRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Todo updated = todoService.editTodo(
                    id, request.getTitle(), request.getPriority(), request.getSubject(),
                    request.getDueDate(), userDetails.getUsername()
            );
            return ResponseEntity.ok(new TodoResponse(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            todoService.deleteTodo(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "Todo deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}

// Internal DTOs for TodoController
class TodoRequest {
    private String title;
    private String priority;
    private String subject;
    private LocalDate dueDate;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}

class TodoResponse {
    private Long id;
    private String title;
    private Boolean isCompleted;
    private String priority;
    private String subject;
    private LocalDate dueDate;
    private LocalDateTime createdAt;

    public TodoResponse(Todo todo) {
        this.id = todo.getId();
        this.title = todo.getTitle();
        this.isCompleted = todo.getIsCompleted();
        this.priority = todo.getPriority();
        this.subject = todo.getSubject();
        this.dueDate = todo.getDueDate();
        this.createdAt = todo.getCreatedAt();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Boolean getIsCompleted() { return isCompleted; }
    public String getPriority() { return priority; }
    public String getSubject() { return subject; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
