package uno.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Card}.
 *
 * <p>Techniques: equivalence partitioning of the card kinds, boundary values of the number range and
 * decision coverage (white box) of {@link Card#canBePlayedOn(Card, Color)}.
 */
class CardTest {

    // ----- Factories: valid partitions -----------------------------------------------------------

    /** Valid partition: a number card keeps its colour, type and number. */
    @Test
    void numberCardStoresColourTypeAndNumber() {
        Card card = Card.number(Color.RED, 7);

        assertEquals(Color.RED, card.getColor());
        assertEquals(CardType.NUMBER, card.getType());
        assertEquals(7, card.getNumber());
        assertFalse(card.isWild());
    }

    /** Valid partition: every coloured action type can be created and carries no number. */
    @ParameterizedTest
    @EnumSource(value = CardType.class, names = {"SKIP", "REVERSE", "DRAW_TWO"})
    void actionCardStoresColourAndType(CardType type) {
        Card card = Card.action(Color.BLUE, type);

        assertEquals(Color.BLUE, card.getColor());
        assertEquals(type, card.getType());
        assertEquals(Card.NO_NUMBER, card.getNumber());
        assertFalse(card.isWild());
    }

    /** Valid partition: both wild factories create WILD-coloured wild cards. */
    @Test
    void wildCardsAreWildColoured() {
        assertEquals(CardType.WILD, Card.wild().getType());
        assertEquals(CardType.WILD_DRAW_FOUR, Card.wildDrawFour().getType());
        assertEquals(Color.WILD, Card.wild().getColor());
        assertEquals(Color.WILD, Card.wildDrawFour().getColor());
        assertTrue(Card.wild().isWild());
        assertTrue(Card.wildDrawFour().isWild());
    }

    // ----- Factories: boundaries and invalid partitions ------------------------------------------

    /** Boundary values: 0 and 9 are the limits of the valid number range. */
    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void numbersAtTheLimitsOfTheRangeAreAccepted(int number) {
        assertEquals(number, Card.number(Color.GREEN, number).getNumber());
    }

    /** Boundary values (-1, 10) just outside the range, plus extreme values of the invalid partitions. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 10, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void numbersOutsideTheRangeAreRejected(int number) {
        assertThrows(IllegalArgumentException.class, () -> Card.number(Color.GREEN, number));
    }

    /** Invalid partition: coloured cards cannot be WILD-coloured or have no colour. */
    @Test
    void colouredCardsRejectWildOrNullColour() {
        assertThrows(IllegalArgumentException.class, () -> Card.number(Color.WILD, 5));
        assertThrows(IllegalArgumentException.class, () -> Card.number(null, 5));
        assertThrows(IllegalArgumentException.class, () -> Card.action(Color.WILD, CardType.SKIP));
        assertThrows(IllegalArgumentException.class, () -> Card.action(null, CardType.SKIP));
    }

    /** Invalid partition: the action factory only accepts SKIP, REVERSE and DRAW_TWO. */
    @ParameterizedTest
    @EnumSource(value = CardType.class, names = {"NUMBER", "WILD", "WILD_DRAW_FOUR"})
    void actionFactoryRejectsTypesThatAreNotColouredActions(CardType type) {
        assertThrows(IllegalArgumentException.class, () -> Card.action(Color.RED, type));
    }

    /** Invalid partition: a null type is rejected. */
    @Test
    void actionFactoryRejectsNullType() {
        assertThrows(IllegalArgumentException.class, () -> Card.action(Color.RED, null));
    }

    // ----- canBePlayedOn --------------------------------------------------------------------------

    /** Partition "same colour": a card of the active colour is playable whatever its number. */
    @Test
    void cardOfTheActiveColourIsPlayable() {
        assertTrue(Card.number(Color.RED, 3).canBePlayedOn(Card.number(Color.RED, 8), Color.RED));
    }

    /** Partition "same number": a number card matching the top number is playable in any colour. */
    @Test
    void cardWithTheSameNumberIsPlayable() {
        assertTrue(Card.number(Color.BLUE, 8).canBePlayedOn(Card.number(Color.RED, 8), Color.RED));
    }

    /** Partition "nothing matches": different colour and different number. */
    @Test
    void cardWithDifferentColourAndNumberIsNotPlayable() {
        assertFalse(Card.number(Color.BLUE, 3).canBePlayedOn(Card.number(Color.RED, 8), Color.RED));
    }

    /** Partition "same symbol": an action card matches the same action of another colour. */
    @Test
    void actionWithTheSameSymbolIsPlayable() {
        Card redSkip = Card.action(Color.RED, CardType.SKIP);

        assertTrue(Card.action(Color.BLUE, CardType.SKIP).canBePlayedOn(redSkip, Color.RED));
    }

    /**
     * White box: two different action cards both have NO_NUMBER, so comparing numbers alone would
     * wrongly make them match.
     */
    @Test
    void actionWithADifferentSymbolAndColourIsNotPlayable() {
        Card redSkip = Card.action(Color.RED, CardType.SKIP);

        assertFalse(Card.action(Color.BLUE, CardType.REVERSE).canBePlayedOn(redSkip, Color.RED));
    }

    /** Partition: a number card does not match an action card of another colour. */
    @Test
    void numberCardOnActionOfAnotherColourIsNotPlayable() {
        Card redDrawTwo = Card.action(Color.RED, CardType.DRAW_TWO);

        assertFalse(Card.number(Color.BLUE, 5).canBePlayedOn(redDrawTwo, Color.RED));
    }

    /** Partition "wild": both wild cards can be played whatever the active colour. */
    @ParameterizedTest
    @EnumSource(value = Color.class, names = {"WILD"}, mode = EnumSource.Mode.EXCLUDE)
    void wildCardsArePlayableOnAnything(Color activeColor) {
        Card top = Card.number(activeColor, 1);

        assertTrue(Card.wild().canBePlayedOn(top, activeColor));
        assertTrue(Card.wildDrawFour().canBePlayedOn(top, activeColor));
    }

    /** After a wild card only the declared colour matters, not the colour printed on the wild. */
    @Test
    void afterAWildOnlyTheDeclaredColourMatches() {
        Card top = Card.wild();

        assertTrue(Card.number(Color.GREEN, 4).canBePlayedOn(top, Color.GREEN));
        assertFalse(Card.number(Color.RED, 4).canBePlayedOn(top, Color.GREEN));
    }

    /** Invalid input: a null top card is a programming error. */
    @Test
    void nullTopCardIsRejected() {
        assertThrows(NullPointerException.class, () -> Card.wild().canBePlayedOn(null, Color.RED));
    }

    // ----- Value semantics ------------------------------------------------------------------------

    /** Cards are values: two cards with the same colour, type and number are equal. */
    @Test
    void cardsWithTheSameValuesAreEqual() {
        assertEquals(Card.number(Color.RED, 5), Card.number(Color.RED, 5));
        assertEquals(Card.number(Color.RED, 5).hashCode(), Card.number(Color.RED, 5).hashCode());
        assertEquals(Card.wild(), Card.wild());
    }

    /** Changing any single attribute gives a different card. */
    @Test
    void cardsThatDifferInOneAttributeAreNotEqual() {
        Card red5 = Card.number(Color.RED, 5);

        assertNotEquals(red5, Card.number(Color.BLUE, 5));
        assertNotEquals(red5, Card.number(Color.RED, 6));
        assertNotEquals(Card.action(Color.RED, CardType.SKIP), Card.action(Color.RED, CardType.REVERSE));
        assertNotEquals(Card.wild(), Card.wildDrawFour());
        assertNotEquals(red5, null);
        assertNotEquals(red5, "RED 5");
    }

    /** One example of each kind of card, as shown in the terminal. */
    @Test
    void toStringIsReadable() {
        assertEquals("RED 7", Card.number(Color.RED, 7).toString());
        assertEquals("BLUE SKIP", Card.action(Color.BLUE, CardType.SKIP).toString());
        assertEquals("GREEN DRAW TWO", Card.action(Color.GREEN, CardType.DRAW_TWO).toString());
        assertEquals("WILD", Card.wild().toString());
        assertEquals("WILD DRAW FOUR", Card.wildDrawFour().toString());
    }
}
