package uno.model;

/**
 * A player: a name, a hand and whether they have called UNO for their next play.
 *
 * <p>Players are compared by identity: two players may have the same name.
 */
public class Player {

    public static final int MAX_NAME_LENGTH = 20;

    private final String name;
    private final Hand hand = new Hand();
    private boolean saidUno;

    /**
     * @param name 1 to {@value #MAX_NAME_LENGTH} characters after removing surrounding whitespace
     * @throws IllegalArgumentException if the name is null, blank or too long
     */
    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The player name cannot be empty");
        }
        String trimmed = name.strip();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("The player name can have at most " + MAX_NAME_LENGTH + " characters");
        }
        this.name = trimmed;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public boolean hasSaidUno() {
        return saidUno;
    }

    public void setSaidUno(boolean saidUno) {
        this.saidUno = saidUno;
    }

    @Override
    public String toString() {
        return name;
    }
}
