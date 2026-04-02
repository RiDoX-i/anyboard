package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.AlphaBetaPlayer;
import com.anyboard.ai.Arena;
import com.anyboard.ai.RandomPlayer;
import com.anyboard.examples.kalah.Kalah;
import com.anyboard.examples.kalah.Kalah.State;
import com.anyboard.examples.kalah.KalahEvaluator;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class KalahTest {

    private final Kalah game = new Kalah();

    @Test
    void sowsOneSeedInEachPit() {
        State state = game.play(game.start(), 0);

        assertEquals(List.of(0, 5, 5, 5, 5, 4, 0, 4, 4, 4, 4, 4, 4, 0), state.seeds());
        assertEquals(1, game.playerToMove(state));
    }

    @Test
    void endingInTheOwnStoreGivesAnExtraTurn() {
        State state = game.play(game.start(), 2);

        assertEquals(1, state.seeds().get(6));
        assertEquals(0, game.playerToMove(state));
    }

    @Test
    void sowingSkipsTheStoreOfTheOpponent() {
        State before = new State(List.of(1, 0, 0, 0, 1, 8, 0, 1, 1, 1, 1, 1, 1, 0), 0);

        State state = game.play(before, 5);

        assertEquals(List.of(2, 0, 0, 0, 1, 0, 1, 2, 2, 2, 2, 2, 2, 0), state.seeds());
    }

    @Test
    void endingInAnEmptyOwnPitCapturesTheOppositeOne() {
        State before = new State(List.of(1, 0, 0, 0, 0, 3, 0, 2, 2, 2, 2, 7, 2, 0), 0);

        State state = game.play(before, 0);

        assertEquals(List.of(0, 0, 0, 0, 0, 3, 8, 2, 2, 2, 2, 0, 2, 0), state.seeds());
    }

    @Test
    void theMatchEndsWhenOneSideIsEmpty() {
        State before = new State(List.of(0, 0, 0, 0, 0, 1, 20, 2, 1, 0, 0, 0, 0, 24), 0);

        State state = game.play(before, 5);

        assertTrue(game.legalMoves(state).isEmpty());
        assertEquals(21, state.seeds().get(6));
        assertEquals(27, state.seeds().get(13));
        assertEquals(1, game.result(state, 1));
    }

    @Test
    void theComputerBeatsARandomPlayer() {
        double[] points = Arena.play(
                game,
                List.of(
                        new AlphaBetaPlayer<>(new KalahEvaluator(), Duration.ofSeconds(5), 4),
                        new RandomPlayer<>(new Random(1))),
                20);

        assertTrue(points[0] >= 18, "won only " + points[0] + " of 20");
    }
}
