package com.anyboard.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.game.Cell;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArenaTest {

    /** Two players who always take the first free cell: whoever starts wins. */
    @Test
    void playersTakeTurnsAtGoingFirst() {
        Player<TicTacToe.State, Cell> first = (game, state) -> game.legalMoves(state).get(0);

        double[] points = Arena.play(new TicTacToe(), List.of(first, first), 5);

        assertArrayEquals(new double[] {3, 2}, points);
    }

    @Test
    void needsTheRightNumberOfPlayers() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Arena.play(new TicTacToe(), List.of(new RandomPlayer<>()), 1));
    }
}
