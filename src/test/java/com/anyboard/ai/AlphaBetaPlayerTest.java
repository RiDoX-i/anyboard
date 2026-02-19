package com.anyboard.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.game.Cell;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class AlphaBetaPlayerTest {

    private final TicTacToe game = new TicTacToe();
    private final Player<TicTacToe.State, Cell> computer =
            new AlphaBetaPlayer<>(Evaluator.none(), Duration.ofSeconds(10));

    @Test
    void takesTheWinInsteadOfBlocking() {
        TicTacToe.State state = after("a1", "a2", "b1", "b2");

        assertEquals("c1", computer.chooseMove(game, state).toString());
    }

    @Test
    void blocksTheOpponent() {
        TicTacToe.State state = after("a1", "b2", "b1");

        assertEquals("c1", computer.chooseMove(game, state).toString());
    }

    /** Plays every possible opponent, so this proves the computer unbeatable at tic-tac-toe. */
    @Test
    void neverLosesTicTacToe() {
        assertNeverLoses(game.start(), 0);
        assertNeverLoses(game.start(), 1);
    }

    @Test
    void answersWhenThereIsNoTimeToThink() {
        Player<TicTacToe.State, Cell> hurried =
                new AlphaBetaPlayer<>(Evaluator.none(), Duration.ZERO);

        assertNotNull(hurried.chooseMove(game, game.start()));
    }

    private void assertNeverLoses(TicTacToe.State state, int computerSeat) {
        if (game.legalMoves(state).isEmpty()) {
            assertNotEquals(0, game.result(state, computerSeat), () -> "lost:\n" + state);
        } else if (game.playerToMove(state) == computerSeat) {
            assertNeverLoses(game.play(state, computer.chooseMove(game, state)), computerSeat);
        } else {
            for (Cell cell : game.legalMoves(state)) {
                assertNeverLoses(game.play(state, cell), computerSeat);
            }
        }
    }

    private TicTacToe.State after(String... cells) {
        TicTacToe.State state = game.start();
        for (String cell : cells) {
            state = game.play(state, new Cell(cell.charAt(1) - '1', cell.charAt(0) - 'a'));
        }
        return state;
    }
}
