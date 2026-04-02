package com.anyboard.examples.kalah;

import com.anyboard.ai.Evaluator;

/** Compares the stores. Seeds in a store are safe, and the biggest store wins. */
public final class KalahEvaluator implements Evaluator<Kalah.State> {

    @Override
    public double evaluate(Kalah.State state, int player) {
        return state.seeds().get(Kalah.store(player)) - state.seeds().get(Kalah.store(1 - player));
    }
}
