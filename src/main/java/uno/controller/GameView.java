package uno.controller;

import uno.model.Color;
import uno.model.GameState;
import uno.model.Player;

/**
 * What the controller needs from the user interface (the View of MVC). The controller only depends
 * on this interface, so it can be tested with a Mockito mock and no terminal.
 */
public interface GameView {

    /** Shows the table to the current player (their hand, the top card, the opponent's card count). */
    void showState(GameState game);

    /** Reads the next command typed by {@code player}. */
    String readCommand(Player player);

    /** Asks {@code player} which colour they declare for a wild card. */
    Color askColor(Player player);

    /** Asks {@code player} a yes/no question. */
    boolean askYesNo(Player player, String question);

    void showMessage(String message);

    void showError(String message);

    void showWinner(Player winner);
}
