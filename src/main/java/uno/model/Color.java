package uno.model;

/**
 * Colours of UNO cards. {@link #WILD} is only the colour printed on wild cards; the active colour of a
 * game is always one of the four playable colours.
 */
public enum Color {
    RED, YELLOW, GREEN, BLUE, WILD;

    /**
     * @return true for the four colours that coloured cards have and that a player may declare after
     *         playing a wild card.
     */
    public boolean isPlayable() {
        return this != WILD;
    }
}
