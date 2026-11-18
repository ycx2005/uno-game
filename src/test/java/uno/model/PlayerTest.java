package uno.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
}
