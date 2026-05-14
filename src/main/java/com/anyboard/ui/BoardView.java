package com.anyboard.ui;

import com.anyboard.game.Cell;
import java.awt.Color;
import java.util.List;

/**
 * Tells {@link GameWindow} how to show a game on a grid. It only translates: what is on a cell, and
 * which cells to click for a move.
 */
public interface BoardView<S, M> {

    int rows();

    int columns();

    /** What to draw on a cell, or {@code null} to leave it empty. */
    Token tokenAt(S state, Cell cell);

    /**
     * The cells to click, in order, to make a move: one cell to put a piece down, two to move a
     * piece from one cell to another, more for a move with several steps.
     *
     * <p>If several moves need the same clicks, the window asks which one was meant.
     */
    List<Cell> clicks(M move);

    default String playerName(int player) {
        return "Player " + (player + 1);
    }

    default Color cellColor(Cell cell) {
        return (cell.row() + cell.column()) % 2 == 0 ? new Color(43, 134, 62) : new Color(39, 125, 57);
    }
}
