package com.anyboard.examples.othello;

import com.anyboard.ai.Evaluator;
import com.anyboard.examples.othello.Othello.Disc;
import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;

/**
 * Judges an Othello position. Having many discs early on is bad, so this counts good squares, the
 * number of moves and the discs that the opponent can play next to.
 */
public final class OthelloEvaluator implements Evaluator<Othello.State> {

    /** Corners can never be flipped, and the squares next to them give them away. */
    private static final int[][] SQUARES = {
        {100, -25, 10, 5, 5, 10, -25, 100},
        {-25, -45, -2, -2, -2, -2, -45, -25},
        {10, -2, 3, 1, 1, 3, -2, 10},
        {5, -2, 1, 0, 0, 1, -2, 5},
        {5, -2, 1, 0, 0, 1, -2, 5},
        {10, -2, 3, 1, 1, 3, -2, 10},
        {-25, -45, -2, -2, -2, -2, -45, -25},
        {100, -25, 10, 5, 5, 10, -25, 100},
    };
    private static final int BESIDE_CORNER = -25;
    private static final int MOVE = 10;
    private static final int OPEN_DISC = 6;

    @Override
    public double evaluate(Othello.State state, int player) {
        Board<Disc> board = state.board();
        Disc mine = Disc.values()[player];
        int score = 0;
        for (Cell cell : board.cells()) {
            Disc disc = board.at(cell);
            if (disc != null) {
                int value = squareValue(board, cell) - (isOpen(board, cell) ? OPEN_DISC : 0);
                score += disc == mine ? value : -value;
            }
        }
        return score
                + MOVE * (Othello.countMoves(board, mine) - Othello.countMoves(board, mine.other()));
    }

    private static int squareValue(Board<Disc> board, Cell cell) {
        int value = SQUARES[cell.row()][cell.column()];
        if (value <= BESIDE_CORNER) {
            Cell corner = new Cell(cell.row() < 4 ? 0 : 7, cell.column() < 4 ? 0 : 7);
            // Once the corner is taken there is nothing left to give away.
            return board.isEmpty(corner) ? value : 0;
        }
        return value;
    }

    /** Whether the opponent could play next to this disc. */
    private static boolean isOpen(Board<Disc> board, Cell cell) {
        for (Direction direction : Direction.ALL) {
            if (board.isEmpty(cell.step(direction))) {
                return true;
            }
        }
        return false;
    }
}
