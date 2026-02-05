package com.anyboard.ai;

import com.anyboard.game.Game;
import java.util.List;

/**
 * Looks ahead through every line of play and assumes the opponent always finds the best answer.
 * Lines that cannot change the decision are skipped (alpha-beta pruning).
 */
public final class AlphaBetaPlayer<S, M> implements Player<S, M> {

    private static final double WIN = 1e9;
    private static final double MAX_ESTIMATE = 1e6;

    private final Evaluator<S> evaluator;
    private final int depth;

    /** A player that looks this many moves ahead. */
    public AlphaBetaPlayer(Evaluator<S> evaluator, int depth) {
        if (depth < 1) {
            throw new IllegalArgumentException("The depth must be at least 1");
        }
        this.evaluator = evaluator;
        this.depth = depth;
    }

    @Override
    public M chooseMove(Game<S, M> game, S state) {
        if (game.players() != 2) {
            throw new IllegalArgumentException("AlphaBetaPlayer only plays games for two players");
        }
        M best = null;
        double alpha = Double.NEGATIVE_INFINITY;
        for (M move : game.legalMoves(state)) {
            double value = valueOf(game, state, move, depth, 0, alpha, Double.POSITIVE_INFINITY);
            if (best == null || value > alpha) {
                best = move;
                alpha = value;
            }
        }
        return best;
    }

    /** What a move is worth to the player who makes it. */
    private double valueOf(
            Game<S, M> game, S state, M move, int depth, int ply, double alpha, double beta) {
        S next = game.play(state, move);
        if (game.playerToMove(next) == game.playerToMove(state)) {
            return search(game, next, depth - 1, ply + 1, alpha, beta);
        }
        return -search(game, next, depth - 1, ply + 1, -beta, -alpha);
    }

    /** What a state is worth to the player to move. */
    private double search(Game<S, M> game, S state, int depth, int ply, double alpha, double beta) {
        int player = game.playerToMove(state);
        List<M> moves = game.legalMoves(state);
        if (moves.isEmpty()) {
            return finalValue(game.result(state, player), ply);
        }
        if (depth == 0) {
            double estimate = evaluator.evaluate(state, player);
            return Math.max(-MAX_ESTIMATE, Math.min(MAX_ESTIMATE, estimate));
        }
        double best = Double.NEGATIVE_INFINITY;
        for (M move : moves) {
            best = Math.max(best, valueOf(game, state, move, depth, ply, Math.max(alpha, best), beta));
            if (best >= beta) {
                break;
            }
        }
        return best;
    }

    /** Sooner wins and later losses are better, so that the computer does not play around. */
    private static double finalValue(double result, int ply) {
        double value = (2 * result - 1) * WIN;
        return value - Math.signum(value) * ply;
    }
}
