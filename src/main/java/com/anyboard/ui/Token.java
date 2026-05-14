package com.anyboard.ui;

import java.awt.Color;

/**
 * What to draw on a cell.
 *
 * @param disc the colour of a round piece, or {@code null} for none
 * @param text a letter, number or symbol such as ♞, or an empty text for none
 */
public record Token(Color disc, String text) {

    public static Token disc(Color color) {
        return new Token(color, "");
    }

    public static Token text(String text) {
        return new Token(null, text);
    }
}
