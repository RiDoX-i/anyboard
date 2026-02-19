package com.anyboard.ai;

import com.anyboard.game.Game;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Looks ahead through every line of play and assumes the opponent always finds the best answer.
 * Lines that cannot change the decision are skipped (alpha-beta pruning).
 *
 * <p>It searches one move deep, then two, then three, until the time is up. When it reaches the end
 * of every line, its choice is perfect and it answers at once.
 */
public final class AlphaBetaPlayer<S, M> implements Player<S, M> {

    private static final int MAX_DEPTH = 100;
    private static final double WIN = 1e9;
    private static final double MAX_ESTIMATE = 1e6;

    private final Evaluator<S> evaluator;
    private final long timeLimit;
    private final int maxDepth;

    /** A player that thinks for at most this long about a move. */
    public AlphaBetaPlayer(Evaluator<S> evaluator, Duration timeLimit) {
        this(evaluator, timeLimit, MAX_DEPTH);
    }

    /** A player that also looks at most this many moves ahead. Use a low depth to make it easier. */
    public AlphaBetaPlayer(Evaluator<S> evaluator, Duration timeLimit, int maxDepth) {
        if (maxDepth < 1) {
            throw new IllegalArgumentException("The depth must be at least 1");
        }
        this.evaluator = evaluator;
        this.timeLimit = timeLimit.toNanos();
        this.maxDepth = Math.min(maxDepth, MAX_DEPTH);
    }

    @Override
    public M chooseMove(Game<S, M> game, S state) {
        if (game.players() != 2) {
            throw new IllegalArgumentException("AlphaBetaPlayer only plays games for two players");
        }
        return new Search(game).bestMove(state);
    }

    /** The work for one move, so that a player can be shared between matches. */
    private final class Search {

        private final Game<S, M> game;
        private final long started = System.nanoTime();

        /** Whether the search stopped anywhere before the end of the match. */
        private boolean stoppedEarly;

        Search(Game<S, M> game) {
            this.game = game;
        }

        M bestMove(S state) {
            List<M> moves = new ArrayList<>(game.legalMoves(state));
            M best = moves.get(0);
            if (moves.size() == 1) {
                return best;
            }
            try {
                for (int depth = 1; depth <= maxDepth; depth++) {
                    stoppedEarly = false;
                    double bestValue = Double.NEGATIVE_INFINITY;
                    for (M move : moves) {
                        double value = valueOf(
                                state, move, depth, 0, bestValue, Double.POSITIVE_INFINITY);
                        if (value > bestValue) {
                            bestValue = value;
                            best = move;
                        }
                    }
                    if (!stoppedEarly || Math.abs(bestValue) >= WIN - MAX_DEPTH) {
                        break;
                    }
                    // The best move goes first, so an unfinished search still has a good answer.
                    moves.remove(best);
                    moves.add(0, best);
                }
            } catch (TimeUp e) {
                // Keep the best move found so far.
            }
            return best;
        }

        /** What a move is worth to the player who makes it. */
        private double valueOf(S state, M move, int depth, int ply, double alpha, double beta) {
            S next = game.play(state, move);
            if (game.playerToMove(next) == game.playerToMove(state)) {
                return search(next, depth - 1, ply + 1, alpha, beta);
            }
            return -search(next, depth - 1, ply + 1, -beta, -alpha);
        }

        /** What a state is worth to the player to move. */
        private double search(S state, int depth, int ply, double alpha, double beta) {
            if (System.nanoTime() - started > timeLimit) {
                throw TimeUp.INSTANCE;
            }
            int player = game.playerToMove(state);
            List<M> moves = game.legalMoves(state);
            if (moves.isEmpty()) {
                return finalValue(game.result(state, player), ply);
            }
            if (depth == 0) {
                stoppedEarly = true;
                double estimate = evaluator.evaluate(state, player);
                return Math.max(-MAX_ESTIMATE, Math.min(MAX_ESTIMATE, estimate));
            }
            double best = Double.NEGATIVE_INFINITY;
            for (M move : moves) {
                best = Math.max(best, valueOf(state, move, depth, ply, Math.max(alpha, best), beta));
                if (best >= beta) {
                    break;
                }
            }
            return best;
        }
    }

    /** Sooner wins and later losses are better, so that the computer does not play around. */
    private static double finalValue(double result, int ply) {
        double value = (2 * result - 1) * WIN;
        return value - Math.signum(value) * ply;
    }

    /** Leaves the search from any depth. It carries no stack trace because it is not an error. */
    private static final class TimeUp extends RuntimeException {

        private static final long serialVersionUID = 1;
        private static final TimeUp INSTANCE = new TimeUp();

        private TimeUp() {
            super(null, null, false, false);
        }
    }
}
