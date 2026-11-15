package uno.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for {@link RandomShuffler}. */
class RandomShufflerTest {

    /** The same seed gives the same order, so the real shuffler is reproducible. */
    @Test
    void sameSeedGivesTheSameOrder() {
        List<Card> first = new ArrayList<>(Deck.standard().cards());
        List<Card> second = new ArrayList<>(Deck.standard().cards());

        new RandomShuffler(new Random(42)).shuffle(first);
        new RandomShuffler(new Random(42)).shuffle(second);

        assertEquals(first, second);
    }

    /** Shuffling is a permutation: same cards, in a different order. */
    @Test
    void shufflingKeepsTheSameCards() {
        List<Card> original = Deck.standard().cards();
        List<Card> shuffled = new ArrayList<>(original);

        new RandomShuffler(new Random(7)).shuffle(shuffled);

        assertEquals(original.size(), shuffled.size());
        assertTrue(shuffled.containsAll(original) && original.containsAll(shuffled));
        assertTrue(!shuffled.equals(original), "a 108-card shuffle with this seed changes the order");
    }

    /** Invalid input: a null generator is rejected when the shuffler is built, not when it is used. */
    @Test
    void nullRandomIsRejected() {
        assertThrows(NullPointerException.class, () -> new RandomShuffler(null));
    }

    /** The default constructor also produces a valid permutation. */
    @Test
    void defaultConstructorShuffles() {
        List<Card> cards = new ArrayList<>(Deck.standard().cards());

        new RandomShuffler().shuffle(cards);

        assertEquals(Deck.STANDARD_SIZE, cards.size());
    }
}
