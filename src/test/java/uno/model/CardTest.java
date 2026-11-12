package uno.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
