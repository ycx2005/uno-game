package uno.model;

import java.util.Objects;

/**
 * Immutable UNO card. Instances are created through the static factories, which enforce the
 * invariants of the official deck: numbers go from 0 to 9, coloured cards are never WILD and wild
 * cards are always WILD.
 */
public final class Card {

    /** Value returned by {@link #getNumber()} for cards that do not carry a number. */
    public static final int NO_NUMBER = -1;
    public static final int MIN_NUMBER = 0;
    public static final int MAX_NUMBER = 9;

    private final Color color;
    private final CardType type;
    private final int number;

    private Card(Color color, CardType type, int number) {
        this.color = color;
        this.type = type;
        this.number = number;
    }
    /**
     * Creates a number card.
     *
     * @throws IllegalArgumentException if the colour is null or WILD, or the number is not in 0..9
     */
    public static Card number(Color color, int number) {
        requireColoured(color);
        if (number < MIN_NUMBER || number > MAX_NUMBER) {
            throw new IllegalArgumentException("Card numbers go from 0 to 9, got " + number);
        }
        return new Card(color, CardType.NUMBER, number);
    }

    /**
     * Creates a coloured action card (Skip, Reverse or Draw Two).
     *
     * @throws IllegalArgumentException if the colour is null or WILD, or the type is not a coloured action
     */
    public static Card action(Color color, CardType type) {
        requireColoured(color);
        if (type == null || !type.isColoredAction()) {
            throw new IllegalArgumentException("Not a coloured action type: " + type);
        }
        return new Card(color, type, NO_NUMBER);
    }

    /** Creates a Wild card. */
    public static Card wild() {
        return new Card(Color.WILD, CardType.WILD, NO_NUMBER);
    }

    /** Creates a Wild Draw Four card. */
    public static Card wildDrawFour() {
        return new Card(Color.WILD, CardType.WILD_DRAW_FOUR, NO_NUMBER);
    }

    private static void requireColoured(Color color) {
        if (color == null || !color.isPlayable()) {
            throw new IllegalArgumentException("A coloured card must be RED, YELLOW, GREEN or BLUE, got " + color);
        }
    }

    public Color getColor() {
        return color;
    }

    public CardType getType() {
        return type;
    }

    /** @return the number of a number card, or {@link #NO_NUMBER} for any other card */
    public int getNumber() {
        return number;
    }

    public boolean isWild() {
        return type.isWild();
    }

    /**
     * Official matching rule: a card can be played if it is wild, if it has the active colour, or if it
     * has the same number (number cards) or the same symbol (action cards) as the top card.
     *
     * <p>The active colour is a separate argument because after a wild card it is the colour the player
     * declared, not the colour of the top card.
     */
    public boolean canBePlayedOn(Card top, Color activeColor) {
        Objects.requireNonNull(top, "top");
        if (isWild() || color == activeColor) {
            return true;
        }
        if (type == CardType.NUMBER) {
            // NO_NUMBER must never match: only compare numbers when both cards are number cards.
            return top.type == CardType.NUMBER && number == top.number;
        }
        return type == top.type;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Card)) {
            return false;
        }
        Card card = (Card) other;
        return number == card.number && color == card.color && type == card.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, type, number);
    }

    /** @return a readable name such as "RED 7", "BLUE DRAW TWO" or "WILD DRAW FOUR" */
    @Override
    public String toString() {
        String symbol = type.name().replace('_', ' ');
        if (type == CardType.NUMBER) {
            return color + " " + number;
        }
        return isWild() ? symbol : color + " " + symbol;
    }
}
