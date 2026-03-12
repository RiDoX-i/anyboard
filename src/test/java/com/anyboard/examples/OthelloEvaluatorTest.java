package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.AlphaBetaPlayer;
import com.anyboard.ai.Arena;
import com.anyboard.ai.RandomPlayer;
import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.othello.Othello.Disc;
import com.anyboard.examples.othello.Othello.State;
import com.anyboard.examples.othello.OthelloEvaluator;
import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class OthelloEvaluatorTest {

    private final Othello game = new Othello();
    private final OthelloEvaluator evaluator = new OthelloEvaluator();

    @Test
    void theStartIsEven() {
        assertEquals(0, evaluator.evaluate(game.start(), 0));
    }

    @Test
    void whatOnePlayerGainsTheOtherLoses() {
        State state = game.play(game.start(), new Cell(2, 3));

        assertEquals(-evaluator.evaluate(state, 1), evaluator.evaluate(state, 0));
    }

    @Test
    void aCornerIsGoodAndGivingOneAwayIsBad() {
        Board<Disc> board = game.start().board();
        State corner = new State(board.with(new Cell(0, 0), Disc.BLACK), Disc.BLACK);
        State beside = new State(board.with(new Cell(1, 1), Disc.BLACK), Disc.BLACK);

        assertTrue(evaluator.evaluate(corner, 0) > 0);
        assertTrue(evaluator.evaluate(beside, 0) < 0);
    }

    @Test
    void beatsARandomPlayer() {
        double[] points = Arena.play(
                game,
                List.of(
                        new AlphaBetaPlayer<>(evaluator, Duration.ofSeconds(5), 2),
                        new RandomPlayer<>(new Random(1))),
                10);

        assertTrue(points[0] >= 9, "won only " + points[0] + " of 10");
    }
}
