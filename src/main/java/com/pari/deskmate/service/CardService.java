package com.pari.deskmate.service;

import com.pari.deskmate.model.BoardColumn;
import com.pari.deskmate.model.Card;
import com.pari.deskmate.repository.BoardColumnRepository;
import com.pari.deskmate.repository.CardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final BoardColumnRepository columnRepository;

    public CardService(CardRepository cardRepository, BoardColumnRepository columnRepository) {
        this.cardRepository = cardRepository;
        this.columnRepository = columnRepository;
    }

    private BoardColumn getColumnIfOwner(Long columnId, String userEmail) {
        return columnRepository.findById(columnId)
                .filter(col -> col.getBoard().getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Column not found or access denied"));
    }

    private Card getCardIfOwner(Long cardId, String userEmail) {
        return cardRepository.findById(cardId)
                .filter(card -> card.getBoardColumn().getBoard().getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Card not found or access denied"));
    }

    public Card createCard(Long columnId, String title, String description, String color, Integer position, java.time.LocalDate dueDate, String priority, String userEmail) {
        BoardColumn column = getColumnIfOwner(columnId, userEmail);

        Card card = new Card();
        card.setTitle(title);
        card.setDescription(description);
        card.setColor(color);
        card.setPosition(position != null ? position : 0);
        card.setDueDate(dueDate);
        card.setPriority(priority);
        card.setBoardColumn(column);

        return cardRepository.save(card);
    }

    public List<Card> getCards(Long columnId, String userEmail) {
        BoardColumn column = getColumnIfOwner(columnId, userEmail);
        return cardRepository.findByBoardColumnOrderByPosition(column);
    }

    public Card editCard(Long cardId, String title, String description, String color, java.time.LocalDate dueDate, String priority, String userEmail) {
        Card card = getCardIfOwner(cardId, userEmail);
        
        if (title != null) card.setTitle(title);
        if (description != null) card.setDescription(description);
        if (color != null) card.setColor(color);
        if (dueDate != null) card.setDueDate(dueDate);
        if (priority != null) card.setPriority(priority);
        
        return cardRepository.save(card);
    }

    public void deleteCard(Long cardId, String userEmail) {
        Card card = getCardIfOwner(cardId, userEmail);
        cardRepository.delete(card);
    }

    public Card moveCard(Long cardId, Long newColumnId, String userEmail) {
        Card card = getCardIfOwner(cardId, userEmail);
        BoardColumn newColumn = getColumnIfOwner(newColumnId, userEmail); // Ensure ownership of the destination column
        
        card.setBoardColumn(newColumn);
        return cardRepository.save(card);
    }

    public Card reorderCard(Long cardId, Integer newPosition, String userEmail) {
        Card card = getCardIfOwner(cardId, userEmail);
        card.setPosition(newPosition);
        return cardRepository.save(card);
    }
}
