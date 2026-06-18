package com.anyboard.ui;

import com.anyboard.ai.Player;
import com.anyboard.game.Cell;
import com.anyboard.game.Match;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

/** The content of {@link GameWindow}: whose turn it is, the board and the buttons. */
final class GamePanel<S, M> extends JPanel {

    private static final long serialVersionUID = 1;
    private static final Color BACKGROUND = new Color(22, 26, 23);
    private static final int PEOPLE_ONLY = -1;

    private final transient Match<S, M> match;
    private final transient BoardView<S, M> view;
    private final transient Player<S, M> computer;
    private final transient ClickSelector<M> selector;
    private final BoardCanvas canvas;
    private final JLabel status = new JLabel("", SwingConstants.CENTER);

    /** The player number of the person, or {@code PEOPLE_ONLY}. The computer plays the others. */
    private int person;

    private transient List<Cell> lastMove = List.of();

    /** @param computer the opponent, or {@code null} if only people play */
    GamePanel(Match<S, M> match, BoardView<S, M> view, Player<S, M> computer) {
        super(new BorderLayout());
        this.match = match;
        this.view = view;
        this.computer = computer;
        this.person = computer == null ? PEOPLE_ONLY : 0;
        this.selector = new ClickSelector<>(view::clicks);
        this.canvas = new BoardCanvas(view.rows(), view.columns(), view::cellColor, this::click);

        status.setForeground(Color.WHITE);
        status.setFont(status.getFont().deriveFont(Font.BOLD, 18f));
        status.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        add(status, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(buttons(), BorderLayout.SOUTH);
        refresh();
    }

    String status() {
        return status.getText();
    }

    void click(Cell cell) {
        if (match.isOver() || computerIsToMove()) {
            return;
        }
        List<M> moves = selector.click(cell, match.legalMoves());
        M move = moves.size() > 1 ? ask(moves) : moves.isEmpty() ? null : moves.get(0);
        if (move == null) {
            refresh();
        } else {
            play(move);
        }
    }

    void restart() {
        match.restart();
        positionChanged();
    }

    void undo() {
        match.undoToTurnOf(player -> person == PEOPLE_ONLY || player == person);
        positionChanged();
    }

    private JPanel buttons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 14));
        buttons.setOpaque(false);
        JButton restart = new JButton("New game");
        restart.addActionListener(event -> restart());
        buttons.add(restart);
        JButton undo = new JButton("Undo");
        undo.addActionListener(event -> undo());
        buttons.add(undo);
        if (computer != null) {
            buttons.add(seatChooser());
        }
        return buttons;
    }

    private JComboBox<String> seatChooser() {
        JComboBox<String> seats = new JComboBox<>();
        for (int player = 0; player < match.game().players(); player++) {
            seats.addItem("You are " + view.playerName(player));
        }
        seats.addItem("No computer");
        // Some systems cut off the longest name without this extra room.
        Dimension size = seats.getPreferredSize();
        seats.setPreferredSize(new Dimension(size.width + 24, size.height));
        seats.addActionListener(event -> {
            int seat = seats.getSelectedIndex();
            person = seat < match.game().players() ? seat : PEOPLE_ONLY;
            refresh();
            letComputerMove();
        });
        return seats;
    }

    private void play(M move) {
        match.play(move);
        lastMove = view.clicks(move);
        selector.reset();
        refresh();
        letComputerMove();
    }

    private void positionChanged() {
        lastMove = List.of();
        selector.reset();
        refresh();
        letComputerMove();
    }

    private void refresh() {
        S state = match.state();
        boolean waitsForPerson = !match.isOver() && !computerIsToMove();
        Set<Cell> hints = waitsForPerson ? selector.nextCells(match.legalMoves()) : Set.of();
        canvas.show(cell -> view.tokenAt(state, cell), hints, selector.clicked(), lastMove);
        status.setText(describeTurn());
    }

    private String describeTurn() {
        if (match.isOver()) {
            return match.winner().isPresent()
                    ? view.playerName(match.winner().getAsInt()) + " wins"
                    : "It is a draw";
        }
        String name = view.playerName(match.playerToMove());
        return computerIsToMove() ? name + " is thinking..." : name + " to move";
    }

    private boolean computerIsToMove() {
        return person != PEOPLE_ONLY && match.playerToMove() != person;
    }

    /** Thinks on another thread, so that the window keeps working. */
    private void letComputerMove() {
        if (match.isOver() || !computerIsToMove()) {
            return;
        }
        S state = match.state();
        new SwingWorker<M, Void>() {
            @Override
            protected M doInBackground() {
                return computer.chooseMove(match.game(), state);
            }

            @Override
            protected void done() {
                // The person may have started a new game or taken a move back in the meantime.
                if (match.state() != state || !computerIsToMove()) {
                    return;
                }
                try {
                    play(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    status.setText("The computer failed: " + e.getCause().getMessage());
                    throw new IllegalStateException("The computer could not move", e.getCause());
                }
            }
        }.execute();
    }

    /** Asks which move was meant, such as which piece a pawn turns into. */
    private M ask(List<M> moves) {
        Object[] options = moves.toArray();
        int answer = JOptionPane.showOptionDialog(
                this,
                "Which move?",
                "Choose",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        return answer < 0 ? null : moves.get(answer);
    }
}
