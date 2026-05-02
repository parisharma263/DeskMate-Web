package com.pari.deskmate.repository;

import com.pari.deskmate.model.Board;
import com.pari.deskmate.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {
    List<Board> findByUser(User user);
    
    long countByUser(User user);
}
