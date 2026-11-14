package uno.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Draw pile. The card at index 0 is the top of the pile.
 *
 * <p>Removing from the front of an {@link ArrayList} is O(n), but n is at most 108 and keeping the
 * top at index 0 makes decks written in tests read in the order the cards will be drawn.
 */
public class Deck {

    private final List<Card> cards;
    /**
     * Creates a deck with the given cards; the first element is the top card. The list is copied, so
     * later changes to it do not affect the deck.
     */
    public Deck(List<Card> cards) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cards, "cards"));
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /** Removes and returns the top card. */
    public Card draw() {
        return cards.remove(0);
    }
}
