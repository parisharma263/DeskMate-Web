package com.pari.deskmate.repository;

import com.pari.deskmate.model.Note;
import com.pari.deskmate.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // Gets all notes for a user, pinned notes first, then ordered by newest first
    List<Note> findByUserOrderByIsPinnedDescCreatedAtDesc(User user);

    // Using @Query to ensure the OR condition is strictly bounded by the specific User.
    // Without this custom query, Spring Data might interpret the method as:
    // (user = ? AND title LIKE ?) OR (content LIKE ?) -> leaking other users' notes!
    @Query("SELECT n FROM Note n WHERE n.user = :user AND (n.title LIKE %:title% OR n.content LIKE %:content%)")
    List<Note> findByUserAndTitleContainingOrContentContaining(
            @Param("user") User user, 
            @Param("title") String title, 
            @Param("content") String content
    );

    // Gets only pinned notes for a user
    List<Note> findByUserAndIsPinnedTrue(User user);
    
    long countByUser(User user);
}
