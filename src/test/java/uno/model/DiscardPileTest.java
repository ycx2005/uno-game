package uno.model;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link DiscardPile}. */
class DiscardPileTest {

    private static final Card RED_1 = Card.number(Color.RED, 1);
    private static final Card BLUE_2 = Card.number(Color.BLUE, 2);
    private static final Card GREEN_3 = Card.number(Color.GREEN, 3);

    private DiscardPile pile;

    @BeforeEach
    void setUp() {
        pile = new DiscardPile();
    }

    @Test
    void lastPlacedCardIsOnTop() {
        pile.place(RED_1);
        pile.place(BLUE_2);

        assertEquals(BLUE_2, pile.top());
        assertEquals(2, pile.size());
    }

    @Test
    void takeAllButTopReturnsTheCardsUnderTheTop() {
        pile.place(RED_1);
        pile.place(BLUE_2);
        pile.place(GREEN_3);

        assertEquals(List.of(RED_1, BLUE_2), pile.takeAllButTop());
    }

    /** The top card stays on the pile after recycling the rest. */
    @Test
    void takeAllButTopKeepsTheTopCard() {
        pile.place(RED_1);
        pile.place(BLUE_2);
        pile.place(GREEN_3);

        pile.takeAllButTop();

        assertEquals(GREEN_3, pile.top());
        assertEquals(1, pile.size());
    }

    /** Boundary: with a single card there is nothing to recycle. */
    @Test
    void takeAllButTopWithOneCardReturnsNothing() {
        pile.place(RED_1);

        assertTrue(pile.takeAllButTop().isEmpty());
        assertEquals(RED_1, pile.top());
    }

    /** Boundary: an empty pile returns an empty list instead of failing. */
    @Test
    void takeAllButTopOnAnEmptyPileReturnsNothing() {
        assertTrue(pile.takeAllButTop().isEmpty());
        assertTrue(pile.isEmpty());
    }

    /** Boundary: an empty pile has no top card. */
    @Test
    void topOfAnEmptyPileThrows() {
        assertThrows(IllegalStateException.class, pile::top);
    }

    /** Invalid input: null cards are rejected. */
    @Test
    void placingNullIsRejected() {
        assertThrows(NullPointerException.class, () -> pile.place(null));
    }
}
