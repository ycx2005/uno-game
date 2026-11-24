package uno.model;

/** States of a {@link Game}. Each public action of the game is only allowed in some phases. */
public enum GamePhase {
    NOT_STARTED("the game has not started yet"),
    AWAITING_INITIAL_COLOR("the first player must choose the colour of the starting Wild"),
    PLAYING("the current player must play or draw a card"),
    AWAITING_DRAWN_CARD_DECISION("the current player must play the card they drew or pass"),
    AWAITING_CHALLENGE_DECISION("the current player must challenge or accept the Wild Draw Four"),
    FINISHED("the game is over");

    private final String description;

    GamePhase(String description) {
        this.description = description;
    }

    /** @return a sentence describing what is expected in this phase, for error messages */
    public String getDescription() {
        return description;
    }
}
