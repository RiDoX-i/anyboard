package com.anyboard.examples.kalah;

import com.anyboard.game.Cell;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.Token;
import java.awt.Color;
import java.util.List;

/**
 * Puts a game without a grid on one: the pits of the first player run along the bottom, those of
 * the second along the top, and the stores are at the ends.
 */
public final class KalahView implements BoardView<Kalah.State, Integer> {

    private static final Color PIT = new Color(150, 111, 72);
    private static final Color STORE = new Color(112, 78, 47);
    private static final int STORE_OF_FIRST = Kalah.store(0);
    private static final int STORE_OF_SECOND = Kalah.store(1);

    @Override
    public int rows() {
        return 2;
    }

    @Override
    public int columns() {
        return Kalah.PITS + 2;
    }

    @Override
    public Token tokenAt(Kalah.State state, Cell cell) {
        for (int pit = 0; pit <= STORE_OF_SECOND; pit++) {
            if (cellOf(pit).equals(cell)) {
                return Token.text(String.valueOf(state.seeds().get(pit)));
            }
        }
        return null;
    }

    @Override
    public List<Cell> clicks(Integer pit) {
        return List.of(cellOf(pit));
    }

    @Override
    public String playerName(int player) {
        return player == 0 ? "Bottom" : "Top";
    }

    @Override
    public Color cellColor(Cell cell) {
        return cell.column() == 0 || cell.column() == columns() - 1 ? STORE : PIT;
    }

    private static Cell cellOf(int pit) {
        return pit <= STORE_OF_FIRST ? new Cell(1, pit + 1) : new Cell(0, STORE_OF_SECOND - pit);
    }
}
