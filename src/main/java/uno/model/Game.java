package uno.model;

import java.util.List;
import java.util.Objects;

/**
 * A two-player UNO round with the official rules.
 *
 * <p>With two players Reverse behaves like Skip, so Skip, Reverse and Draw Two give the player who
 * played them another turn.
 *
 * <p>The class is a state machine driven by {@link GamePhase}. Every action first checks that it is
 * allowed and throws {@link IllegalMoveException} otherwise; all checks happen before any change, so
 * a rejected action never leaves the game half-updated.
 */
public class Game {

    public static final int INITIAL_HAND_SIZE = 7;

    private final List<Player> players;
    private final Deck deck;
    private final DiscardPile discardPile = new DiscardPile();
    private final Shuffler shuffler;

    private GamePhase phase = GamePhase.NOT_STARTED;
    /** Index in {@link #players} of the player whose turn it is. */
    private int currentIndex;
    /** Colour that the next card must match; differs from the top card after a wild. */
    private Color activeColor;
    /**
     * @param first    player who plays first
     * @param second   the other player
     * @param deck     draw pile (normally {@link Deck#standard()})
     * @param shuffler shuffling strategy (injected to make tests deterministic)
     */
    public Game(Player first, Player second, Deck deck, Shuffler shuffler) {
        this.players = List.of(Objects.requireNonNull(first, "first"), Objects.requireNonNull(second, "second"));
        this.deck = Objects.requireNonNull(deck, "deck");
        this.shuffler = Objects.requireNonNull(shuffler, "shuffler");
    }

    /** Shuffles the deck, deals seven cards to each player and flips the first card. */
    public void start() {
        deck.shuffle(shuffler);
        for (int round = 0; round < INITIAL_HAND_SIZE; round++) {
            for (Player player : players) {
                player.getHand().add(deck.draw());
            }
        }
        currentIndex = 0;
        Card starter = deck.draw();
        discardPile.place(starter);
        activeColor = starter.getColor();
        phase = GamePhase.PLAYING;
    }

    public GamePhase getPhase() {
        return phase;
    }

    /** @return both players, in turn order */
    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return currentPlayer();
    }

    public Player getOpponent() {
        return opponent();
    }

    public Card getTopCard() {
        return discardPile.top();
    }

    public Color getActiveColor() {
        return activeColor;
    }

    public int getDrawPileSize() {
        return deck.size();
    }

    private Player currentPlayer() {
        return players.get(currentIndex);
    }

    private Player opponent() {
        return players.get(1 - currentIndex);
    }
}
