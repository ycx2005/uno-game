package uno.controller;

/** Thrown when the text typed by a player is not a valid command. */
public class InvalidCommandException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidCommandException(String message) {
        super(message);
    }
}
