package com.anyboard.ai;

import com.anyboard.game.Game;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.random.RandomGenerator;

/**
 * Plays thousands of quick random matches from the current state and picks the move that did best.
 * The better a move does, the more of those matches start with it (Monte Carlo tree search).
 *
 * <p>It needs nothing but the rules: no {@link Evaluator}, and it copes with luck, hidden cards and
 * any number of players.
 */
public final class MonteCarloPlayer<S, M> implements Player<S, M> {

    /** How much to try moves that were rarely tried. The square root of 2 is the usual choice. */
    private static final double CURIOSITY = Math.sqrt(2);

    /** A random match that takes longer than this counts as a draw. */
    private static final int MAX_RANDOM_MOVES = 2_000;

    /** Keeps the tree from filling the memory when there is a lot of time. */
    private static final int MAX_PLAYOUTS = 1_000_000;

    private final long timeLimit;
    private final int maxPlayouts;
    private final RandomGenerator random;

    /** A player that thinks this long about a move. */
    public MonteCarloPlayer(Duration timeLimit) {
        this(timeLimit, MAX_PLAYOUTS, new Random());
    }

    /**
     * A player that also stops after a number of random matches. Use a low number to make it
     * easier, and a {@link Random} with a seed to get the same moves every time.
     */
    public MonteCarloPlayer(Duration timeLimit, int maxPlayouts, RandomGenerator random) {
        if (maxPlayouts < 1) {
            throw new IllegalArgumentException("The player needs at least one random match");
        }
        this.timeLimit = timeLimit.toNanos();
        this.maxPlayouts = Math.min(maxPlayouts, MAX_PLAYOUTS);
        this.random = random;
    }

    @Override
    public M chooseMove(Game<S, M> game, S state) {
        List<M> moves = game.legalMoves(state);
        if (moves.size() == 1) {
            return moves.get(0);
        }
        int viewer = game.playerToMove(state);
        long started = System.nanoTime();
        Node<M> root = new Node<>(Game.CHANCE);
        int playouts = 0;
        do {
            playOnce(game, game.guessHidden(state, viewer, random), root);
            playouts++;
        } while (playouts < maxPlayouts && System.nanoTime() - started < timeLimit);

        M best = moves.get(0);
        for (M move : moves) {
            if (root.visitsOf(move) > root.visitsOf(best)) {
                best = move;
            }
        }
        return best;
    }

    /** Follows the best known moves, adds one new move to the tree and plays on at random. */
    private void playOnce(Game<S, M> game, S start, Node<M> root) {
        S state = start;
        Node<M> node = root;
        List<Node<M>> path = new ArrayList<>();
        path.add(root);
        boolean known = true;
        List<M> moves = game.legalMoves(state);
        while (known && !moves.isEmpty()) {
            int player = game.playerToMove(state);
            M move = player == Game.CHANCE ? game.drawChance(state, random) : node.select(moves, random);
            Node<M> child = node.children.get(move);
            if (child == null) {
                child = new Node<>(player);
                node.children.put(move, child);
                known = false;
            }
            path.add(child);
            node = child;
            state = game.play(state, move);
            moves = game.legalMoves(state);
        }

        for (int i = 0; i < MAX_RANDOM_MOVES && !moves.isEmpty(); i++) {
            M move = game.playerToMove(state) == Game.CHANCE
                    ? game.drawChance(state, random)
                    : moves.get(random.nextInt(moves.size()));
            state = game.play(state, move);
            moves = game.legalMoves(state);
        }

        for (Node<M> visited : path) {
            visited.visits++;
            if (visited.player != Game.CHANCE) {
                visited.points += moves.isEmpty()
                        ? game.result(state, visited.player)
                        : 1.0 / game.players();
            }
        }
    }

    /** What is known about a move: who made it, how often it was tried and how well it did. */
    private static final class Node<M> {

        private final int player;
        private final Map<M, Node<M>> children = new HashMap<>();
        private int visits;

        /** How often the move could have been made. With hidden cards that is not always. */
        private int chances;
        private double points;

        Node(int player) {
            this.player = player;
        }

        int visitsOf(M move) {
            Node<M> child = children.get(move);
            return child == null ? 0 : child.visits;
        }

        /** Tries every move once, then prefers moves that did well or were rarely tried. */
        M select(List<M> moves, RandomGenerator random) {
            List<M> untried = new ArrayList<>();
            M best = null;
            double bestScore = Double.NEGATIVE_INFINITY;
            for (M move : moves) {
                Node<M> child = children.get(move);
                if (child == null) {
                    untried.add(move);
                    continue;
                }
                child.chances++;
                double score = child.points / child.visits
                        + CURIOSITY * Math.sqrt(Math.log(child.chances + 1) / child.visits);
                if (score > bestScore) {
                    bestScore = score;
                    best = move;
                }
            }
            return untried.isEmpty() ? best : untried.get(random.nextInt(untried.size()));
        }
    }
}
