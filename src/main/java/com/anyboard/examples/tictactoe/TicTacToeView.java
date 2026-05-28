package com.anyboard.examples.tictactoe;

import com.anyboard.examples.tictactoe.TicTacToe.Mark;
import com.anyboard.game.Cell;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.Token;
import java.awt.Color;
import java.util.List;

public final class TicTacToeView implements BoardView<TicTacToe.State, Cell> {

    @Override
    public int rows() {
        return 3;
    }

    @Override
    public int columns() {
        return 3;
    }

    @Override
    public Token tokenAt(TicTacToe.State state, Cell cell) {
        Mark mark = state.board().at(cell);
        return mark == null ? null : Token.text(mark.name());
    }

    @Override
    public List<Cell> clicks(Cell move) {
        return List.of(move);
    }

    @Override
    public String playerName(int player) {
        return Mark.values()[player].name();
    }

    @Override
    public Color cellColor(Cell cell) {
        return new Color(52, 73, 94);
    }
}
