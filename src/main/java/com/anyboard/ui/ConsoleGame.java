package com.anyboard.ui;

import com.anyboard.ai.Player;
import com.anyboard.game.Match;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Plays any game in the terminal. It prints the state with {@code toString} and numbers the legal
 * moves, so you can try out your rules before you draw anything.
 */
public final class ConsoleGame<S, M> {

    private final Match<S, M> match;
    private final Map<Integer, Player<S, M>> computers;
    private final Scanner in;
    private final PrintStream out;

    /**
     * @param computers who plays for which player number. People play the numbers that are missing,
     *     so an empty map is a match between people.
     */
    public ConsoleGame(Match<S, M> match, Map<Integer, Player<S, M>> computers) {
        this(match, computers, System.in, System.out);
    }

    ConsoleGame(
            Match<S, M> match, Map<Integer, Player<S, M>> computers, InputStream in, PrintStream out) {
        this.match = match;
        this.computers = Map.copyOf(computers);
        this.in = new Scanner(in);
        this.out = out;
    }

    /** Plays until the match is over or somebody types quit. */
    public void run() {
        while (!match.isOver()) {
            printState();
            int player = match.playerToMove();
            Player<S, M> computer = computers.get(player);
            if (computer != null) {
                M move = computer.chooseMove(match.game(), match.state());
                out.println(name(player) + " (computer) plays " + move);
                match.play(move);
            } else if (!askPerson(player)) {
                return;
            }
        }
        printState();
        out.println(match.winner().isPresent()
                ? name(match.winner().getAsInt()) + " wins"
                : "It is a draw");
    }

    private void printState() {
        out.println();
        if (!match.luck().isEmpty()) {
            out.println("Luck brings " + match.luck());
        }
        out.println(match.state());
        out.println();
    }

    /** Returns false if the person wants to stop. */
    private boolean askPerson(int player) {
        List<M> moves = match.legalMoves();
        for (int i = 0; i < moves.size(); i++) {
            out.print((i + 1) + ") " + moves.get(i) + "  ");
        }
        out.println();
        while (true) {
            out.print(name(player) + ", type a number, undo or quit: ");
            out.flush();
            if (!in.hasNextLine()) {
                return false;
            }
            String typed = in.nextLine().trim();
            if (typed.equals("quit")) {
                return false;
            }
            if (typed.equals("undo")) {
                match.undoToTurnOf(seat -> !computers.containsKey(seat));
                return true;
            }
            int number = typed.matches("\\d{1,6}") ? Integer.parseInt(typed) : 0;
            if (number >= 1 && number <= moves.size()) {
                match.play(moves.get(number - 1));
                return true;
            }
            out.println("That is not one of the moves");
        }
    }

    private static String name(int player) {
        return "Player " + (player + 1);
    }
}
