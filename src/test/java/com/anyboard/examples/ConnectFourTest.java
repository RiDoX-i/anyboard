package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.AlphaBetaPlayer;
import com.anyboard.ai.Player;
import com.anyboard.examples.connectfour.ConnectFour;
import com.anyboard.examples.connectfour.ConnectFour.State;
import com.anyboard.examples.connectfour.ConnectFourEvaluator;
import com.anyboard.game.Cell;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class ConnectFourTest {

    private final ConnectFour game = new ConnectFour();

    @Test
    void discsFallOnTopOfEachOther() {
        State state = dropInColumns(3, 3);

        assertEquals("[a6, b6, c6, d4, e6, f6, g6]", game.legalMoves(state).toString());
    }

    @Test
    void aFullColumnIsClosed() {
        State state = dropInColumns(0, 0, 0, 0, 0, 0);

        assertEquals(6, game.legalMoves(state).size());
    }

    @Test
    void fourInARowWins() {
        assertFirstPlayerWins(dropInColumns(0, 0, 1, 1, 2, 2, 3));
        assertFirstPlayerWins(dropInColumns(0, 1, 0, 1, 0, 1, 0));
        assertFirstPlayerWins(dropInColumns(0, 1, 1, 2, 2, 3, 2, 3, 3, 6, 3));
    }

    /** Three in a row with both ends free cannot be stopped any more. */
    @Test
    void theComputerFindsADoubleThreat() {
        State state = dropInColumns(2, 2, 3, 3);

        Player<State, Cell> computer =
                new AlphaBetaPlayer<>(new ConnectFourEvaluator(), Duration.ofSeconds(10), 5);

        Cell move = computer.chooseMove(game, state);

        assertTrue(move.equals(new Cell(5, 1)) || move.equals(new Cell(5, 4)), () -> "played " + move);
    }

    @Test
    void theEvaluatorLikesTheMiddle() {
        ConnectFourEvaluator evaluator = new ConnectFourEvaluator();

        assertEquals(0, evaluator.evaluate(game.start(), 0));
        assertTrue(evaluator.evaluate(dropInColumns(3), 0) > evaluator.evaluate(dropInColumns(0), 0));
        assertEquals(
                -evaluator.evaluate(dropInColumns(3), 1), evaluator.evaluate(dropInColumns(3), 0));
    }

    private void assertFirstPlayerWins(State state) {
        assertTrue(game.legalMoves(state).isEmpty(), () -> "not over:\n" + state);
        assertEquals(1, game.result(state, 0));
        assertEquals(0, game.result(state, 1));
    }

    private State dropInColumns(int... columns) {
        State state = game.start();
        for (int column : columns) {
            Cell landing = game.legalMoves(state).stream()
                    .filter(cell -> cell.column() == column)
                    .findFirst()
                    .orElseThrow();
            state = game.play(state, landing);
        }
        return state;
    }
}
