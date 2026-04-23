package com.anyboard.game;

import java.util.List;
import java.util.random.RandomGenerator;

/**
 * The rules of a board game. This is the only interface a new game has to implement.
 *
 * <p>A game object holds no position of its own: every method receives the state it talks about.
 * States never change. {@link #play} returns a new one, which is what makes undo trivial and lets
 * a computer player try moves without disturbing the real match.
 *
 * @param <S> the state: everything needed to continue the match, such as the board and whose turn
 *     it is. It needs {@code equals} and {@code hashCode}, so a record is the easiest choice.
 * @param <M> a move. It needs {@code equals} and {@code hashCode} too.
 */
public interface Game<S, M> {

    /** Returned by {@link #playerToMove} when luck decides what happens next, such as a dice roll. */
    int CHANCE = -1;

    /** The state at the beginning of a match. */
    S start();

    /** How many people play. They are numbered from 0. */
    default int players() {
        return 2;
    }

    /**
     * The player whose turn it is. Players do not have to alternate: return the same player again
     * for an extra turn, or skip a player who has to pass.
     *
     * <p>Return {@link #CHANCE} when it is time to roll a die or draw a card. The legal moves are then
     * everything that can happen, and one of them is drawn by {@link #probability}.
     *
     * <p>Once the match is over any valid player number is fine.
     */
    int playerToMove(S state);

    /** Every move the player to move may choose from. An empty list means the match is over. */
    List<M> legalMoves(S state);

    /** The state after a legal move. The given state must stay as it was. */
    S play(S state, M move);

    /**
     * How a finished match ended for a player: 1 for a win, 0 for a loss, 0.5 for a draw between
     * two players. The results of all players add up to 1.
     */
    double result(S state, int player);

    /**
     * How likely a move of {@link #CHANCE} is. The probabilities of all legal moves add up to 1. By
     * default they are all equally likely, like the sides of a die.
     */
    default double probability(S state, M move) {
        return 1.0 / legalMoves(state).size();
    }

    /** Draws one of the moves of {@link #CHANCE}. There is no need to override this. */
    default M drawChance(S state, RandomGenerator random) {
        List<M> moves = legalMoves(state);
        double left = random.nextDouble();
        for (M move : moves) {
            left -= probability(state, move);
            if (left < 0) {
                return move;
            }
        }
        return moves.get(moves.size() - 1);
    }

    /**
     * For games where players cannot see everything, such as the cards in another hand. Returns the
     * state with the parts that this player cannot see dealt again at random, so that the computer
     * has to guess like everybody else. What the player does see must stay the same.
     *
     * <p>Leave it alone if nothing is hidden.
     */
    default S guessHidden(S state, int viewer, RandomGenerator random) {
        return state;
    }
}
