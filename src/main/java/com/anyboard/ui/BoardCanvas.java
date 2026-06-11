package com.anyboard.ui;

import com.anyboard.game.Cell;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JComponent;

/** Draws the grid, the tokens and the hints, and reports which cell was clicked. */
final class BoardCanvas extends JComponent {

    private static final long serialVersionUID = 1;
    private static final int PREFERRED_CELL_SIZE = 72;
    private static final Color LINE = new Color(0, 0, 0, 70);
    private static final Color HINT = new Color(255, 225, 60, 200);
    private static final Color SELECTED = new Color(255, 225, 60);
    private static final Color LAST_MOVE = new Color(255, 255, 255, 150);

    private final int rows;
    private final int columns;
    private final transient Function<Cell, Color> colors;
    private transient Function<Cell, Token> tokens = cell -> null;
    private transient Collection<Cell> hints = List.of();
    private transient Collection<Cell> selected = List.of();
    private transient Collection<Cell> lastMove = List.of();

    BoardCanvas(int rows, int columns, Function<Cell, Color> colors, Consumer<Cell> onClick) {
        this.rows = rows;
        this.columns = columns;
        this.colors = colors;
        setPreferredSize(new Dimension(columns * PREFERRED_CELL_SIZE, rows * PREFERRED_CELL_SIZE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                int column = Math.floorDiv(event.getX() - left(), cellSize());
                int row = Math.floorDiv(event.getY() - top(), cellSize());
                if (row >= 0 && row < rows && column >= 0 && column < columns) {
                    onClick.accept(new Cell(row, column));
                }
            }
        });
    }

    void show(
            Function<Cell, Token> tokens,
            Collection<Cell> hints,
            Collection<Cell> selected,
            Collection<Cell> lastMove) {
        this.tokens = tokens;
        this.hints = hints;
        this.selected = selected;
        this.lastMove = lastMove;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int size = cellSize();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                Cell cell = new Cell(row, column);
                paintCell(g, cell, left() + column * size, top() + row * size, size);
            }
        }
        g.dispose();
    }

    private void paintCell(Graphics2D g, Cell cell, int x, int y, int size) {
        g.setColor(colors.apply(cell));
        g.fillRect(x, y, size, size);
        g.setColor(LINE);
        g.drawRect(x, y, size, size);
        if (selected.contains(cell) || lastMove.contains(cell)) {
            int width = Math.max(2, size / 24);
            g.setStroke(new BasicStroke(width));
            g.setColor(selected.contains(cell) ? SELECTED : LAST_MOVE);
            g.drawRect(x + width, y + width, size - 2 * width, size - 2 * width);
            g.setStroke(new BasicStroke(1));
        }
        Token token = tokens.apply(cell);
        if (token != null) {
            paintToken(g, token, x, y, size);
        }
        if (hints.contains(cell)) {
            paintHint(g, token != null, x, y, size);
        }
    }

    /** A dot on an empty cell, or a ring around a token so that it stays readable. */
    private static void paintHint(Graphics2D g, boolean ring, int x, int y, int size) {
        g.setColor(HINT);
        if (ring) {
            int diameter = size * 5 / 6;
            g.setStroke(new BasicStroke(Math.max(2, size / 24)));
            g.drawOval(x + (size - diameter) / 2, y + (size - diameter) / 2, diameter, diameter);
            g.setStroke(new BasicStroke(1));
        } else {
            int dot = size / 5;
            g.fillOval(x + (size - dot) / 2, y + (size - dot) / 2, dot, dot);
        }
    }

    private static void paintToken(Graphics2D g, Token token, int x, int y, int size) {
        Color textColor = Color.WHITE;
        if (token.disc() != null) {
            int disc = size * 3 / 4;
            g.setColor(token.disc());
            g.fillOval(x + (size - disc) / 2, y + (size - disc) / 2, disc, disc);
            textColor = isLight(token.disc()) ? Color.BLACK : Color.WHITE;
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, size / 2));
        g.setColor(textColor);
        FontMetrics metrics = g.getFontMetrics();
        int textX = x + (size - metrics.stringWidth(token.text())) / 2;
        int textY = y + (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g.drawString(token.text(), textX, textY);
    }

    private static boolean isLight(Color color) {
        return 0.3 * color.getRed() + 0.6 * color.getGreen() + 0.1 * color.getBlue() > 140;
    }

    private int cellSize() {
        return Math.max(1, Math.min((getWidth() - 1) / columns, (getHeight() - 1) / rows));
    }

    private int left() {
        return (getWidth() - columns * cellSize()) / 2;
    }

    private int top() {
        return (getHeight() - rows * cellSize()) / 2;
    }
}
