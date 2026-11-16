package uno.model;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
