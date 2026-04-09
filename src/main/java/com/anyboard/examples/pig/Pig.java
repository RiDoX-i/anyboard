package com.anyboard.examples.pig;

import com.anyboard.game.Game;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pig, a dice game for two or more players. Roll as often as you like and add up the points, but a
 * one costs you everything you collected this turn. It shows dice and more than two players.
 */
public final class Pig implements Game<Pig.State, Pig.Move> {

    /** What a player can do, followed by what the die can show. */
    public enum Move {
        ROLL,
        HOLD,
        ONE,
        TWO,
        THREE,
        FOUR,
        FIVE,
        SIX;

        private int points() {
            return ordinal() - ONE.ordinal() + 1;
        }
    }

    private static final List<Move> CHOICES = List.of(Move.ROLL, Move.HOLD);
    private static final List<Move> SIDES =
            List.of(Move.ONE, Move.TWO, Move.THREE, Move.FOUR, Move.FIVE, Move.SIX);

    /**
     * @param scores the points each player has for sure
     * @param collected the points of this turn, which a one takes away
     * @param rolling whether the die is in the air
     */
    public record State(List<Integer> scores, int turn, int collected, boolean rolling) {

        @Override
        public String toString() {
            return "Scores " + scores + ", player " + (turn + 1) + " collected " + collected;
        }
    }

    private final int players;
    private final int goal;

    public Pig(int players, int goal) {
        this.players = players;
        this.goal = goal;
    }

    @Override
    public State start() {
        return new State(Collections.nCopies(players, 0), 0, 0, false);
    }

    @Override
    public int players() {
        return players;
    }

    @Override
    public int playerToMove(State state) {
        return state.rolling() ? CHANCE : state.turn();
    }

    @Override
    public List<Move> legalMoves(State state) {
        if (state.rolling()) {
            return SIDES;
        }
        return Collections.max(state.scores()) >= goal ? List.of() : CHOICES;
    }

    @Override
    public State play(State state, Move move) {
        return switch (move) {
            case ROLL -> new State(state.scores(), state.turn(), state.collected(), true);
            case HOLD -> {
                List<Integer> scores = new ArrayList<>(state.scores());
                scores.set(state.turn(), scores.get(state.turn()) + state.collected());
                yield new State(List.copyOf(scores), next(state), 0, false);
            }
            case ONE -> new State(state.scores(), next(state), 0, false);
            default -> new State(
                    state.scores(), state.turn(), state.collected() + move.points(), false);
        };
    }

    @Override
    public double result(State state, int player) {
        return state.scores().get(player) >= goal ? 1 : 0;
    }

    private int next(State state) {
        return (state.turn() + 1) % players;
    }
}
