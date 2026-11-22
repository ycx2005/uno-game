package uno.model;

/**
 * Thrown when a player tries an action that the rules do not allow in the current state. The game is
 * left unchanged, so the controller can show the message and ask again.
 */
public class IllegalMoveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IllegalMoveException(String message) {
        super(message);
    }
}
