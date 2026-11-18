package uno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Cards held by a player, in the order they were received. Positions are 0-based. */
public class Hand {

    private final List<Card> cards = new ArrayList<>();
    public void add(Card card) {
        cards.add(Objects.requireNonNull(card, "card"));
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

    /** @return a read-only view of the cards in the hand */
    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }

    /** @return true if at least one card can be played on {@code top} (O(n)) */
    public boolean hasPlayableCard(Card top, Color activeColor) {
        return cards.stream().anyMatch(card -> card.canBePlayedOn(top, activeColor));
    }

    /**
     * Used for the Wild Draw Four rule. Wild cards do not count as having a colour.
     *
     * @param color one of the four playable colours
     * @return true if the hand holds a card of that colour (O(n))
     * @throws IllegalArgumentException if {@code color} is null or WILD
     */
    public boolean hasCardOfColor(Color color) {
        if (color == null || !color.isPlayable()) {
            throw new IllegalArgumentException("Expected RED, YELLOW, GREEN or BLUE, got " + color);
        }
        return cards.stream().anyMatch(card -> card.getColor() == color);
    }
}
