package com.anyboard.examples.kalah;

import com.anyboard.game.Game;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Kalah, the best-known mancala game, with six pits and four seeds in each. It shows that a game
 * does not need a grid or pieces, and that a player can get an extra turn.
 *
 * <p>The pits are numbered in the direction of play: 0 to 5 and store 6 belong to the first player,
 * 7 to 12 and store 13 to the second. A move is the number of the pit to empty.
 */
public final class Kalah implements Game<Kalah.State, Integer> {

    static final int PITS = 6;
    private static final int SEEDS = 4;
    private static final int SIZE = 2 * (PITS + 1);

    /** How many seeds each pit and store holds. */
    public record State(List<Integer> seeds, int turn) {

        @Override
        public String toString() {
            StringBuilder top = new StringBuilder("   ");
            StringBuilder bottom = new StringBuilder("   ");
            for (int i = 0; i < PITS; i++) {
                top.append(String.format("%3d", seeds.get(SIZE - 2 - i)));
                bottom.append(String.format("%3d", seeds.get(i)));
            }
            String stores = String.format(
                    "%3d%s%3d", seeds.get(SIZE - 1), " ".repeat(3 * PITS), seeds.get(PITS));
            return top + "   (pits 12 to 7)\n" + stores + "\n" + bottom + "   (pits 0 to 5)";
        }
    }

    @Override
    public State start() {
        List<Integer> seeds = new ArrayList<>();
        for (int pit = 0; pit < SIZE; pit++) {
            seeds.add(pit == store(0) || pit == store(1) ? 0 : SEEDS);
        }
        return new State(List.copyOf(seeds), 0);
    }

    @Override
    public int playerToMove(State state) {
        return state.turn();
    }

    @Override
    public List<Integer> legalMoves(State state) {
        List<Integer> moves = new ArrayList<>();
        for (int pit = firstPit(state.turn()); pit < store(state.turn()); pit++) {
            if (state.seeds().get(pit) > 0) {
                moves.add(pit);
            }
        }
        return moves;
    }

    @Override
    public State play(State state, Integer pit) {
        int player = state.turn();
        int[] seeds = state.seeds().stream().mapToInt(Integer::intValue).toArray();

        int inHand = seeds[pit];
        seeds[pit] = 0;
        int last = pit;
        while (inHand > 0) {
            last = (last + 1) % SIZE;
            if (last != store(1 - player)) {
                seeds[last]++;
                inHand--;
            }
        }

        boolean endsInOwnPit = last >= firstPit(player) && last < store(player);
        int opposite = SIZE - 2 - last;
        if (endsInOwnPit && seeds[last] == 1 && seeds[opposite] > 0) {
            seeds[store(player)] += 1 + seeds[opposite];
            seeds[last] = 0;
            seeds[opposite] = 0;
        }

        if (seedsInPits(seeds, 0) == 0 || seedsInPits(seeds, 1) == 0) {
            collectRemainingSeeds(seeds);
        }
        int next = last == store(player) ? player : 1 - player;
        return new State(Arrays.stream(seeds).boxed().toList(), next);
    }

    @Override
    public double result(State state, int player) {
        int lead = state.seeds().get(store(player)) - state.seeds().get(store(1 - player));
        return (Integer.signum(lead) + 1) / 2.0;
    }

    static int firstPit(int player) {
        return player * (PITS + 1);
    }

    static int store(int player) {
        return firstPit(player) + PITS;
    }

    private static int seedsInPits(int[] seeds, int player) {
        int sum = 0;
        for (int pit = firstPit(player); pit < store(player); pit++) {
            sum += seeds[pit];
        }
        return sum;
    }

    /** Once a player has no seeds left, the other one keeps what is on their side. */
    private static void collectRemainingSeeds(int[] seeds) {
        for (int player = 0; player < 2; player++) {
            seeds[store(player)] += seedsInPits(seeds, player);
            for (int pit = firstPit(player); pit < store(player); pit++) {
                seeds[pit] = 0;
            }
        }
    }
}
