package uno.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Draw pile. The card at index 0 is the top of the pile.
 *
 * <p>Removing from the front of an {@link ArrayList} is O(n), but n is at most 108 and keeping the
 * top at index 0 makes decks written in tests read in the order the cards will be drawn.
 */
public class Deck {

    /** Number of cards in the official deck. */
    public static final int STANDARD_SIZE = 108;

    private final List<Card> cards;
    /**
     * Creates a deck with the given cards; the first element is the top card. The list is copied, so
     * later changes to it do not affect the deck.
     */
    public Deck(List<Card> cards) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cards, "cards"));
    }

    /**
     * Creates the official 108-card deck, unshuffled: for each colour one 0, two of each number 1-9
     * and two of each action card (25 cards x 4 colours), plus four Wild and four Wild Draw Four.
     */
    public static Deck standard() {
        List<Card> cards = new ArrayList<>(STANDARD_SIZE);
        for (Color color : Color.values()) {
            if (!color.isPlayable()) {
                continue;
            }
            cards.add(Card.number(color, 0));
            for (int copy = 0; copy < 2; copy++) {
                for (int number = 1; number <= Card.MAX_NUMBER; number++) {
                    cards.add(Card.number(color, number));
                }
                cards.add(Card.action(color, CardType.SKIP));
                cards.add(Card.action(color, CardType.REVERSE));
                cards.add(Card.action(color, CardType.DRAW_TWO));
            }
        }
        for (int i = 0; i < 4; i++) {
            cards.add(Card.wild());
            cards.add(Card.wildDrawFour());
        }
        return new Deck(cards);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Removes and returns the top card.
     *
     * @throws IllegalStateException if the deck is empty
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("The draw pile is empty");
        }
        return cards.remove(0);
    }

    /** Puts the given cards at the bottom of the deck, keeping their order. */
    public void addToBottom(Collection<Card> more) {
        cards.addAll(Objects.requireNonNull(more, "more"));
    }

    /** Reorders the deck with the given strategy (injected so that tests can control the order). */
    public void shuffle(Shuffler shuffler) {
        Objects.requireNonNull(shuffler, "shuffler").shuffle(cards);
    }

    /** @return a read-only view of the cards, top first */
    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }
}
