package com.anyboard.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * A rectangular board that never changes: putting a piece on it returns a new board.
 *
 * @param <P> the pieces, usually an enum or a record. An empty cell holds {@code null}.
 */
public final class Board<P> {

    private final int rows;
    private final int columns;
    private final List<Cell> cells;
    private final Object[] pieces;

    private Board(int rows, int columns, List<Cell> cells, Object[] pieces) {
        this.rows = rows;
        this.columns = columns;
        this.cells = cells;
        this.pieces = pieces;
    }

    /** A board without any pieces. */
    public static <P> Board<P> empty(int rows, int columns) {
        if (rows < 1 || columns < 1) {
            throw new IllegalArgumentException("A board needs at least one row and one column");
        }
        List<Cell> cells = new ArrayList<>(rows * columns);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells.add(new Cell(row, column));
            }
        }
        return new Board<>(rows, columns, List.copyOf(cells), new Object[rows * columns]);
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    /** Every cell, row by row from the top left. */
    public List<Cell> cells() {
        return cells;
    }

    public boolean contains(Cell cell) {
        return cell.row() >= 0 && cell.row() < rows && cell.column() >= 0 && cell.column() < columns;
    }

    /** The piece on a cell, or {@code null} if the cell is empty. */
    @SuppressWarnings("unchecked")
    public P at(Cell cell) {
        return (P) pieces[index(cell)];
    }

    /** Whether this piece is on the cell. The answer is no for a cell outside the board. */
    public boolean has(Cell cell, P piece) {
        return contains(cell) && piece.equals(at(cell));
    }

    /** Whether the cell is on the board and holds nothing. */
    public boolean isEmpty(Cell cell) {
        return contains(cell) && at(cell) == null;
    }

    public boolean isFull() {
        for (Object piece : pieces) {
            if (piece == null) {
                return false;
            }
        }
        return true;
    }

    public List<Cell> emptyCells() {
        return cellsHolding(null);
    }

    /** Every cell that holds this piece. */
    public List<Cell> cellsWith(P piece) {
        return cellsHolding(piece);
    }

    /** How many of this piece are on the board. */
    public int count(P piece) {
        int count = 0;
        for (Object other : pieces) {
            if (piece.equals(other)) {
                count++;
            }
        }
        return count;
    }

    /**
     * How many identical pieces stand side by side on the line through a cell, that cell included.
     * Use it with {@link Direction#LINES} to find three, four or five in a row.
     */
    public int lineLength(Cell cell, Direction direction) {
        P piece = at(cell);
        if (piece == null) {
            return 0;
        }
        return 1 + run(cell, direction, piece) + run(cell, direction.opposite(), piece);
    }

    /** The board with a piece put on a cell. {@code null} empties the cell. */
    public Board<P> with(Cell cell, P piece) {
        Object[] copy = pieces.clone();
        copy[index(cell)] = piece;
        return new Board<>(rows, columns, cells, copy);
    }

    /** The board with the same piece put on several cells. {@code null} empties them. */
    public Board<P> with(Collection<Cell> changed, P piece) {
        Object[] copy = pieces.clone();
        for (Cell cell : changed) {
            copy[index(cell)] = piece;
        }
        return new Board<>(rows, columns, cells, copy);
    }

    /** The board after a piece went from one cell to another, replacing what was there. */
    public Board<P> move(Cell from, Cell to) {
        Object[] copy = pieces.clone();
        Object piece = copy[index(from)];
        copy[index(from)] = null;
        copy[index(to)] = piece;
        return new Board<>(rows, columns, cells, copy);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Board<?> board
                && rows == board.rows
                && columns == board.columns
                && Arrays.equals(pieces, board.pieces);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(pieces);
    }

    /** The board as text, with the letters and numbers that {@link Cell#toString} uses. */
    @Override
    public String toString() {
        int width = 1;
        for (Object piece : pieces) {
            width = Math.max(width, text(piece).length());
        }
        int margin = String.valueOf(rows).length();
        StringBuilder text = new StringBuilder(" ".repeat(margin));
        for (int column = 0; column < columns; column++) {
            text.append(' ').append(pad(column < 26 ? String.valueOf((char) ('a' + column)) : "", width));
        }
        for (int row = 0; row < rows; row++) {
            text.append('\n').append(pad(String.valueOf(row + 1), margin));
            for (int column = 0; column < columns; column++) {
                text.append(' ').append(pad(text(pieces[row * columns + column]), width));
            }
        }
        return text.toString();
    }

    private int run(Cell from, Direction direction, P piece) {
        int length = 0;
        for (Cell cell = from.step(direction); has(cell, piece); cell = cell.step(direction)) {
            length++;
        }
        return length;
    }

    private List<Cell> cellsHolding(P piece) {
        List<Cell> found = new ArrayList<>();
        for (int i = 0; i < pieces.length; i++) {
            if (piece == null ? pieces[i] == null : piece.equals(pieces[i])) {
                found.add(cells.get(i));
            }
        }
        return found;
    }

    private int index(Cell cell) {
        if (!contains(cell)) {
            throw new IllegalArgumentException(
                    "Cell " + cell + " is outside this " + rows + " x " + columns + " board");
        }
        return cell.row() * columns + cell.column();
    }

    private static String text(Object piece) {
        return piece == null ? "." : piece.toString();
    }

    private static String pad(String text, int width) {
        return " ".repeat(Math.max(0, width - text.length())) + text;
    }
}
