package uno.controller;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import uno.model.Color;

/**
 * Turns the text typed by a player into a {@link Command}.
 *
 * <p>Accepted input (case-insensitive, extra whitespace ignored):
 * {@code play <n> [colour]} or {@code p <n> [colour]}, {@code draw} or {@code d}, {@code pass},
 * {@code uno}, {@code help} or {@code h}, {@code quit} or {@code q}. Colours are red, yellow, green,
 * blue or their initials. Positions are 1-based for the user and converted to 0-based indices.
 */
public class CommandParser {

    private static final Map<String, CommandType> KEYWORDS = Map.ofEntries(
            Map.entry("play", CommandType.PLAY), Map.entry("p", CommandType.PLAY),
            Map.entry("draw", CommandType.DRAW), Map.entry("d", CommandType.DRAW),
            Map.entry("pass", CommandType.PASS),
            Map.entry("uno", CommandType.UNO),
            Map.entry("help", CommandType.HELP), Map.entry("h", CommandType.HELP),
            Map.entry("quit", CommandType.QUIT), Map.entry("q", CommandType.QUIT));

    private static final Map<String, Color> COLOURS = Map.of(
            "red", Color.RED, "r", Color.RED,
            "yellow", Color.YELLOW, "y", Color.YELLOW,
            "green", Color.GREEN, "g", Color.GREEN,
            "blue", Color.BLUE, "b", Color.BLUE);

    /**
     * @throws InvalidCommandException if the input is not a valid command; the message explains why
     */
    public Command parse(String input) {
        if (input == null || input.isBlank()) {
            throw new InvalidCommandException("Type a command, or 'help' to see them all");
        }
        // Locale.ROOT: toLowerCase must not depend on the user's locale (e.g. Turkish dotless i).
        String[] tokens = input.strip().toLowerCase(Locale.ROOT).split("\\s+");
        CommandType type = KEYWORDS.get(tokens[0]);
        if (type == null) {
            throw new InvalidCommandException("Unknown command '" + tokens[0] + "'. Type 'help' to see the commands");
        }
        if (type == CommandType.PLAY) {
            return parsePlay(tokens);
        }
        if (tokens.length > 1) {
            throw new InvalidCommandException("'" + tokens[0] + "' does not take any arguments");
        }
        return Command.of(type);
    }

    private static Command parsePlay(String[] tokens) {
        if (tokens.length < 2 || tokens.length > 3) {
            throw new InvalidCommandException("Usage: play <position> [colour], for example 'play 2' or 'play 5 red'");
        }
        int position;
        try {
            position = Integer.parseInt(tokens[1]);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("'" + tokens[1] + "' is not a card position");
        }
        if (position < 1) {
            throw new InvalidCommandException("Card positions start at 1");
        }
        Color colour = null;
        if (tokens.length == 3) {
            colour = parseColor(tokens[2]).orElseThrow(() -> new InvalidCommandException(
                    "Unknown colour '" + tokens[2] + "': use red, yellow, green or blue"));
        }
        return Command.play(position - 1, colour);
    }

    /** @return the colour named by {@code text} (full name or initial, any case), or empty */
    public static Optional<Color> parseColor(String text) {
        if (text == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(COLOURS.get(text.strip().toLowerCase(Locale.ROOT)));
    }
}
