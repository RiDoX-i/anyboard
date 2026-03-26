package com.anyboard.examples.connectfour;

import com.anyboard.ai.Evaluator;
import com.anyboard.examples.connectfour.ConnectFour.Disc;
import com.anyboard.game.Board;
import com.anyboard.game.Cell;
import com.anyboard.game.Direction;
import java.util.ArrayList;
import java.util.List;

/** Counts the lines of four that a player can still complete. Fuller lines are worth more. */
public final class ConnectFourEvaluator implements Evaluator<ConnectFour.State> {

    private static final int[] VALUE_OF_DISCS = {0, 1, 5, 25, 0};
    private static final List<List<Cell>> LINES = lines();

    @Override
    public double evaluate(ConnectFour.State state, int player) {
        Disc mine = Disc.values()[player];
        int score = 0;
        for (List<Cell> line : LINES) {
            int my = 0;
            int their = 0;
            for (Cell cell : line) {
                Disc disc = state.board().at(cell);
                if (disc == mine) {
                    my++;
                } else if (disc != null) {
                    their++;
                }
            }
            if (their == 0) {
                score += VALUE_OF_DISCS[my];
            } else if (my == 0) {
                score -= VALUE_OF_DISCS[their];
            }
        }
        return score;
    }

    private static List<List<Cell>> lines() {
        Board<Disc> board = Board.empty(ConnectFour.ROWS, ConnectFour.COLUMNS);
        List<List<Cell>> lines = new ArrayList<>();
        for (Cell start : board.cells()) {
            for (Direction direction : Direction.LINES) {
                List<Cell> line = new ArrayList<>();
                for (Cell cell = start;
                        board.contains(cell) && line.size() < ConnectFour.GOAL;
                        cell = cell.step(direction)) {
                    line.add(cell);
                }
                if (line.size() == ConnectFour.GOAL) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }
}
