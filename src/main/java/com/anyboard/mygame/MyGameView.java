package com.anyboard.mygame;

import com.anyboard.game.Cell;
import com.anyboard.mygame.MyGame.Piece;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.Token;
import java.awt.Color;
import java.util.List;

/** STEP 7: how your game looks in the window. */
public final class MyGameView implements BoardView<MyGame.State, Cell> {

    private static final Token DARK = Token.disc(new Color(20, 20, 20));
    private static final Token LIGHT = Token.disc(new Color(245, 245, 245));

    @Override
    public int rows() {
        return MyGame.ROWS;
    }

    @Override
    public int columns() {
        return MyGame.COLUMNS;
    }

    /** What to draw on a cell, or {@code null} for nothing. */
    @Override
    public Token tokenAt(MyGame.State state, Cell cell) {
        Piece piece = state.board().at(cell);
        return piece == null ? null : piece == Piece.DARK ? DARK : LIGHT;
    }

    /** The cells to click for a move. Return two cells if a piece moves from one to the other. */
    @Override
    public List<Cell> clicks(Cell move) {
        return List.of(move);
    }

    @Override
    public String playerName(int player) {
        return player == 0 ? "Dark" : "Light";
    }
}
