package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.game.Cell;
import org.junit.jupiter.api.Test;

class TicTacToeTest {

    private final TicTacToe game = new TicTacToe();

    @Test
    void threeInARowWins() {
        TicTacToe.State state = play(0, 0, 1, 0, 0, 1, 1, 1, 0, 2);

        assertTrue(game.legalMoves(state).isEmpty());
        assertEquals(1, game.result(state, 0));
        assertEquals(0, game.result(state, 1));
    }

    @Test
    void aFullBoardWithoutALineIsADraw() {
        TicTacToe.State state = play(0, 0, 1, 1, 2, 2, 0, 1, 2, 1, 2, 0, 0, 2, 1, 2, 1, 0);

        assertTrue(game.legalMoves(state).isEmpty());
        assertEquals(0.5, game.result(state, 0));
        assertEquals(0.5, game.result(state, 1));
    }

    private TicTacToe.State play(int... rowsAndColumns) {
        TicTacToe.State state = game.start();
        for (int i = 0; i < rowsAndColumns.length; i += 2) {
            Cell cell = new Cell(rowsAndColumns[i], rowsAndColumns[i + 1]);
            assertTrue(game.legalMoves(state).contains(cell), "illegal: " + cell);
            state = game.play(state, cell);
        }
        return state;
    }
}
