package uno.controller;

import uno.model.Color;

/** Turns the text typed by a player into a {@link Command}. */
public class CommandParser {

    /** Positions typed by the user are 1-based; the model uses 0-based indices. */
    public Command parse(String input) {
        String[] tokens = input.split(" ");
        CommandType type = CommandType.valueOf(tokens[0].toUpperCase());
        if (type == CommandType.PLAY) {
            int position = Integer.parseInt(tokens[1]);
            Color color = tokens.length > 2 ? Color.valueOf(tokens[2].toUpperCase()) : null;
            return Command.play(position - 1, color);
        }
        return Command.of(type);
    }
}
