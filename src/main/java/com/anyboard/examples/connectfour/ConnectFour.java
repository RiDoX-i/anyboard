package com.anyboard.examples.connectfour;

import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;
import com.anyboard.game.Game;
import java.util.ArrayList;
import java.util.List;

/** Connect Four. A move is the cell where the disc lands, one for each column that has room. */
public final class ConnectFour implements Game<ConnectFour.State, Cell> {

    static final int ROWS = 6;
    static final int COLUMNS = 7;
    static final int GOAL = 4;

    public enum Disc {
        RED("x"),
        YELLOW("o");

        private final String symbol;

        Disc(String symbol) {
            this.symbol = symbol;
        }

        public Disc other() {
            return this == RED ? YELLOW : RED;
        }

        @Override
        public String toString() {
            return symbol;
        }
    }

    /** The winner is {@code null} as long as nobody has four in a row. */
    public record State(Board<Disc> board, Disc turn, Disc winner) {

        @Override
        public String toString() {
            return board.toString();
        }
    }

    @Override
    public State start() {
        return new State(Board.empty(ROWS, COLUMNS), Disc.RED, null);
    }

    @Override
    public int playerToMove(State state) {
        return state.turn().ordinal();
    }

    @Override
    public List<Cell> legalMoves(State state) {
        List<Cell> moves = new ArrayList<>();
        if (state.winner() != null) {
            return moves;
        }
        for (int column = 0; column < COLUMNS; column++) {
            for (int row = ROWS - 1; row >= 0; row--) {
                Cell cell = new Cell(row, column);
                if (state.board().isEmpty(cell)) {
                    moves.add(cell);
                    break;
                }
            }
        }
        return moves;
    }

    @Override
    public State play(State state, Cell cell) {
        Disc disc = state.turn();
        Board<Disc> board = state.board().with(cell, disc);
        boolean wins = false;
        for (Direction direction : Direction.LINES) {
            wins |= board.lineLength(cell, direction) >= GOAL;
        }
        return new State(board, disc.other(), wins ? disc : null);
    }

    @Override
    public double result(State state, int player) {
        if (state.winner() == null) {
            return 0.5;
        }
        return state.winner().ordinal() == player ? 1 : 0;
    }
}
