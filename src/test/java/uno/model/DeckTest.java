package uno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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

    /** Boundary: drawing from an empty deck is an error (it never returns null). */
    @Test
    void drawingFromAnEmptyDeckThrows() {
        Deck deck = new Deck(List.of());

        assertThrows(IllegalStateException.class, deck::draw);
    }

    /** Boundary: drawing the last card leaves the deck empty. */
    @Test
    void drawingTheLastCardEmptiesTheDeck() {
        Deck deck = new Deck(List.of(RED_1));

        deck.draw();

        assertTrue(deck.isEmpty());
    }

    @Test
    void addToBottomPutsCardsUnderTheExistingOnes() {
        Deck deck = new Deck(List.of(RED_1));

        deck.addToBottom(List.of(BLUE_2, GREEN_3));

        assertEquals(RED_1, deck.draw());
        assertEquals(BLUE_2, deck.draw());
        assertEquals(GREEN_3, deck.draw());
    }

    /** Mock object: shuffling is delegated to the injected Shuffler. */
    @Test
    void shuffleDelegatesToTheShuffler() {
        Shuffler shuffler = mock(Shuffler.class);
        Deck deck = new Deck(List.of(RED_1, BLUE_2));

        deck.shuffle(shuffler);

        verify(shuffler).shuffle(anyList());
    }

    /** Fake object (lambda): the deck keeps whatever order the shuffler produces. */
    @Test
    void shuffleUsesTheOrderProducedByTheShuffler() {
        Deck deck = new Deck(List.of(RED_1, BLUE_2, GREEN_3));

        deck.shuffle(Collections::reverse);

        assertEquals(GREEN_3, deck.draw());
    }

    // ----- Standard deck --------------------------------------------------------------------------

    @Test
    void standardDeckHas108Cards() {
        assertEquals(108, Deck.standard().size());
    }

    /** For each colour (equivalence class): one 0 and two of each number from 1 to 9. */
    @ParameterizedTest
    @EnumSource(value = Color.class, names = {"WILD"}, mode = EnumSource.Mode.EXCLUDE)
    void standardDeckHasOneZeroAndTwoOfEachOtherNumberPerColour(Color color) {
        Deck deck = Deck.standard();

        assertEquals(1, count(deck, Card.number(color, 0)));
        for (int number = 1; number <= 9; number++) {
            assertEquals(2, count(deck, Card.number(color, number)), color + " " + number);
        }
    }

    /** For each colour: two Skip, two Reverse and two Draw Two. */
    @ParameterizedTest
    @EnumSource(value = Color.class, names = {"WILD"}, mode = EnumSource.Mode.EXCLUDE)
    void standardDeckHasTwoOfEachActionPerColour(Color color) {
        Deck deck = Deck.standard();

        assertEquals(2, count(deck, Card.action(color, CardType.SKIP)));
        assertEquals(2, count(deck, Card.action(color, CardType.REVERSE)));
        assertEquals(2, count(deck, Card.action(color, CardType.DRAW_TWO)));
    }

    @Test
    void standardDeckHasFourOfEachWild() {
        Deck deck = Deck.standard();

        assertEquals(4, count(deck, Card.wild()));
        assertEquals(4, count(deck, Card.wildDrawFour()));
    }

    /** The view returned by cards() cannot be used to modify the deck. */
    @Test
    void cardsViewIsReadOnly() {
        Deck deck = new Deck(List.of(RED_1));

        assertThrows(UnsupportedOperationException.class, () -> deck.cards().clear());
    }

    private static int count(Deck deck, Card card) {
        return (int) deck.cards().stream().filter(card::equals).count();
    }
}
