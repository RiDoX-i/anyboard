package com.anyboard.game;

/** A place on a {@link Board}. Row 0 is at the top and column 0 is on the left. */
public record Cell(int row, int column) {

    /** The neighbour in a direction. It may be outside the board. */
    public Cell step(Direction direction) {
        return step(direction.rows(), direction.columns());
    }

    /** The cell this many rows down and columns to the right. It may be outside the board. */
    public Cell step(int rows, int columns) {
        return new Cell(row + rows, column + columns);
    }

    /** The column as a letter and the row as a number: the top left cell is a1. */
    @Override
    public String toString() {
        if (row < 0 || column < 0 || column >= 26) {
            return "(" + row + ", " + column + ")";
        }
        return (char) ('a' + column) + String.valueOf(row + 1);
    }
}
