package uno.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Discard pile. The last element of the list is the top card, so place/top are O(1). */
public class DiscardPile {

    private final List<Card> cards = new ArrayList<>();

    public void place(Card card) {
        cards.add(Objects.requireNonNull(card, "card"));
    }

    /**
     * @return the card on top of the pile
     * @throws IllegalStateException if the pile is empty
     */
    public Card top() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("The discard pile is empty");
        }
        return cards.get(cards.size() - 1);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Removes and returns every card except the top one, which stays on the pile (official rule for
     * refilling an empty draw pile). Returns an empty list when there is at most one card.
     */
    public List<Card> takeAllButTop() {
        if (cards.size() <= 1) {
            return new ArrayList<>();
        }
        Card top = top();
        List<Card> rest = new ArrayList<>(cards.subList(0, cards.size() - 1));
        cards.clear();
        cards.add(top);
        return rest;
    }
}
