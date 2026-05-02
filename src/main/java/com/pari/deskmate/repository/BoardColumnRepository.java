package com.pari.deskmate.repository;

import com.pari.deskmate.model.Board;
import com.pari.deskmate.model.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {
    List<BoardColumn> findByBoardOrderByPosition(Board board);
    List<BoardColumn> findByBoard_IdOrderByPosition(Long boardId);
}
