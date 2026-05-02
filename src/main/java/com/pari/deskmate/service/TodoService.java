package com.pari.deskmate.service;

import com.pari.deskmate.model.Todo;
import com.pari.deskmate.model.User;
import com.pari.deskmate.repository.TodoRepository;
import com.pari.deskmate.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public TodoService(TodoRepository todoRepository, UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Todo getTodoIfOwner(Long todoId, String userEmail) {
        return todoRepository.findById(todoId)
                .filter(todo -> todo.getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
    }

    public Todo createTodo(String title, String priority, String subject, LocalDate dueDate, String userEmail) {
        User user = getUser(userEmail);

        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setPriority(priority != null ? priority : "MEDIUM");
        todo.setSubject(subject);
        todo.setDueDate(dueDate);
        todo.setUser(user);

        return todoRepository.save(todo);
    }

    public List<Todo> getTodos(String userEmail, String status, String subject) {
        User user = getUser(userEmail);

        // Filter by subject
        if (subject != null && !subject.trim().isEmpty()) {
            return todoRepository.findByUserAndSubjectIgnoreCase(user, subject);
        }

        // Filter by status
        if ("pending".equalsIgnoreCase(status)) {
            return todoRepository.findByUserAndIsCompletedFalseOrderByDueDateAsc(user);
        } else if ("completed".equalsIgnoreCase(status)) {
            // Use streams since we didn't define a specific repository method for this
            return todoRepository.findByUserOrderByDueDateAsc(user).stream()
                    .filter(t -> Boolean.TRUE.equals(t.getIsCompleted()))
                    .collect(Collectors.toList());
        }

        // Return all
        return todoRepository.findByUserOrderByDueDateAsc(user);
    }

    @Transactional
    public Todo toggleStatus(Long todoId, String userEmail) {
        Todo todo = getTodoIfOwner(todoId, userEmail);
        todo.setIsCompleted(todo.getIsCompleted() != null ? !todo.getIsCompleted() : true);
        return todoRepository.save(todo);
    }

    public Todo editTodo(Long todoId, String title, String priority, String subject, LocalDate dueDate, String userEmail) {
        Todo todo = getTodoIfOwner(todoId, userEmail);

        if (title != null) todo.setTitle(title);
        if (priority != null) todo.setPriority(priority);
        if (subject != null) todo.setSubject(subject);
        if (dueDate != null) todo.setDueDate(dueDate);

        return todoRepository.save(todo);
    }

    public void deleteTodo(Long todoId, String userEmail) {
        Todo todo = getTodoIfOwner(todoId, userEmail);
        todoRepository.delete(todo);
    }

    public Map<String, Long> getSummary(String userEmail) {
        User user = getUser(userEmail);
        long pending = todoRepository.countByUserAndIsCompletedFalse(user);
        long overdue = todoRepository.countByUserAndDueDateBeforeAndIsCompletedFalse(user, LocalDate.now());

        return Map.of("pending", pending, "overdue", overdue);
    }
}
