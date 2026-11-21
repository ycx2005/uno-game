package uno.model;

/** States of a {@link Game}. Each public action of the game is only allowed in some phases. */
public enum GamePhase {
    NOT_STARTED("the game has not started yet"),
    PLAYING("the current player must play or draw a card");

    private final String description;

    GamePhase(String description) {
        this.description = description;
    }

    /** @return a sentence describing what is expected in this phase, for error messages */
    public String getDescription() {
        return description;
    }
}
