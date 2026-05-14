package com.anyboard.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.anyboard.game.Cell;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClickSelectorTest {

    private static final Cell A = new Cell(0, 0);
    private static final Cell B = new Cell(0, 1);
    private static final Cell C = new Cell(0, 2);
    private static final Cell D = new Cell(0, 3);

    /** The moves are the clicks themselves: from A to B or C, and from D to C. */
    private static final List<List<Cell>> MOVES = List.of(List.of(A, B), List.of(A, C), List.of(D, C));

    private final ClickSelector<List<Cell>> selector = new ClickSelector<>(move -> move);

    @Test
    void offersThePiecesAndThenWhereTheyCanGo() {
        assertEquals(Set.of(A, D), selector.nextCells(MOVES));

        assertEquals(List.of(), selector.click(A, MOVES));

        assertEquals(Set.of(B, C), selector.nextCells(MOVES));
        assertEquals(List.of(List.of(A, C)), selector.click(C, MOVES));
        assertEquals(List.of(), selector.clicked());
    }

    @Test
    void clickingAnotherPieceSelectsThatOne() {
        selector.click(A, MOVES);
        selector.click(D, MOVES);

        assertEquals(List.of(D), selector.clicked());
    }

    @Test
    void clickingTheSamePieceAgainLetsItGo() {
        selector.click(A, MOVES);
        selector.click(A, MOVES);

        assertEquals(List.of(), selector.clicked());
    }

    @Test
    void ignoresCellsThatDoNothing() {
        assertEquals(List.of(), selector.click(B, MOVES));
        assertEquals(List.of(), selector.clicked());
    }

    @Test
    void returnsEveryMoveThatNeedsTheSameClicks() {
        ClickSelector<String> promotion = new ClickSelector<>(move -> List.of(A, B));
        List<String> moves = List.of("to queen", "to knight");

        promotion.click(A, moves);

        assertEquals(moves, promotion.click(B, moves));
    }
}
