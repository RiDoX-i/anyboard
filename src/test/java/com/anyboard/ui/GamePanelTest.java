package com.anyboard.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anyboard.ai.Player;
import com.anyboard.examples.othello.Othello;
import com.anyboard.examples.othello.OthelloView;
import com.anyboard.game.Cell;
import com.anyboard.game.Match;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Uses the panel without a window, so it also runs on machines without a screen. */
@Timeout(value = 30, unit = TimeUnit.SECONDS)
class GamePanelTest {

    private final Match<Othello.State, Cell> match = new Match<>(new Othello());
    private final Player<Othello.State, Cell> firstMove =
            (game, state) -> game.legalMoves(state).get(0);

    @Test
    void twoPeopleTakeTurns() throws Exception {
        onSwingThread(() -> {
            GamePanel<Othello.State, Cell> panel = new GamePanel<>(match, new OthelloView(), null);
            assertEquals("Black to move", panel.status());

            panel.click(new Cell(2, 3));

            assertEquals("White to move", panel.status());
        });
    }

    @Test
    void theComputerAnswersAndUndoTakesBothMovesBack() throws Exception {
        Othello.State start = match.state();
        GamePanel<?, ?>[] panel = new GamePanel<?, ?>[1];
        onSwingThread(() -> {
            panel[0] = new GamePanel<>(match, new OthelloView(), firstMove);
            panel[0].click(new Cell(2, 3));
            assertEquals("White is thinking...", panel[0].status());
        });

        waitForStatus(panel[0], "Black to move");
        onSwingThread(() -> {
            assertEquals(6, 64 - match.state().board().emptyCells().size());
            panel[0].undo();
            assertEquals(start, match.state());
        });
    }

    @Test
    void ignoresAnAnswerToAMatchThatWasRestarted() throws Exception {
        onSwingThread(() -> {
            GamePanel<?, ?> panel = new GamePanel<>(match, new OthelloView(), firstMove);
            panel.click(new Cell(2, 3));
            panel.restart();
            assertEquals("Black to move", panel.status());
        });

        Thread.sleep(200);
        onSwingThread(() -> assertTrue(match.state().equals(new Othello().start())));
    }

    private static void waitForStatus(GamePanel<?, ?> panel, String expected) throws Exception {
        String[] status = new String[1];
        do {
            Thread.sleep(10);
            onSwingThread(() -> status[0] = panel.status());
        } while (!expected.equals(status[0]));
    }

    private static void onSwingThread(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }
}
