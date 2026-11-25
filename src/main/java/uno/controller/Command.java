package uno.controller;

import java.util.Objects;

import uno.model.Color;

/**
 * A parsed command. {@code cardIndex} is 0-based and only used by {@link CommandType#PLAY};
 * {@code color} is the optional colour for a wild card (null when not given).
 */
public record Command(CommandType type, int cardIndex, Color color) {

    public static final int NO_CARD = -1;

    public Command {
        Objects.requireNonNull(type, "type");
    }

    public static Command of(CommandType type) {
        return new Command(type, NO_CARD, null);
    }

    public static Command play(int cardIndex, Color color) {
        return new Command(CommandType.PLAY, cardIndex, color);
    }
}
