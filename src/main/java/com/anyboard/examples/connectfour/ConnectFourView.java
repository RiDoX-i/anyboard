package com.anyboard.examples.connectfour;

import com.anyboard.examples.connectfour.ConnectFour.Disc;
import com.anyboard.game.Cell;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.Token;
import java.awt.Color;
import java.util.List;

public final class ConnectFourView implements BoardView<ConnectFour.State, Cell> {

    private static final Token RED = Token.disc(new Color(214, 64, 69));
    private static final Token YELLOW = Token.disc(new Color(247, 201, 72));

    @Override
    public int rows() {
        return ConnectFour.ROWS;
    }

    @Override
    public int columns() {
        return ConnectFour.COLUMNS;
    }

    @Override
    public Token tokenAt(ConnectFour.State state, Cell cell) {
        Disc disc = state.board().at(cell);
        return disc == null ? null : disc == Disc.RED ? RED : YELLOW;
    }

    @Override
    public List<Cell> clicks(Cell move) {
        return List.of(move);
    }

    @Override
    public String playerName(int player) {
        return player == 0 ? "Red" : "Yellow";
    }

    @Override
    public Color cellColor(Cell cell) {
        return new Color(31, 78, 140);
    }
}
