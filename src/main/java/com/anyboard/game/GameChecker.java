package com.anyboard.game;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

/**
 * Finds mistakes in the rules of a new game by playing random matches. Call it from a test before
 * you blame the computer player for a strange move.
 */
public final class GameChecker {

    private static final int MAX_MOVES = 10_000;
    private static final double ROUNDING = 1e-9;

    private GameChecker() {}

    /**
     * Plays random matches and checks every state on the way.
     *
     * @throws IllegalStateException with an explanation as soon as something is wrong
     */
    public static <S, M> void check(Game<S, M> game, int matches) {
        Random random = new Random(1);
        for (int i = 0; i < matches; i++) {
            checkMatch(game, random);
        }
    }

    private static <S, M> void checkMatch(Game<S, M> game, Random random) {
        S state = game.start();
        for (int i = 0; i < MAX_MOVES; i++) {
            List<M> moves = game.legalMoves(state);
            checkMoves(game, state, moves);
            if (moves.isEmpty()) {
                checkResults(game, state);
                return;
            }
            boolean luck = game.playerToMove(state) == Game.CHANCE;
            M move = luck ? game.drawChance(state, random) : moves.get(random.nextInt(moves.size()));
            state = checkPlay(game, state, moves, move);
        }
        throw problem(
                state,
                "The match did not end after " + MAX_MOVES + " random moves. Add a rule that ends it, "
                        + "such as a draw after a number of moves without progress");
    }

    private static <S, M> void checkMoves(Game<S, M> game, S state, List<M> moves) {
        if (moves == null) {
            throw problem(state, "legalMoves returned null. Return an empty list when the match is over");
        }
        if (!moves.equals(game.legalMoves(state))) {
            throw problem(
                    state,
                    "legalMoves gave two different answers for the same state. "
                            + "Moves need equals and hashCode: make them records, enums or numbers");
        }
        if (new HashSet<>(moves).size() != moves.size()) {
            throw problem(state, "legalMoves contains the same move twice: " + moves);
        }
        int player = game.playerToMove(state);
        boolean luck = player == Game.CHANCE && !moves.isEmpty();
        if (!luck && (player < 0 || player >= game.players())) {
            throw problem(
                    state,
                    "playerToMove returned " + player + ", but the players are numbered from 0 to "
                            + (game.players() - 1));
        }
        if (!luck && !moves.isEmpty()) {
            S guess = game.guessHidden(state, player, new Random(1));
            if (game.playerToMove(guess) != player || !moves.equals(game.legalMoves(guess))) {
                throw problem(
                        state,
                        "guessHidden changed something that player " + player + " can see: the moves are "
                                + "different afterwards");
            }
        }
        if (luck) {
            double sum = 0;
            for (M move : moves) {
                sum += game.probability(state, move);
            }
            if (Math.abs(sum - 1) > ROUNDING) {
                throw problem(state, "The probabilities add up to " + sum + " instead of 1");
            }
        }
    }

    private static <S, M> S checkPlay(Game<S, M> game, S state, List<M> moves, M move) {
        int hash = state.hashCode();
        List<M> movesBefore = List.copyOf(moves);
        S next = game.play(state, move);
        if (next == null) {
            throw problem(state, "play returned null for the move " + move);
        }
        if (state.hashCode() != hash || !movesBefore.equals(game.legalMoves(state))) {
            throw problem(
                    state, "play changed the state it was given. Copy it and return the changed copy");
        }
        S again = game.play(state, move);
        if (!next.equals(again) || next.hashCode() != again.hashCode()) {
            throw problem(
                    state,
                    "Playing " + move + " twice gave two different states. States need equals and "
                            + "hashCode: use a record, without arrays in it, and draw luck with CHANCE");
        }
        return next;
    }

    private static <S, M> void checkResults(Game<S, M> game, S state) {
        double sum = 0;
        for (int player = 0; player < game.players(); player++) {
            double result = game.result(state, player);
            if (!(result >= 0 && result <= 1)) {
                throw problem(
                        state, "The result of player " + player + " is " + result + ", not from 0 to 1");
            }
            sum += result;
        }
        if (Math.abs(sum - 1) > ROUNDING) {
            throw problem(
                    state,
                    "The results of all players add up to " + sum
                            + " instead of 1. In a draw they share the point");
        }
    }

    private static IllegalStateException problem(Object state, String message) {
        return new IllegalStateException(message + "\nState:\n" + state);
    }
}
