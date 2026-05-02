package com.pari.deskmate.repository;

import com.pari.deskmate.model.BoardColumn;
import com.pari.deskmate.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByBoardColumnOrderByPosition(BoardColumn boardColumn);
    List<Card> findByBoardColumn_Board_Id(Long boardId);
}
