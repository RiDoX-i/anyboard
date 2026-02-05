package com.anyboard.ai;

import com.anyboard.game.Game;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

/** Plays any legal move. Good for trying out new rules, and the first opponent an AI must beat. */
public final class RandomPlayer<S, M> implements Player<S, M> {

    private final RandomGenerator random;

    public RandomPlayer() {
        this(new Random());
    }

    /** Give a {@link Random} with a seed to get the same moves every time. */
    public RandomPlayer(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public M chooseMove(Game<S, M> game, S state) {
        List<M> moves = game.legalMoves(state);
        return moves.get(random.nextInt(moves.size()));
    }
}
