package com.anyboard;

import com.anyboard.ai.AlphaBetaPlayer;
import com.anyboard.ai.Evaluator;
import com.anyboard.ai.MonteCarloPlayer;
import com.anyboard.ai.Player;
import com.anyboard.examples.connectfour.ConnectFour;
import com.anyboard.examples.connectfour.ConnectFourEvaluator;
import com.anyboard.examples.connectfour.ConnectFourView;
import com.anyboard.examples.kalah.Kalah;
import com.anyboard.examples.kalah.KalahEvaluator;
import com.anyboard.examples.kalah.KalahView;
import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.othello.OthelloEvaluator;
import com.anyboard.examples.othello.OthelloView;
import com.anyboard.examples.pig.Pig;
import com.anyboard.examples.tictactoe.TicTacToe;
import com.anyboard.examples.tictactoe.TicTacToeView;
import com.anyboard.game.Game;
import com.anyboard.game.Match;
import com.anyboard.mygame.MyGame;
import com.anyboard.mygame.MyGameView;
import com.anyboard.ui.BoardView;
import com.anyboard.ui.ConsoleGame;
import com.anyboard.ui.GameWindow;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Starts one of the games against the computer. */
public final class Main {

    private static final Duration THINKING_TIME = Duration.ofSeconds(1);
    private static final String USAGE = """
            Usage: java -jar anyboard.jar <game> [--console]

            Games:
              mygame       the empty game, for you to change
              tictactoe    Tic-tac-toe
              connectfour  Connect Four
              othello      Othello
              kalah        Kalah
              pig          Pig, a dice game for the terminal

            --console plays in the terminal instead of a window.""";

    private Main() {}

    public static void main(String[] args) {
        List<String> typed = List.of(args);
        boolean console = typed.contains("--console");
        String name = typed.stream().filter(arg -> !arg.startsWith("--")).findFirst().orElse("");
        switch (name) {
            case "mygame" -> start(
                    "My game",
                    new MyGame(),
                    new MyGameView(),
                    new MonteCarloPlayer<>(THINKING_TIME),
                    console);
            case "tictactoe" -> start(
                    "Tic-tac-toe",
                    new TicTacToe(),
                    new TicTacToeView(),
                    new AlphaBetaPlayer<>(Evaluator.none(), THINKING_TIME),
                    console);
            case "connectfour" -> start(
                    "Connect Four",
                    new ConnectFour(),
                    new ConnectFourView(),
                    new AlphaBetaPlayer<>(new ConnectFourEvaluator(), THINKING_TIME),
                    console);
            case "othello" -> start(
                    "Othello",
                    new Othello(),
                    new OthelloView(),
                    new AlphaBetaPlayer<>(new OthelloEvaluator(), THINKING_TIME),
                    console);
            case "kalah" -> start(
                    "Kalah",
                    new Kalah(),
                    new KalahView(),
                    new AlphaBetaPlayer<>(new KalahEvaluator(), THINKING_TIME),
                    console);
            case "pig" -> startInTerminal(new Pig(2, 100), new MonteCarloPlayer<>(THINKING_TIME));
            default -> System.out.println(USAGE);
        }
    }

    private static <S, M> void start(
            String title,
            Game<S, M> game,
            BoardView<S, M> view,
            Player<S, M> computer,
            boolean console) {
        if (console) {
            startInTerminal(game, computer);
        } else {
            GameWindow.open(title, game, view, computer);
        }
    }

    /** You are the first player and the computer is the second. */
    private static <S, M> void startInTerminal(Game<S, M> game, Player<S, M> computer) {
        new ConsoleGame<>(new Match<>(game), Map.of(1, computer)).run();
    }
}
