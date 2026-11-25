package uno.controller;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import uno.model.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    // ----- Robustness ----------------------------------------------------------------------------

    /** Case and extra whitespace are ignored. */
    @ParameterizedTest
    @ValueSource(strings = {"DRAW", "Draw", "  draw  ", "\tdraw"})
    void caseAndWhitespaceAreIgnored(String input) {
        assertEquals(Command.of(CommandType.DRAW), parser.parse(input));
    }

    @Test
    void severalSpacesBetweenArgumentsAreAccepted() {
        assertEquals(Command.play(1, Color.BLUE), parser.parse("play   2   BLUE"));
    }

    /** Short forms of the commands and the colours. */
    @ParameterizedTest
    @CsvSource({"d, DRAW", "h, HELP", "q, QUIT"})
    void shortFormsAreAccepted(String input, CommandType expected) {
        assertEquals(Command.of(expected), parser.parse(input));
    }

    @Test
    void shortFormsOfPlayAndColoursAreAccepted() {
        assertEquals(Command.play(3, Color.YELLOW), parser.parse("p 4 y"));
    }

    /** Boundary value: position 1 is the first valid position. */
    @Test
    void positionOneIsTheFirstCard() {
        assertEquals(0, parser.parse("play 1").cardIndex());
    }

    /** Boundary values: 0 (just below the first position) and negative positions. */
    @ParameterizedTest
    @ValueSource(strings = {"play 0", "play -1"})
    void positionsBelowOneAreRejected(String input) {
        assertThrows(InvalidCommandException.class, () -> parser.parse(input));
    }

    /** Invalid partitions: unknown command, wrong number or type of arguments, unknown colour. */
    @ParameterizedTest
    @ValueSource(strings = {"jump", "play", "play x", "play 1 purple", "play 1 wild", "play 1 red now",
            "draw 2", "uno uno", "play 99999999999"})
    void invalidInputIsRejected(String input) {
        assertThrows(InvalidCommandException.class, () -> parser.parse(input));
    }

    /** Invalid partition: empty, blank and null input. */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void emptyInputIsRejected(String input) {
        assertThrows(InvalidCommandException.class, () -> parser.parse(input));
    }

    @Test
    void errorMessagesExplainTheProblem() {
        InvalidCommandException e = assertThrows(InvalidCommandException.class, () -> parser.parse("jump"));

        assertTrue(e.getMessage().contains("jump"));
    }

    // ----- parseColor ----------------------------------------------------------------------------

    @ParameterizedTest
    @CsvSource({"red, RED", "R, RED", "yellow, YELLOW", "g, GREEN", "' Blue ', BLUE"})
    void coloursAreParsedByNameOrInitial(String input, Color expected) {
        assertEquals(Optional.of(expected), CommandParser.parseColor(input));
    }

    /** Invalid partition: WILD is not a colour that can be chosen; nor are unknown or null names. */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"wild", "purple", "rd"})
    void unknownColoursAreEmpty(String input) {
        assertEquals(Optional.empty(), CommandParser.parseColor(input));
    }
}
