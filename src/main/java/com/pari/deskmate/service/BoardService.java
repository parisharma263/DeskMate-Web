package com.pari.deskmate.service;

import com.pari.deskmate.model.Board;
import com.pari.deskmate.model.User;
import com.pari.deskmate.repository.BoardRepository;
import com.pari.deskmate.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final com.pari.deskmate.repository.BoardColumnRepository columnRepository;
    private final com.pari.deskmate.repository.CardRepository cardRepository;

    public BoardService(BoardRepository boardRepository, UserRepository userRepository,
                        com.pari.deskmate.repository.BoardColumnRepository columnRepository,
                        com.pari.deskmate.repository.CardRepository cardRepository) {
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
        this.columnRepository = columnRepository;
        this.cardRepository = cardRepository;
    }

    public Board createBoard(String title, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Board board = new Board();
        board.setTitle(title);
        board.setUser(user);
        
        return boardRepository.save(board);
    }

    public List<Board> getBoardsByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return boardRepository.findByUser(user);
    }

    public boolean deleteBoard(Long boardId, String userEmail) {
        Optional<Board> optionalBoard = boardRepository.findById(boardId);
        if (optionalBoard.isPresent()) {
            Board board = optionalBoard.get();
            // Verify ownership
            if (board.getUser().getEmail().equals(userEmail)) {
                boardRepository.delete(board);
                return true;
            }
        }
        return false;
    }

    public Board renameBoard(Long boardId, String newTitle, String userEmail) {
        Optional<Board> optionalBoard = boardRepository.findById(boardId);
        if (optionalBoard.isPresent()) {
            Board board = optionalBoard.get();
            // Verify ownership
            if (board.getUser().getEmail().equals(userEmail)) {
                board.setTitle(newTitle);
                return boardRepository.save(board);
            }
        }
        return null;
    }

    public java.util.Map<String, Object> getFullBoard(Long boardId, String userEmail) {
        Optional<Board> optionalBoard = boardRepository.findById(boardId);
        if (optionalBoard.isEmpty()) return null;
        Board board = optionalBoard.get();
        if (!board.getUser().getEmail().equals(userEmail)) return null;

        List<com.pari.deskmate.model.BoardColumn> columns = columnRepository.findByBoard_IdOrderByPosition(boardId);
        List<com.pari.deskmate.model.Card> cards = cardRepository.findByBoardColumn_Board_Id(boardId);

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("id", board.getId());
        response.put("title", board.getTitle());

        List<java.util.Map<String, Object>> columnsList = new java.util.ArrayList<>();
        for (com.pari.deskmate.model.BoardColumn col : columns) {
            java.util.Map<String, Object> colMap = new java.util.HashMap<>();
            colMap.put("id", col.getId());
            colMap.put("title", col.getTitle());
            colMap.put("position", col.getPosition());

            List<java.util.Map<String, Object>> cardsList = new java.util.ArrayList<>();
            for (com.pari.deskmate.model.Card card : cards) {
                if (card.getBoardColumn().getId().equals(col.getId())) {
                    java.util.Map<String, Object> cardMap = new java.util.HashMap<>();
                    cardMap.put("id", card.getId());
                    cardMap.put("title", card.getTitle());
                    cardMap.put("description", card.getDescription());
                    cardMap.put("position", card.getPosition());
                    cardMap.put("color", card.getColor());
                    cardMap.put("dueDate", card.getDueDate() != null ? card.getDueDate().toString() : null);
                    cardMap.put("priority", card.getPriority());
                    cardsList.add(cardMap);
                }
            }
            colMap.put("cards", cardsList);
            columnsList.add(colMap);
        }
        response.put("columns", columnsList);

        return response;
    }
}
