package uno.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import uno.model.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Unit tests for {@link CommandParser}. */
class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    /** One valid example of each command without arguments (equivalence partitions). */
    @ParameterizedTest
    @CsvSource({"draw, DRAW", "pass, PASS", "uno, UNO", "help, HELP", "quit, QUIT"})
    void commandsWithoutArgumentsAreParsed(String input, CommandType expected) {
        assertEquals(Command.of(expected), parser.parse(input));
    }

    /** Positions typed by the user start at 1; the model uses 0-based indices. */
    @Test
    void playConvertsTheOneBasedPositionToAnIndex() {
        Command command = parser.parse("play 3");

        assertEquals(CommandType.PLAY, command.type());
        assertEquals(2, command.cardIndex());
        assertNull(command.color());
    }

    @Test
    void playAcceptsAColourForWildCards() {
        assertEquals(Command.play(0, Color.GREEN), parser.parse("play 1 green"));
    }
}
