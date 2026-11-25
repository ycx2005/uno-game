package uno.model;

import java.util.List;
import java.util.Optional;

/** Read-only view of a {@link Game}, given to the view so that it cannot change the game. */
public interface GameState {

    GamePhase getPhase();

    List<Player> getPlayers();

    Player getCurrentPlayer();

    Player getOpponent();

    Card getTopCard();

    Color getActiveColor();

    int getDrawPileSize();

    Optional<Player> getWinner();

    boolean isUnoCatchable();

    Optional<Player> getUnoOffender();
}
