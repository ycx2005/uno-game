package uno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Test helper that builds decks in a known order, so that game tests are deterministic when the
 * shuffler does nothing (a Mockito mock or a no-op lambda).
 */
public final class TestDecks {

    /**
     * Card used to fill hands and draw piles. Tests never use YELLOW or 9 for the top card, so it
     * never matches by accident.
     */
    public static final Card FILLER = Card.number(Color.YELLOW, 9);

    private TestDecks() {
    }

    /** A seven-card starting hand: the given cards first (positions 0, 1, ...), then {@link #FILLER}. */
    public static List<Card> hand(Card... cards) {
        if (cards.length > Game.INITIAL_HAND_SIZE) {
            throw new IllegalArgumentException("A starting hand has seven cards");
        }
        List<Card> hand = new ArrayList<>(List.of(cards));
        while (hand.size() < Game.INITIAL_HAND_SIZE) {
            hand.add(FILLER);
        }
        return hand;
    }

    /** {@code count} filler cards, for draw piles whose content does not matter. */
    public static List<Card> filler(int count) {
        return new ArrayList<>(Collections.nCopies(count, FILLER));
    }

    /**
     * A deck that deals {@code first} to the first player and {@code second} to the second one (one
     * card each in turn, as in a real deal), flips {@code starter} and leaves {@code drawPile} (top
     * first) as the draw pile.
     */
    public static Deck dealing(List<Card> first, List<Card> second, Card starter, List<Card> drawPile) {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < Game.INITIAL_HAND_SIZE; i++) {
            cards.add(first.get(i));
            cards.add(second.get(i));
        }
        cards.add(starter);
        cards.addAll(drawPile);
        return new Deck(cards);
    }

    /** Arrange step: removes cards from the end of the hand until {@code size} cards remain. */
    public static void keepOnly(Player player, int size) {
        Hand hand = player.getHand();
        while (hand.size() > size) {
            hand.removeAt(hand.size() - 1);
        }
    }
}
