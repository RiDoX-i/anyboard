package com.anyboard.examples.tictactoe;

import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;
import com.anyboard.game.Game;
import java.util.List;

/** Tic-tac-toe: the smallest complete example. A move is the cell to mark. */
public final class TicTacToe implements Game<TicTacToe.State, Cell> {

    public enum Mark {
        X,
        O;

        Mark other() {
            return this == X ? O : X;
        }
    }

    /** The winner is {@code null} as long as nobody has three in a row. */
    public record State(Board<Mark> board, Mark turn, Mark winner) {

        @Override
        public String toString() {
            return board.toString();
        }
    }

    @Override
    public State start() {
        return new State(Board.empty(3, 3), Mark.X, null);
    }

    @Override
    public int playerToMove(State state) {
        return state.turn().ordinal();
    }

    @Override
    public List<Cell> legalMoves(State state) {
        return state.winner() != null ? List.of() : state.board().emptyCells();
    }

    @Override
    public State play(State state, Cell cell) {
        Mark mark = state.turn();
        Board<Mark> board = state.board().with(cell, mark);
        return new State(board, mark.other(), completesLine(board, cell) ? mark : null);
    }

    @Override
    public double result(State state, int player) {
        if (state.winner() == null) {
            return 0.5;
        }
        return state.winner().ordinal() == player ? 1 : 0;
    }

    private static boolean completesLine(Board<Mark> board, Cell cell) {
        for (Direction direction : Direction.LINES) {
            if (board.lineLength(cell, direction) == 3) {
                return true;
            }
        }
        return false;
    }
}
