package com.pari.deskmate.service;

import com.pari.deskmate.model.Board;
import com.pari.deskmate.model.BoardColumn;
import com.pari.deskmate.repository.BoardColumnRepository;
import com.pari.deskmate.repository.BoardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardColumnService {

    private final BoardColumnRepository columnRepository;
    private final BoardRepository boardRepository;

    public BoardColumnService(BoardColumnRepository columnRepository, BoardRepository boardRepository) {
        this.columnRepository = columnRepository;
        this.boardRepository = boardRepository;
    }

    private Board getBoardIfOwner(Long boardId, String userEmail) {
        return boardRepository.findById(boardId)
                .filter(board -> board.getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Board not found or access denied"));
    }

    private BoardColumn getColumnIfOwner(Long columnId, String userEmail) {
        return columnRepository.findById(columnId)
                .filter(col -> col.getBoard().getUser().getEmail().equals(userEmail))
                .orElseThrow(() -> new RuntimeException("Column not found or access denied"));
    }

    public BoardColumn createColumn(Long boardId, String title, Integer position, String userEmail) {
        Board board = getBoardIfOwner(boardId, userEmail);

        BoardColumn column = new BoardColumn();
        column.setTitle(title);
        column.setPosition(position != null ? position : 0); // Default to 0 if not provided
        column.setBoard(board);

        return columnRepository.save(column);
    }

    public List<BoardColumn> getColumns(Long boardId, String userEmail) {
        Board board = getBoardIfOwner(boardId, userEmail);
        return columnRepository.findByBoardOrderByPosition(board);
    }

    public BoardColumn renameColumn(Long columnId, String newTitle, String userEmail) {
        BoardColumn column = getColumnIfOwner(columnId, userEmail);
        column.setTitle(newTitle);
        return columnRepository.save(column);
    }

    public void deleteColumn(Long columnId, String userEmail) {
        BoardColumn column = getColumnIfOwner(columnId, userEmail);
        columnRepository.delete(column);
    }

    public BoardColumn reorderColumn(Long columnId, Integer newPosition, String userEmail) {
        BoardColumn column = getColumnIfOwner(columnId, userEmail);
        column.setPosition(newPosition);
        return columnRepository.save(column);
    }
}
