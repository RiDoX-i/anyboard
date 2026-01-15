package com.anyboard.game;

import java.util.List;

/** The eight directions of a square grid. */
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
    UP_LEFT(-1, -1),
    UP_RIGHT(-1, 1),
    DOWN_LEFT(1, -1),
    DOWN_RIGHT(1, 1);

    /** All eight, for pieces such as the queen. */
    public static final List<Direction> ALL = List.of(values());

    /** Straight ones only, for pieces such as the rook. */
    public static final List<Direction> STRAIGHT = List.of(UP, DOWN, LEFT, RIGHT);

    /** Diagonal ones only, for pieces such as the bishop. */
    public static final List<Direction> DIAGONAL = List.of(UP_LEFT, UP_RIGHT, DOWN_LEFT, DOWN_RIGHT);

    /** One direction for each kind of line: across, down and both diagonals. */
    public static final List<Direction> LINES = List.of(RIGHT, DOWN, DOWN_RIGHT, DOWN_LEFT);

    private final int rows;
    private final int columns;

    Direction(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case UP_LEFT -> DOWN_RIGHT;
            case UP_RIGHT -> DOWN_LEFT;
            case DOWN_LEFT -> UP_RIGHT;
            case DOWN_RIGHT -> UP_LEFT;
        };
    }
}
