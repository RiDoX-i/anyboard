package com.anyboard.ui;

import com.anyboard.ai.Player;
import com.anyboard.game.Game;
import com.anyboard.game.Match;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/** A window to play a game in, with hints, undo and an optional computer opponent. */
public final class GameWindow {

    private GameWindow() {}

    /** Opens a window to play against the computer. */
    public static <S, M> void open(
            String title, Game<S, M> game, BoardView<S, M> view, Player<S, M> computer) {
        SwingUtilities.invokeLater(() -> {
            useSystemLook();
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GamePanel<>(new Match<>(game), view, computer));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /** Opens a window for people only, which is all you need before your game has an AI. */
    public static <S, M> void open(String title, Game<S, M> game, BoardView<S, M> view) {
        open(title, game, view, null);
    }

    private static void useSystemLook() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // The buttons look like plain Java ones, and everything still works.
        }
    }
}
