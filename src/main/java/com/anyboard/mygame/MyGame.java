package com.anyboard.mygame;

import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Game;
import java.util.List;

/**
 * An empty board game, ready to become yours. Two players take turns putting a piece on any empty
 * cell until the board is full, and nobody wins.
 *
 * <p>Follow the numbered steps and change what your game does differently. The README explains each
 * one with an example.
 */
public final class MyGame implements Game<MyGame.State, Cell> {

    static final int ROWS = 8;
    static final int COLUMNS = 8;

    /** STEP 1: the pieces. Here each player has one kind. */
    public enum Piece {
        DARK,
        LIGHT;

        Piece other() {
            return this == DARK ? LIGHT : DARK;
        }

        @Override
        public String toString() {
            return this == DARK ? "x" : "o";
        }
    }

    /** STEP 2: everything you need to continue a match. Add what your rules must remember. */
    public record State(Board<Piece> board, Piece turn) {

        /** What the terminal shows. */
        @Override
        public String toString() {
            return board.toString();
        }
    }

    /** STEP 3: the beginning. Put the first pieces on the board here. */
    @Override
    public State start() {
        Board<Piece> board = Board.empty(ROWS, COLUMNS);
        return new State(board, Piece.DARK);
    }

    /** The first piece belongs to player 0 and the second to player 1. */
    @Override
    public int playerToMove(State state) {
        return state.turn().ordinal();
    }

    /** STEP 4: what a player may do. Return an empty list when the match is over. */
    @Override
    public List<Cell> legalMoves(State state) {
        return state.board().emptyCells();
    }

    /** STEP 5: what a move changes. */
    @Override
    public State play(State state, Cell move) {
        Board<Piece> board = state.board().with(move, state.turn());
        return new State(board, state.turn().other());
    }

    /** STEP 6: who won. 1 for a win, 0 for a loss and 0.5 for a draw. */
    @Override
    public double result(State state, int player) {
        return 0.5;
    }
}
