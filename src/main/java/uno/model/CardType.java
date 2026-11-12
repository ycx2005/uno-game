package uno.model;

/** Kinds of cards in the official 108-card UNO deck. */
public enum CardType {
    NUMBER, SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR;

    /** @return true for the two black cards (Wild and Wild Draw Four). */
    public boolean isWild() {
        return this == WILD || this == WILD_DRAW_FOUR;
    }

    /** @return true for the coloured action cards (Skip, Reverse and Draw Two). */
    public boolean isColoredAction() {
        return this == SKIP || this == REVERSE || this == DRAW_TWO;
    }
}
