package com.anyboard.game;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.examples.connectfour.ConnectFour;
import com.anyboard.examples.kalah.Kalah;
import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.pig.Pig;
import com.anyboard.examples.tictactoe.TicTacToe;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

class GameCheckerTest {

    @Test
    void theExamplesFollowTheRules() {
        for (Game<?, ?> game : List.of(
                new TicTacToe(), new ConnectFour(), new Othello(), new Kalah(), new Pig(4, 50))) {
            assertDoesNotThrow(() -> GameChecker.check(game, 50), game.getClass().getSimpleName());
        }
    }

    @Test
    void noticesAStateThatChanges() {
        assertProblem("changed the state it was given", new CountToThree() {
            @Override
            public List<Integer> play(List<Integer> state, Integer move) {
                state.add(move);
                return state;
            }
        });
    }

    @Test
    void noticesAMatchThatNeverEnds() {
        assertProblem("did not end", new CountToThree() {
            @Override
            public List<Integer> play(List<Integer> state, Integer move) {
                return state;
            }
        });
    }

    @Test
    void noticesMovesWithoutEquals() {
        Game<Integer, Object> game = new Game<>() {
            @Override
            public Integer start() {
                return 0;
            }

            @Override
            public int playerToMove(Integer state) {
                return 0;
            }

            @Override
            public List<Object> legalMoves(Integer state) {
                return List.of(new Object());
            }

            @Override
            public Integer play(Integer state, Object move) {
                return 1;
            }

            @Override
            public double result(Integer state, int player) {
                return 0.5;
            }
        };

        assertProblem("Moves need equals", game);
    }

    @Test
    void noticesResultsThatDoNotAddUp() {
        assertProblem("add up to 2.0", new CountToThree() {
            @Override
            public double result(List<Integer> state, int player) {
                return 1;
            }
        });
    }

    @Test
    void noticesAPlayerWhoDoesNotExist() {
        assertProblem("numbered from 0 to 1", new CountToThree() {
            @Override
            public int playerToMove(List<Integer> state) {
                return 2;
            }
        });
    }

    @Test
    void noticesAGuessThatChangesWhatThePlayerSees() {
        assertProblem("guessHidden changed something", new CountToThree() {
            @Override
            public List<Integer> guessHidden(
                    List<Integer> state, int viewer, RandomGenerator random) {
                return List.of(1, 1, 1);
            }
        });
    }

    private static void assertProblem(String expected, Game<?, ?> game) {
        IllegalStateException problem =
                assertThrows(IllegalStateException.class, () -> GameChecker.check(game, 1));
        assertTrue(problem.getMessage().contains(expected), problem.getMessage());
    }

    /** A correct little game in which each test breaks one thing. */
    private static class CountToThree implements Game<List<Integer>, Integer> {

        @Override
        public List<Integer> start() {
            return new ArrayList<>();
        }

        @Override
        public int playerToMove(List<Integer> state) {
            return state.size() % 2;
        }

        @Override
        public List<Integer> legalMoves(List<Integer> state) {
            return state.size() == 3 ? List.of() : List.of(1, 2);
        }

        @Override
        public List<Integer> play(List<Integer> state, Integer move) {
            List<Integer> next = new ArrayList<>(state);
            next.add(move);
            return next;
        }

        @Override
        public double result(List<Integer> state, int player) {
            return 0.5;
        }
    }
}
