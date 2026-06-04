package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.AlphaBetaPlayer;
import com.anyboard.ai.Evaluator;
import com.anyboard.ai.Player;
import com.anyboard.examples.pig.Pig;
import com.anyboard.examples.pig.Pig.Move;
import com.anyboard.examples.pig.Pig.State;
import com.anyboard.game.Game;
import com.anyboard.game.Match;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PigTest {

    private final Pig game = new Pig(3, 20);

    @Test
    void aOneCostsTheCollectedPoints() {
        State state = play(Move.ROLL, Move.SIX, Move.ROLL, Move.ONE);

        assertEquals(new State(List.of(0, 0, 0), 1, 0, false), state);
    }

    @Test
    void holdingKeepsTheCollectedPoints() {
        State state = play(Move.ROLL, Move.SIX, Move.ROLL, Move.FIVE, Move.HOLD);

        assertEquals(new State(List.of(11, 0, 0), 1, 0, false), state);
    }

    @Test
    void theFirstToReachTheGoalWins() {
        State state = game.play(new State(List.of(0, 15, 19), 1, 5, false), Move.HOLD);

        assertTrue(game.legalMoves(state).isEmpty());
        assertEquals(0, game.result(state, 0));
        assertEquals(1, game.result(state, 1));
        assertEquals(0, game.result(state, 2));
    }

    @Test
    void aMatchRollsTheDieByItself() {
        Match<State, Move> match = new Match<>(game, new Random(1));

        match.play(Move.ROLL);

        assertNotEquals(Game.CHANCE, match.playerToMove());
        assertEquals(1, match.luck().size());
        assertTrue(match.undo());
        assertEquals(game.start(), match.state());
    }

    @Test
    void everySideOfTheDieComesUpAboutAsOften() {
        State rolling = play(Move.ROLL);
        Random random = new Random(1);
        int sixes = 0;
        for (int i = 0; i < 6_000; i++) {
            if (game.drawChance(rolling, random) == Move.SIX) {
                sixes++;
            }
        }

        assertTrue(sixes > 900 && sixes < 1_100, "rolled " + sixes + " sixes");
    }

    @Test
    void alphaBetaSaysWhyItCannotPlay() {
        Player<State, Move> computer =
                new AlphaBetaPlayer<>(Evaluator.none(), Duration.ofSeconds(1));
        Pig forTwo = new Pig(2, 20);

        assertThrows(
                IllegalArgumentException.class, () -> computer.chooseMove(game, game.start()));
        assertThrows(
                IllegalArgumentException.class, () -> computer.chooseMove(forTwo, forTwo.start()));
    }

    private State play(Move... moves) {
        State state = game.start();
        for (Move move : moves) {
            assertTrue(game.legalMoves(state).contains(move), "illegal: " + move);
            state = game.play(state, move);
        }
        return state;
    }
}
