package com.anyboard.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.othello.Othello.Disc;
import com.anyboard.examples.othello.Othello.State;
import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import java.util.List;
import org.junit.jupiter.api.Test;

class OthelloTest {

    private final Othello game = new Othello();

    @Test
    void blackHasFourOpeningMoves() {
        assertEquals("[d3, c4, f5, e6]", game.legalMoves(game.start()).toString());
    }

    @Test
    void aMoveFlipsTheDiscsInBetween() {
        State state = game.play(game.start(), new Cell(2, 3));

        assertEquals(4, state.board().count(Disc.BLACK));
        assertEquals(1, state.board().count(Disc.WHITE));
        assertEquals(Disc.WHITE, state.turn());
    }

    /** These counts are published, so matching them checks every rule at once. */
    @Test
    void reachesTheKnownNumberOfPositions() {
        assertEquals(4, countLines(game.start(), 1));
        assertEquals(12, countLines(game.start(), 2));
        assertEquals(56, countLines(game.start(), 3));
        assertEquals(244, countLines(game.start(), 4));
        assertEquals(1_396, countLines(game.start(), 5));
        assertEquals(8_200, countLines(game.start(), 6));
        assertEquals(55_092, countLines(game.start(), 7));
    }

    @Test
    void aPlayerWhoCannotMovePasses() {
        Board<Disc> board = Board.<Disc>empty(8, 8)
                .with(List.of(new Cell(0, 0), new Cell(7, 0)), Disc.BLACK)
                .with(List.of(new Cell(0, 1), new Cell(7, 1)), Disc.WHITE);

        State state = game.play(new State(board, Disc.BLACK), new Cell(0, 2));

        assertEquals(Disc.BLACK, state.turn());
        assertEquals(List.of(new Cell(7, 2)), game.legalMoves(state));
    }

    @Test
    void theMatchEndsWhenNobodyCanMove() {
        Board<Disc> board = Board.<Disc>empty(8, 8)
                .with(new Cell(0, 0), Disc.BLACK)
                .with(new Cell(0, 1), Disc.WHITE);

        State state = game.play(new State(board, Disc.BLACK), new Cell(0, 2));

        assertTrue(game.legalMoves(state).isEmpty());
        assertEquals(1, game.result(state, 0));
        assertEquals(0, game.result(state, 1));
    }

    private long countLines(State state, int moves) {
        if (moves == 0) {
            return 1;
        }
        long count = 0;
        for (Cell cell : game.legalMoves(state)) {
            count += countLines(game.play(state, cell), moves - 1);
        }
        return count;
    }
}
