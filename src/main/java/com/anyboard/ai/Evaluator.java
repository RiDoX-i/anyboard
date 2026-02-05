package com.anyboard.ai;

/**
 * Judges a position that is not finished yet. {@link AlphaBetaPlayer} needs it when it cannot look
 * ahead to the end of the match, so this is where you teach it what a good position looks like.
 */
@FunctionalInterface
public interface Evaluator<S> {

    /**
     * How good the position is for a player: positive when that player is ahead, negative when
     * behind, 0 when it is even. The scale is up to you, such as 100 for each pawn.
     *
     * <p>What one player gains the other must lose: the two players get opposite numbers.
     */
    double evaluate(S state, int player);

    /** Sees every position as even, so only wins and losses within reach count. */
    static <S> Evaluator<S> none() {
        return (state, player) -> 0;
    }
}
