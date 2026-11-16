package uno.model;

import java.util.ArrayList;
import java.util.List;

/** Discard pile. The last element of the list is the top card. */
public class DiscardPile {

    private final List<Card> cards = new ArrayList<>();

    public void place(Card card) {
        cards.add(card);
    }

    public Card top() {
        return cards.get(cards.size() - 1);
    }

    public int size() {
        return cards.size();
    }

    /** Removes and returns every card except the top one, to refill the draw pile. */
    public List<Card> takeAllButTop() {
        List<Card> rest = new ArrayList<>(cards.subList(0, cards.size() - 1));
        cards.clear();
        return rest;
    }
}
