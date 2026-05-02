package com.pari.deskmate.repository;

import com.pari.deskmate.model.Todo;
import com.pari.deskmate.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByUserOrderByDueDateAsc(User user);

    List<Todo> findByUserAndIsCompletedFalseOrderByDueDateAsc(User user);

    List<Todo> findByUserAndSubjectIgnoreCase(User user, String subject);

    long countByUserAndIsCompletedFalse(User user);

    long countByUserAndDueDateBeforeAndIsCompletedFalse(User user, LocalDate date);
}
