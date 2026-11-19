package uno.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link Player}. */
class PlayerTest {

    @Test
    void newPlayerHasNameAndEmptyHand() {
        Player player = new Player("Alice");

        assertEquals("Alice", player.getName());
        assertNotNull(player.getHand());
        assertTrue(player.getHand().isEmpty());
        assertEquals("Alice", player.toString());
    }

    @Test
    void unoFlagStartsFalseAndCanBeChanged() {
        Player player = new Player("Alice");
        assertFalse(player.hasSaidUno());

        player.setSaidUno(true);
        assertTrue(player.hasSaidUno());

        player.setSaidUno(false);
        assertFalse(player.hasSaidUno());
    }

    /** Invalid partition: null, empty and blank names. */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void emptyNamesAreRejected(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Player(name));
    }

    /** Boundary values of the name length: 1 and 20 characters are valid. */
    @ParameterizedTest
    @ValueSource(strings = {"A", "ABCDEFGHIJKLMNOPQRST"})
    void namesAtTheLengthLimitsAreAccepted(String name) {
        assertEquals(name, new Player(name).getName());
    }

    /** Boundary value: 21 characters is just over the limit. */
    @Test
    void nameLongerThanTwentyCharactersIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("ABCDEFGHIJKLMNOPQRSTU"));
    }

    /** Surrounding whitespace is removed and does not count towards the limit. */
    @Test
    void nameIsTrimmed() {
        assertEquals("Bob", new Player("  Bob  ").getName());
        assertEquals(20, new Player(" ABCDEFGHIJKLMNOPQRST ").getName().length());
    }
}
