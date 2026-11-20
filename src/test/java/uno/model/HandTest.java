package uno.model;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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

    /** Encapsulation: callers cannot change the hand through the list returned by cards(). */
    @Test
    void cardsViewIsReadOnly() {
        hand.add(RED_1);

        assertThrows(UnsupportedOperationException.class, () -> hand.cards().add(BLUE_2));
        assertEquals(List.of(RED_1), hand.cards());
    }

    /** Partition: at least one card matches the top card. */
    @Test
    void hasPlayableCardWhenOneCardMatches() {
        hand.add(BLUE_2);
        hand.add(RED_1);

        assertTrue(hand.hasPlayableCard(Card.number(Color.RED, 9), Color.RED));
    }

    /** Partition: no card matches the top card. */
    @Test
    void hasNoPlayableCardWhenNothingMatches() {
        hand.add(BLUE_2);
        hand.add(GREEN_3);

        assertFalse(hand.hasPlayableCard(Card.number(Color.RED, 9), Color.RED));
    }

    /** Boundary: an empty hand has no playable card. */
    @Test
    void emptyHandHasNoPlayableCard() {
        assertFalse(hand.hasPlayableCard(Card.number(Color.RED, 9), Color.RED));
    }

    @Test
    void hasCardOfColorDetectsTheColour() {
        hand.add(BLUE_2);

        assertTrue(hand.hasCardOfColor(Color.BLUE));
        assertFalse(hand.hasCardOfColor(Color.RED));
    }

    /** Wild cards do not count as a colour (needed for the Wild Draw Four rule). */
    @ParameterizedTest
    @EnumSource(value = Color.class, names = {"WILD"}, mode = EnumSource.Mode.EXCLUDE)
    void wildCardsDoNotCountAsAnyColour(Color color) {
        hand.add(Card.wild());
        hand.add(Card.wildDrawFour());

        assertFalse(hand.hasCardOfColor(color));
    }

    /** Invalid partition: WILD and null are not colours a player can be asked to match. */
    @Test
    void hasCardOfColorRejectsWildAndNull() {
        hand.add(Card.wild());

        assertThrows(IllegalArgumentException.class, () -> hand.hasCardOfColor(Color.WILD));
        assertThrows(IllegalArgumentException.class, () -> hand.hasCardOfColor(null));
    }

    /** Invalid input: null cards cannot be added. */
    @Test
    void addingNullIsRejected() {
        assertThrows(NullPointerException.class, () -> hand.add(null));
    }
}
