package com.anyboard.examples.othello;

import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;
import com.anyboard.game.Game;
import java.util.ArrayList;
import java.util.List;

/**
 * Othello, also known as Reversi. A move is the cell to put a disc on. It shows two common rules: a
 * move that captures pieces, and a player who has to pass.
 */
public final class Othello implements Game<Othello.State, Cell> {

    public enum Disc {
        BLACK("x"),
        WHITE("o");

        private final String symbol;

        Disc(String symbol) {
            this.symbol = symbol;
        }

        public Disc other() {
            return this == BLACK ? WHITE : BLACK;
        }

        @Override
        public String toString() {
            return symbol;
        }
    }

    public record State(Board<Disc> board, Disc turn) {

        @Override
        public String toString() {
            return board + "\n" + turn.name().toLowerCase() + " (" + turn + ") to move";
        }
    }

    private static final int SIZE = 8;

    @Override
    public State start() {
        int middle = SIZE / 2;
        List<Cell> white = List.of(new Cell(middle - 1, middle - 1), new Cell(middle, middle));
        List<Cell> black = List.of(new Cell(middle - 1, middle), new Cell(middle, middle - 1));
        Board<Disc> empty = Board.empty(SIZE, SIZE);
        return new State(empty.with(white, Disc.WHITE).with(black, Disc.BLACK), Disc.BLACK);
    }

    @Override
    public int playerToMove(State state) {
        return state.turn().ordinal();
    }

    @Override
    public List<Cell> legalMoves(State state) {
        List<Cell> moves = new ArrayList<>();
        for (Cell cell : state.board().cells()) {
            if (canPlay(state.board(), cell, state.turn())) {
                moves.add(cell);
            }
        }
        return moves;
    }

    @Override
    public State play(State state, Cell cell) {
        Disc mine = state.turn();
        List<Cell> changed = new ArrayList<>();
        changed.add(cell);
        for (Direction direction : Direction.ALL) {
            int captured = captured(state.board(), cell, direction, mine);
            Cell next = cell;
            for (int i = 0; i < captured; i++) {
                next = next.step(direction);
                changed.add(next);
            }
        }
        Board<Disc> board = state.board().with(changed, mine);
        // A player who cannot move passes. If nobody can, the match is over.
        Disc next = canMove(board, mine.other()) ? mine.other() : mine;
        return new State(board, next);
    }

    @Override
    public double result(State state, int player) {
        Disc mine = Disc.values()[player];
        return (Integer.signum(state.board().count(mine) - state.board().count(mine.other())) + 1) / 2.0;
    }

    static int countMoves(Board<Disc> board, Disc disc) {
        int count = 0;
        for (Cell cell : board.cells()) {
            if (canPlay(board, cell, disc)) {
                count++;
            }
        }
        return count;
    }

    private static boolean canMove(Board<Disc> board, Disc disc) {
        for (Cell cell : board.cells()) {
            if (canPlay(board, cell, disc)) {
                return true;
            }
        }
        return false;
    }

    private static boolean canPlay(Board<Disc> board, Cell cell, Disc disc) {
        if (!board.isEmpty(cell)) {
            return false;
        }
        for (Direction direction : Direction.ALL) {
            if (captured(board, cell, direction, disc) > 0) {
                return true;
            }
        }
        return false;
    }

    /** How many discs would be captured in one direction. */
    private static int captured(Board<Disc> board, Cell from, Direction direction, Disc disc) {
        int count = 0;
        Cell cell = from.step(direction);
        while (board.has(cell, disc.other())) {
            count++;
            cell = cell.step(direction);
        }
        return board.has(cell, disc) ? count : 0;
    }
}
