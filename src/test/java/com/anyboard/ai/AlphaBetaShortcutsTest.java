package com.anyboard.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.othello.Othello.State;
import com.anyboard.examples.othello.OthelloEvaluator;
import com.anyboard.game.Cell;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Skipping lines and remembering states must never lead to a worse move than trying everything. */
class AlphaBetaShortcutsTest {

    private static final int DEPTH = 4;

    private final Othello game = new Othello();
    private final Evaluator<State> evaluator = new OthelloEvaluator();
    private final Player<State, Cell> computer =
            new AlphaBetaPlayer<>(evaluator, Duration.ofMinutes(1), DEPTH);

    @Test
    void choosesAsWellAsTryingEverything() {
        Random random = new Random(7);
        State state = game.start();
        while (!game.legalMoves(state).isEmpty()) {
            List<Cell> moves = game.legalMoves(state);
            if (random.nextInt(4) == 0) {
                assertPlaysBestMove(state);
            }
            state = game.play(state, moves.get(random.nextInt(moves.size())));
        }
    }

    private void assertPlaysBestMove(State state) {
        int player = game.playerToMove(state);
        double best = Double.NEGATIVE_INFINITY;
        for (Cell move : game.legalMoves(state)) {
            best = Math.max(best, value(game.play(state, move), player, DEPTH - 1));
        }
        Cell chosen = computer.chooseMove(game, state);
        assertEquals(best, value(game.play(state, chosen), player, DEPTH - 1), () -> "in\n" + state);
    }

    /** Plain minimax, without any shortcut. */
    private double value(State state, int player, int depth) {
        List<Cell> moves = game.legalMoves(state);
        if (moves.isEmpty()) {
            return (2 * game.result(state, player) - 1) * 1e9;
        }
        if (depth == 0) {
            return evaluator.evaluate(state, player);
        }
        boolean mine = game.playerToMove(state) == player;
        double best = mine ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        for (Cell move : moves) {
            double value = value(game.play(state, move), player, depth - 1);
            best = mine ? Math.max(best, value) : Math.min(best, value);
        }
        return best;
    }
}
