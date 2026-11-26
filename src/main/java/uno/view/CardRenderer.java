package uno.view;

import uno.model.Card;
import uno.model.Color;

/** Formats cards and colours for the terminal, optionally with ANSI colours. */
public class CardRenderer {

    private static final String RESET = "\u001B[0m";

    private final boolean ansi;

    /** @param ansi whether to use ANSI escape codes (supported by Windows Terminal, macOS and Linux) */
    public CardRenderer(boolean ansi) {
        this.ansi = ansi;
    }

    public String render(Card card) {
        return paint("[" + card + "]", card.getColor());
    }

    public String render(Color color) {
        return paint(color.name(), color);
    }

    private String paint(String text, Color color) {
        if (!ansi) {
            return text;
        }
        return code(color) + text + RESET;
    }

    private static String code(Color color) {
        return switch (color) {
            case RED -> "\u001B[1;31m";
            case YELLOW -> "\u001B[1;33m";
            case GREEN -> "\u001B[1;32m";
            case BLUE -> "\u001B[1;34m";
            case WILD -> "\u001B[1;35m";
        };
    }
}
