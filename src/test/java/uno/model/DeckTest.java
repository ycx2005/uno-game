package uno.model;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link Deck}. */
class DeckTest {

    private static final Card RED_1 = Card.number(Color.RED, 1);
    private static final Card BLUE_2 = Card.number(Color.BLUE, 2);
    private static final Card GREEN_3 = Card.number(Color.GREEN, 3);

    /** The first element of the list is the top of the deck. */
    @Test
    void drawReturnsCardsFromTheTop() {
        Deck deck = new Deck(List.of(RED_1, BLUE_2, GREEN_3));

        assertEquals(RED_1, deck.draw());
        assertEquals(BLUE_2, deck.draw());
        assertEquals(1, deck.size());
    }

    /** Equivalence partitions of size: a deck with cards and an empty deck. */
    @Test
    void sizeAndEmptinessAreReported() {
        Deck deck = new Deck(List.of(RED_1, BLUE_2, GREEN_3));

        assertEquals(3, deck.size());
        assertFalse(deck.isEmpty());
        assertTrue(new Deck(List.of()).isEmpty());
    }

    /** The constructor copies the list: changing the original afterwards does not change the deck. */
    @Test
    void constructorCopiesTheList() {
        List<Card> source = new ArrayList<>(List.of(RED_1));
        Deck deck = new Deck(source);

        source.clear();

        assertEquals(1, deck.size());
    }
}
