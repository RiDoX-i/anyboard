package com.anyboard.ui;

import com.anyboard.game.Cell;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Turns clicks on cells into a move, for moves that take one click or more. */
final class ClickSelector<M> {

    private final Function<M, List<Cell>> clicksOf;
    private List<Cell> clicked = List.of();

    ClickSelector(Function<M, List<Cell>> clicksOf) {
        this.clicksOf = clicksOf;
    }

    /** The cells clicked so far for a move that is not finished. */
    List<Cell> clicked() {
        return clicked;
    }

    void reset() {
        clicked = List.of();
    }

    /** The cells that can be clicked next. */
    Set<Cell> nextCells(List<M> legalMoves) {
        Set<Cell> cells = new LinkedHashSet<>();
        for (M move : movesStartingWith(clicked, legalMoves)) {
            List<Cell> clicks = clicksOf.apply(move);
            if (clicks.size() > clicked.size()) {
                cells.add(clicks.get(clicked.size()));
            }
        }
        return cells;
    }

    /**
     * Adds a click and returns the moves it completes, usually none or one. A click that does not
     * fit starts over, so that people can change their mind about which piece to move.
     */
    List<M> click(Cell cell, List<M> legalMoves) {
        List<Cell> longer = new ArrayList<>(clicked);
        longer.add(cell);
        if (movesStartingWith(longer, legalMoves).isEmpty()) {
            boolean sameAgain = clicked.equals(List.of(cell));
            longer = sameAgain ? List.of() : List.of(cell);
            if (movesStartingWith(longer, legalMoves).isEmpty()) {
                longer = List.of();
            }
        }
        clicked = List.copyOf(longer);
        List<M> completed = new ArrayList<>();
        if (!clicked.isEmpty()) {
            for (M move : legalMoves) {
                if (clicksOf.apply(move).equals(clicked)) {
                    completed.add(move);
                }
            }
        }
        if (!completed.isEmpty()) {
            reset();
        }
        return completed;
    }

    private List<M> movesStartingWith(List<Cell> cells, List<M> legalMoves) {
        List<M> matching = new ArrayList<>();
        for (M move : legalMoves) {
            List<Cell> clicks = clicksOf.apply(move);
            if (clicks.size() >= cells.size() && clicks.subList(0, cells.size()).equals(cells)) {
                matching.add(move);
            }
        }
        return matching;
    }
}
