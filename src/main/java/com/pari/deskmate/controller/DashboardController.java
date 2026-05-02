package com.pari.deskmate.controller;

import com.pari.deskmate.model.User;
import com.pari.deskmate.repository.BoardRepository;
import com.pari.deskmate.repository.NoteRepository;
import com.pari.deskmate.repository.TodoRepository;
import com.pari.deskmate.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final BoardRepository boardRepository;
    private final NoteRepository noteRepository;
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public DashboardController(BoardRepository boardRepository, NoteRepository noteRepository,
                               TodoRepository todoRepository, UserRepository userRepository) {
        this.boardRepository = boardRepository;
        this.noteRepository = noteRepository;
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getDashboardSummary(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            long totalBoards = boardRepository.countByUser(user);
            long totalNotes = noteRepository.countByUser(user);
            long pendingTodos = todoRepository.countByUserAndIsCompletedFalse(user);
            long overdueTodos = todoRepository.countByUserAndDueDateBeforeAndIsCompletedFalse(user, LocalDate.now());

            Map<String, Long> summary = new HashMap<>();
            summary.put("totalBoards", totalBoards);
            summary.put("totalNotes", totalNotes);
            summary.put("pendingTodos", pendingTodos);
            summary.put("overdueTodos", overdueTodos);

            return ResponseEntity.ok(summary);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        }
    }
}
