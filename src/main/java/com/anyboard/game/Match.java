package com.anyboard.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.function.IntPredicate;
import java.util.random.RandomGenerator;

/**
 * One match of a game: keeps the current state, refuses illegal moves and can take moves back. Dice
 * are rolled by the match itself, so it is always waiting for a player or over.
 */
public final class Match<S, M> {

    private final Game<S, M> game;
    private final RandomGenerator random;
    private final Deque<S> earlier = new ArrayDeque<>();
    private S state;
    private List<M> legalMoves;
    private List<M> luck = List.of();

    public Match(Game<S, M> game) {
        this(game, new Random());
    }

    /** Give a {@link Random} with a seed to get the same dice every time. */
    public Match(Game<S, M> game, RandomGenerator random) {
        this.game = game;
        this.random = random;
        restart();
    }

    public Game<S, M> game() {
        return game;
    }

    public S state() {
        return state;
    }

    /** The player whose turn it is. Only meaningful while the match is not over. */
    public int playerToMove() {
        return game.playerToMove(state);
    }

    /** The moves the player to move may choose from. Empty once the match is over. */
    public List<M> legalMoves() {
        return legalMoves;
    }

    /** What was rolled or drawn since the last player moved, so that you can show it. */
    public List<M> luck() {
        return luck;
    }

    public boolean isOver() {
        return legalMoves.isEmpty();
    }

    public void play(M move) {
        if (!legalMoves.contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        earlier.push(state);
        enter(game.play(state, move));
    }

    /** Takes the last move back. Returns false if there is none. */
    public boolean undo() {
        if (earlier.isEmpty()) {
            return false;
        }
        enter(earlier.pop());
        return true;
    }

    /**
     * Takes moves back until it is the turn of one of these players again. Against a computer a plain
     * {@link #undo} is not enough, because the computer would make the same move again.
     */
    public void undoToTurnOf(IntPredicate players) {
        boolean undone = undo();
        while (undone && !players.test(playerToMove())) {
            undone = undo();
        }
    }

    /** Starts again from the beginning. */
    public void restart() {
        earlier.clear();
        enter(game.start());
    }

    /** The player with the best result, or nothing if the match goes on or the best is shared. */
    public OptionalInt winner() {
        if (!isOver()) {
            return OptionalInt.empty();
        }
        int winner = -1;
        double best = -1;
        for (int player = 0; player < game.players(); player++) {
            double result = game.result(state, player);
            if (result > best) {
                best = result;
                winner = player;
            } else if (result == best) {
                winner = -1;
            }
        }
        return winner < 0 ? OptionalInt.empty() : OptionalInt.of(winner);
    }

    private void enter(S next) {
        state = next;
        legalMoves = List.copyOf(game.legalMoves(next));
        List<M> drawn = new ArrayList<>();
        while (!isOver() && game.playerToMove(state) == Game.CHANCE) {
            M move = game.drawChance(state, random);
            drawn.add(move);
            state = game.play(state, move);
            legalMoves = List.copyOf(game.legalMoves(state));
        }
        luck = List.copyOf(drawn);
    }
}
