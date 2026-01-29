package com.anyboard.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.examples.tictactoe.TicTacToe;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class MatchTest {

    private final Match<TicTacToe.State, Cell> match = new Match<>(new TicTacToe());

    @Test
    void refusesIllegalMoves() {
        match.play(new Cell(1, 1));

        assertThrows(IllegalArgumentException.class, () -> match.play(new Cell(1, 1)));
        assertThrows(IllegalArgumentException.class, () -> match.play(new Cell(3, 3)));
        assertEquals(1, match.playerToMove());
    }

    @Test
    void takesBackEveryMoveUpToTheStart() {
        TicTacToe.State start = match.state();
        match.play(new Cell(1, 1));
        TicTacToe.State afterOne = match.state();
        match.play(new Cell(0, 0));

        assertTrue(match.undo());
        assertEquals(afterOne, match.state());
        assertTrue(match.undo());
        assertEquals(start, match.state());
        assertFalse(match.undo());
    }

    @Test
    void namesTheWinnerOnceTheMatchIsOver() {
        playCells("a1", "a2", "b1", "b2");
        assertEquals(OptionalInt.empty(), match.winner());

        playCells("c1");

        assertTrue(match.isOver());
        assertEquals(OptionalInt.of(0), match.winner());
    }

    @Test
    void aDrawHasNoWinner() {
        playCells("a1", "b2", "c3", "b1", "b3", "a3", "c1", "c2", "a2");

        assertTrue(match.isOver());
        assertEquals(OptionalInt.empty(), match.winner());
    }

    @Test
    void restartForgetsTheOldMatch() {
        TicTacToe.State start = match.state();
        playCells("a1", "b2");

        match.restart();

        assertEquals(start, match.state());
        assertFalse(match.undo());
    }

    private void playCells(String... names) {
        for (String name : names) {
            match.play(new Cell(name.charAt(1) - '1', name.charAt(0) - 'a'));
        }
    }
}
