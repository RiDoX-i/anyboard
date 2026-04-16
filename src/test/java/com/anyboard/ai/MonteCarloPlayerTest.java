package com.anyboard.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.examples.connectfour.ConnectFour;
import com.anyboard.examples.pig.Pig;
import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.game.Cell;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MonteCarloPlayerTest {

    @Test
    void takesAWinAndBlocksALoss() {
        assertEquals("c1", chooseAfter("a1", "a2", "b1", "b2"));
        assertEquals("c1", chooseAfter("a1", "b2", "b1"));
    }

    @Test
    void beatsARandomPlayerWithoutAnEvaluator() {
        double[] points =
                Arena.play(new ConnectFour(), List.of(computer(300), new RandomPlayer<>(new Random(1))), 20);

        assertTrue(points[0] >= 18, "won only " + points[0] + " of 20");
    }

    @Test
    void playsDiceGamesWithThreePlayers() {
        double[] points = Arena.play(
                new Pig(3, 50),
                List.of(
                        computer(300),
                        new RandomPlayer<>(new Random(1)),
                        new RandomPlayer<>(new Random(2))),
                30);

        assertTrue(points[0] >= 25, "won only " + points[0] + " of 30");
    }

    /** Holding reaches the goal of 20 points at once, so another roll is only a risk. */
    @Test
    void holdsWhenThatWins() {
        Pig game = new Pig(2, 20);
        Pig.State state = new Pig.State(List.of(15, 19), 0, 5, false);

        Player<Pig.State, Pig.Move> computer = computer(1_000);

        assertEquals(Pig.Move.HOLD, computer.chooseMove(game, state));
    }

    private static String chooseAfter(String... cells) {
        TicTacToe game = new TicTacToe();
        TicTacToe.State state = game.start();
        for (String cell : cells) {
            state = game.play(state, new Cell(cell.charAt(1) - '1', cell.charAt(0) - 'a'));
        }
        Player<TicTacToe.State, Cell> computer = computer(2_000);
        return computer.chooseMove(game, state).toString();
    }

    /** Limited by playouts and seeded, so that the tests do not depend on the speed of the machine. */
    private static <S, M> Player<S, M> computer(int playouts) {
        return new MonteCarloPlayer<>(Duration.ofMinutes(1), playouts, new Random(1));
    }
}
