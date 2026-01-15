package com.anyboard.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardTest {

    private final Board<String> empty = Board.empty(3, 4);

    @Test
    void puttingAPieceLeavesTheOldBoardUntouched() {
        Cell cell = new Cell(1, 2);

        Board<String> changed = empty.with(cell, "x");

        assertEquals("x", changed.at(cell));
        assertNull(empty.at(cell));
    }

    @Test
    void movingAPieceCapturesWhatWasThere() {
        Cell from = new Cell(0, 0);
        Cell to = new Cell(2, 3);

        Board<String> moved = empty.with(from, "x").with(to, "o").move(from, to);

        assertTrue(moved.isEmpty(from));
        assertEquals("x", moved.at(to));
        assertEquals(0, moved.count("o"));
    }

    @Test
    void cellsOutsideTheBoardHoldNothing() {
        Cell outside = new Cell(3, 0);

        assertFalse(empty.contains(outside));
        assertFalse(empty.has(outside, "x"));
        assertFalse(empty.isEmpty(outside));
        assertThrows(IllegalArgumentException.class, () -> empty.at(outside));
        assertThrows(IllegalArgumentException.class, () -> empty.with(outside, "x"));
    }

    @Test
    void findsCellsByWhatTheyHold() {
        List<Cell> top = List.of(new Cell(0, 0), new Cell(0, 1));

        Board<String> board = empty.with(top, "x");

        assertEquals(top, board.cellsWith("x"));
        assertEquals(10, board.emptyCells().size());
        assertFalse(board.isFull());
        assertTrue(board.with(board.cells(), "o").isFull());
    }

    @Test
    void measuresALineThroughACellInBothDirections() {
        Board<String> board = empty
                .with(List.of(new Cell(0, 0), new Cell(1, 1), new Cell(2, 2)), "x")
                .with(new Cell(1, 2), "o");

        assertEquals(3, board.lineLength(new Cell(1, 1), Direction.DOWN_RIGHT));
        assertEquals(3, board.lineLength(new Cell(2, 2), Direction.DOWN_RIGHT));
        assertEquals(1, board.lineLength(new Cell(1, 1), Direction.RIGHT));
        assertEquals(0, board.lineLength(new Cell(0, 3), Direction.RIGHT));
    }

    @Test
    void boardsWithTheSamePiecesAreEqual() {
        Cell a = new Cell(0, 0);
        Cell b = new Cell(2, 1);

        assertEquals(empty.with(a, "x").with(b, "o"), empty.with(b, "o").with(a, "x"));
        assertEquals(
                empty.with(a, "x").with(b, "o").hashCode(), empty.with(b, "o").with(a, "x").hashCode());
        assertNotEquals(empty.with(a, "x"), empty.with(b, "x"));
        assertNotEquals(Board.empty(3, 4), Board.empty(4, 3));
    }

    @Test
    void printsTheBoardWithItsCoordinates() {
        Board<String> board = empty.with(new Cell(1, 2), "x");

        assertEquals("c2", new Cell(1, 2).toString());
        assertEquals("""
                  a b c d
                1 . . . .
                2 . . x .
                3 . . . .""", board.toString());
    }
}
