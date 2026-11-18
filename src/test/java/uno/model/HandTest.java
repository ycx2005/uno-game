package uno.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link Hand}. */
class HandTest {

    private static final Card RED_1 = Card.number(Color.RED, 1);
    private static final Card BLUE_2 = Card.number(Color.BLUE, 2);
    private static final Card GREEN_3 = Card.number(Color.GREEN, 3);

    private Hand hand;

    @BeforeEach
    void setUp() {
        hand = new Hand();
    }

    /** Boundary: a new hand has zero cards. */
    @Test
    void newHandIsEmpty() {
        assertTrue(hand.isEmpty());
        assertEquals(0, hand.size());
    }

    @Test
    void addedCardsKeepTheirOrder() {
        hand.add(RED_1);
        hand.add(BLUE_2);

        assertEquals(RED_1, hand.get(0));
        assertEquals(BLUE_2, hand.get(1));
        assertEquals(2, hand.size());
        assertFalse(hand.isEmpty());
    }

    @Test
    void removeAtReturnsAndRemovesTheCard() {
        hand.add(RED_1);
        hand.add(BLUE_2);

        assertEquals(RED_1, hand.removeAt(0));
        assertEquals(1, hand.size());
        assertEquals(BLUE_2, hand.get(0));
    }

    /** Boundary values: the first (0) and last (size - 1) positions are valid. */
    @Test
    void removeAtFirstAndLastPositions() {
        hand.add(RED_1);
        hand.add(BLUE_2);
        hand.add(GREEN_3);

        assertEquals(GREEN_3, hand.removeAt(2));
        assertEquals(RED_1, hand.removeAt(0));
        assertEquals(BLUE_2, hand.get(0));
    }

    /** Boundary values: -1 and size are just outside the valid positions. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 2})
    void positionsOutsideTheHandAreRejected(int index) {
        hand.add(RED_1);
        hand.add(BLUE_2);

        assertThrows(IndexOutOfBoundsException.class, () -> hand.removeAt(index));
        assertThrows(IndexOutOfBoundsException.class, () -> hand.get(index));
    }
}
