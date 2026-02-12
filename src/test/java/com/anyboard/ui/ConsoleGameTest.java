package com.anyboard.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.Player;
import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.game.Cell;
import com.anyboard.game.Match;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConsoleGameTest {

    private final Match<TicTacToe.State, Cell> match = new Match<>(new TicTacToe());
    private final Player<TicTacToe.State, Cell> firstMove =
            (game, state) -> game.legalMoves(state).get(0);

    @Test
    void twoPeopleCanFinishAMatch() {
        String output = run(Map.of(), "1\n3\n1\n2\n1\n");

        assertTrue(match.isOver());
        assertTrue(output.endsWith("Player 1 wins" + System.lineSeparator()), output);
    }

    @Test
    void asksAgainAfterAWrongAnswer() {
        String output = run(Map.of(), "hello\n10\n5\nquit\n");

        assertTrue(output.contains("That is not one of the moves"));
        assertEquals("b2", match.state().board().cellsWith(TicTacToe.Mark.X).get(0).toString());
    }

    @Test
    void undoAlsoTakesBackTheAnswerOfTheComputer() {
        run(Map.of(1, firstMove), "5\nundo\nquit\n");

        assertEquals(9, match.legalMoves().size());
        assertEquals(0, match.playerToMove());
    }

    @Test
    void stopsWhenThereIsNothingLeftToRead() {
        run(Map.of(), "1\n");

        assertFalse(match.isOver());
    }

    private String run(Map<Integer, Player<TicTacToe.State, Cell>> computers, String typed) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new ConsoleGame<>(
                match,
                computers,
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8)).run();
        return output.toString(StandardCharsets.UTF_8);
    }
}
