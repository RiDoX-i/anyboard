package com.anyboard.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.anyboard.game.Game;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

/** A computer player must not use what a person in its place could not see. */
class HiddenCardTest {

    private enum Card {
        QUEEN,
        KING
    }

    private record State(Card hidden, Card guess) {}

    /** The first player names a card that lies face down. Four out of five cards are kings. */
    private static final class GuessTheCard implements Game<State, Card> {

        @Override
        public State start() {
            return new State(null, null);
        }

        @Override
        public int playerToMove(State state) {
            return state.hidden() == null ? CHANCE : 0;
        }

        @Override
        public List<Card> legalMoves(State state) {
            return state.guess() == null ? List.of(Card.values()) : List.of();
        }

        @Override
        public double probability(State state, Card card) {
            return card == Card.KING ? 0.8 : 0.2;
        }

        @Override
        public State play(State state, Card card) {
            return state.hidden() == null ? new State(card, null) : new State(state.hidden(), card);
        }

        @Override
        public double result(State state, int player) {
            boolean right = state.hidden() == state.guess();
            return right == (player == 0) ? 1 : 0;
        }

        @Override
        public State guessHidden(State state, int viewer, RandomGenerator random) {
            return new State(drawChance(start(), random), state.guess());
        }
    }

    @Test
    void guessesTheLikelyCardAndDoesNotPeek() {
        Player<State, Card> computer =
                new MonteCarloPlayer<>(Duration.ofMinutes(1), 1_000, new Random(1));

        assertEquals(
                Card.KING, computer.chooseMove(new GuessTheCard(), new State(Card.QUEEN, null)));
        assertEquals(
                Card.KING, computer.chooseMove(new GuessTheCard(), new State(Card.KING, null)));
    }
}
