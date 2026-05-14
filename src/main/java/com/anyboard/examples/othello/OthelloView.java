package com.anyboard.examples.othello;

import com.anyboard.examples.othello.Othello.Disc;
import com.anyboard.game.Cell;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.Token;
import java.awt.Color;
import java.util.List;

public final class OthelloView implements BoardView<Othello.State, Cell> {

    private static final Token BLACK = Token.disc(new Color(20, 20, 20));
    private static final Token WHITE = Token.disc(new Color(245, 245, 245));

    @Override
    public int rows() {
        return Othello.SIZE;
    }

    @Override
    public int columns() {
        return Othello.SIZE;
    }

    @Override
    public Token tokenAt(Othello.State state, Cell cell) {
        Disc disc = state.board().at(cell);
        return disc == null ? null : disc == Disc.BLACK ? BLACK : WHITE;
    }

    @Override
    public List<Cell> clicks(Cell move) {
        return List.of(move);
    }

    @Override
    public String playerName(int player) {
        return player == 0 ? "Black" : "White";
    }
}
