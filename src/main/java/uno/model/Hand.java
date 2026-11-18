package uno.model;

import java.util.ArrayList;
import java.util.List;

/** Cards held by a player, in the order they were received. Positions are 0-based. */
public class Hand {

    private final List<Card> cards = new ArrayList<>();
    public void add(Card card) {
        cards.add(card);
    }

    /** @throws IndexOutOfBoundsException if there is no card at {@code index} */
    public Card get(int index) {
        return cards.get(index);
    }

    /** Removes and returns the card at {@code index}. */
    public Card removeAt(int index) {
        return cards.remove(index);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public List<Card> cards() {
        return cards;
    }
}
