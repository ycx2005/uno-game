package uno.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
public class Game implements GameState {

    public static final int INITIAL_HAND_SIZE = 7;
    public static final int DRAW_TWO_PENALTY = 2;
    public static final int WILD_DRAW_FOUR_PENALTY = 4;
    /** A failed challenge costs the challenger the four cards plus two more. */
    public static final int FAILED_CHALLENGE_PENALTY = 6;
    public static final int UNO_PENALTY = 2;

    private final List<Player> players;
    private final Deck deck;
    private final DiscardPile discardPile = new DiscardPile();
    private final Shuffler shuffler;

    private GamePhase phase = GamePhase.NOT_STARTED;
    /** Index in {@link #players} of the player whose turn it is. */
    private int currentIndex;
    /** Colour that the next card must match; differs from the top card after a wild. */
    private Color activeColor;
    private Player winner;
    /** Player who reached one card without calling UNO and can still be caught, or null. */
    private Player unoOffender;
    /** Whether the last Wild Draw Four was legal; only used while a challenge is pending. */
    private boolean lastWildDrawFourLegal;
    /**
     * @param first    player who plays first
     * @param second   the other player
     * @param deck     draw pile (normally {@link Deck#standard()})
     * @param shuffler shuffling strategy (injected to make tests deterministic)
     * @throws IllegalArgumentException if both arguments are the same player
     */
    public Game(Player first, Player second, Deck deck, Shuffler shuffler) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        if (first == second) {
            throw new IllegalArgumentException("A game needs two different players");
        }
        this.players = List.of(first, second);
        this.deck = Objects.requireNonNull(deck, "deck");
        this.shuffler = Objects.requireNonNull(shuffler, "shuffler");
    }

    /**
     * Shuffles the deck, deals seven cards to each player (one at a time, alternating) and flips the
     * first card, applying the official rules for the first card.
     *
     * @throws IllegalStateException if the game has already started
     */
    public void start() {
        if (phase != GamePhase.NOT_STARTED) {
            throw new IllegalStateException("The game has already started");
        }
        deck.shuffle(shuffler);
        for (int round = 0; round < INITIAL_HAND_SIZE; round++) {
            for (Player player : players) {
                player.getHand().add(deck.draw());
            }
        }
        currentIndex = 0;
        Card starter = flipStarter();
        discardPile.place(starter);
        activeColor = starter.getColor();
        phase = GamePhase.PLAYING;
        applyStarterEffect(starter);
    }

    /**
     * Official rule: a Wild Draw Four cannot be the first card. It goes back into the deck, the deck is
     * reshuffled and another card is flipped.
     */
    private Card flipStarter() {
        Card starter = deck.draw();
        int attempts = 0;
        while (starter.getType() == CardType.WILD_DRAW_FOUR) {
            // Guard against an endless loop with a deck made only of Wild Draw Four cards.
            if (++attempts > deck.size()) {
                throw new IllegalStateException("The deck only contains Wild Draw Four cards");
            }
            deck.addToBottom(List.of(starter));
            deck.shuffle(shuffler);
            starter = deck.draw();
        }
        return starter;
    }

    /** Official first-card rules, adapted to two players. */
    private void applyStarterEffect(Card starter) {
        switch (starter.getType()) {
            case WILD -> phase = GamePhase.AWAITING_INITIAL_COLOR;
            case SKIP, REVERSE -> advanceTurn();
            case DRAW_TWO -> {
                drawCards(currentPlayer(), DRAW_TWO_PENALTY);
                advanceTurn();
            }
            default -> {
                // A number card has no effect.
            }
        }
    }

    /** When the first card is a Wild, the first player declares the colour before playing. */
    public void chooseInitialColor(Color color) {
        requirePhase(GamePhase.AWAITING_INITIAL_COLOR);
        requireDeclarableColour(color);
        activeColor = color;
        phase = GamePhase.PLAYING;
    }

    /**
     * The current player plays the card at {@code handIndex} (0-based). {@code chosenColor} is the colour
     * declared for a wild card and is ignored for coloured cards.
     *
     * @throws IllegalMoveException if the move breaks a rule; the game is not changed in that case
     */
    public void playCard(int handIndex, Color chosenColor) {
        requirePhase(GamePhase.PLAYING, GamePhase.AWAITING_DRAWN_CARD_DECISION);
        Player player = currentPlayer();
        Hand hand = player.getHand();
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalMoveException("There is no card at position " + (handIndex + 1));
        }
        if (phase == GamePhase.AWAITING_DRAWN_CARD_DECISION && handIndex != hand.size() - 1) {
            throw new IllegalMoveException("After drawing you can only play the card you drew");
        }
        Card card = hand.get(handIndex);
        if (!card.canBePlayedOn(getTopCard(), activeColor)) {
            throw new IllegalMoveException(card + " cannot be played on " + getTopCard()
                    + " (active colour " + activeColor + ")");
        }
        if (card.isWild()) {
            requireDeclarableColour(chosenColor);
        }
        // Official rule: Wild Draw Four is only legal without a card of the active colour. It must be
        // checked before the card leaves the hand. Illegal plays are allowed but can be challenged.
        boolean legalWildDrawFour = card.getType() != CardType.WILD_DRAW_FOUR || !hand.hasCardOfColor(activeColor);

        // All checks passed: from here on the state changes.
        closeUnoWindowIfOpponentActs(player);
        hand.removeAt(handIndex);
        discardPile.place(card);
        activeColor = card.isWild() ? chosenColor : card.getColor();
        phase = GamePhase.PLAYING;
        registerUnoState(player);

        if (hand.isEmpty()) {
            // The round ends immediately: the effect of the last card is not applied.
            winner = player;
            unoOffender = null;
            phase = GamePhase.FINISHED;
            return;
        }
        applyEffect(card, legalWildDrawFour);
    }

    private void applyEffect(Card card, boolean legalWildDrawFour) {
        switch (card.getType()) {
            // Two players: the opponent loses the turn, so the same player plays again.
            case SKIP, REVERSE -> { }
            case DRAW_TWO -> drawCards(opponent(), DRAW_TWO_PENALTY);
            case WILD_DRAW_FOUR -> {
                lastWildDrawFourLegal = legalWildDrawFour;
                advanceTurn();
                phase = GamePhase.AWAITING_CHALLENGE_DECISION;
            }
            default -> advanceTurn();
        }
    }

    /**
     * The current player draws one card. If it can be played the player decides whether to play it
     * ({@link #playCard}) or keep it ({@link #pass()}); otherwise the turn passes.
     * Official rule: drawing is allowed even when the player has a playable card.
     *
     * @return the drawn card, or empty if there are no cards left anywhere (the turn then passes)
     */
    public Optional<Card> drawCard() {
        requirePhase(GamePhase.PLAYING);
        Player player = currentPlayer();
        closeUnoWindowIfOpponentActs(player);
        List<Card> drawn = drawCards(player, 1);
        if (drawn.isEmpty()) {
            advanceTurn();
            return Optional.empty();
        }
        Card card = drawn.get(0);
        if (card.canBePlayedOn(getTopCard(), activeColor)) {
            phase = GamePhase.AWAITING_DRAWN_CARD_DECISION;
        } else {
            advanceTurn();
        }
        return Optional.of(card);
    }

    /** After drawing a playable card, the player keeps it and the turn passes. */
    public void pass() {
        requirePhase(GamePhase.AWAITING_DRAWN_CARD_DECISION);
        phase = GamePhase.PLAYING;
        advanceTurn();
    }

    /**
     * The player hit by a Wild Draw Four challenges it. If it was played illegally the offender draws
     * four cards and the challenger plays normally; otherwise the challenger draws six and loses the turn.
     *
     * @return true if the challenge succeeded
     */
    public boolean challengeWildDrawFour() {
        requirePhase(GamePhase.AWAITING_CHALLENGE_DECISION);
        Player challenger = currentPlayer();
        Player offender = opponent();
        closeUnoWindowIfOpponentActs(challenger);
        phase = GamePhase.PLAYING;
        if (!lastWildDrawFourLegal) {
            drawCards(offender, WILD_DRAW_FOUR_PENALTY);
            return true;
        }
        drawCards(challenger, FAILED_CHALLENGE_PENALTY);
        advanceTurn();
        return false;
    }

    /** The player hit by a Wild Draw Four accepts it: draws four cards and loses the turn. */
    public void acceptWildDrawFour() {
        requirePhase(GamePhase.AWAITING_CHALLENGE_DECISION);
        Player target = currentPlayer();
        closeUnoWindowIfOpponentActs(target);
        phase = GamePhase.PLAYING;
        drawCards(target, WILD_DRAW_FOUR_PENALTY);
        advanceTurn();
    }

    /**
     * The current player says UNO. Official rule: it must be said when playing the second-to-last card,
     * so it is only allowed with exactly two cards in hand.
     */
    public void callUno() {
        requirePhase(GamePhase.PLAYING, GamePhase.AWAITING_DRAWN_CARD_DECISION);
        Player player = currentPlayer();
        if (player.getHand().size() != 2) {
            throw new IllegalMoveException("You can only say UNO when you are about to play your second-to-last card");
        }
        player.setSaidUno(true);
    }

    /**
     * The opponent catches a player who reached one card without saying UNO: the offender draws two.
     *
     * @throws IllegalMoveException if nobody can be caught
     */
    public void catchUno() {
        if (!isUnoCatchable()) {
            throw new IllegalMoveException("Nobody can be caught: everyone said UNO in time");
        }
        Player offender = unoOffender;
        unoOffender = null;
        drawCards(offender, UNO_PENALTY);
    }

    /**
     * @return true while a player has one card, did not say UNO and their opponent has not started a
     *         turn since (official rule: they must be caught before the next player begins)
     */
    public boolean isUnoCatchable() {
        return unoOffender != null && unoOffender.getHand().size() == 1;
    }

    public Optional<Player> getUnoOffender() {
        return isUnoCatchable() ? Optional.of(unoOffender) : Optional.empty();
    }

    /** After a play: a player left with one card who did not say UNO can be caught. */
    private void registerUnoState(Player player) {
        if (player.getHand().size() == 1 && !player.hasSaidUno()) {
            unoOffender = player;
        }
        // A call to UNO only covers the play it was made for.
        player.setSaidUno(false);
    }

    /** As soon as the opponent of the offender acts, it is too late to catch them. */
    private void closeUnoWindowIfOpponentActs(Player actor) {
        if (unoOffender != null && unoOffender != actor) {
            unoOffender = null;
        }
    }

    /**
     * Draws up to {@code count} cards for {@code player}. When the draw pile runs out, the discard pile
     * except its top card is shuffled into a new draw pile (official rule). If every card is in a hand,
     * fewer cards are drawn.
     */
    private List<Card> drawCards(Player player, int count) {
        List<Card> drawn = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            if (deck.isEmpty()) {
                refillDrawPile();
            }
            if (deck.isEmpty()) {
                break;
            }
            Card card = deck.draw();
            player.getHand().add(card);
            drawn.add(card);
        }
        if (!drawn.isEmpty()) {
            // With more cards in hand a previous UNO call no longer applies.
            player.setSaidUno(false);
        }
        return drawn;
    }

    private void refillDrawPile() {
        List<Card> recycled = discardPile.takeAllButTop();
        if (!recycled.isEmpty()) {
            deck.addToBottom(recycled);
            deck.shuffle(shuffler);
        }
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

    public Optional<Player> getWinner() {
        return Optional.ofNullable(winner);
    }

    private Player currentPlayer() {
        return players.get(currentIndex);
    }

    private Player opponent() {
        return players.get(1 - currentIndex);
    }

    private void advanceTurn() {
        currentIndex = 1 - currentIndex;
    }

    private void requirePhase(GamePhase... allowed) {
        for (GamePhase candidate : allowed) {
            if (phase == candidate) {
                return;
            }
        }
        throw new IllegalMoveException("Not allowed now: " + phase.getDescription());
    }

    private static void requireDeclarableColour(Color color) {
        if (color == null || !color.isPlayable()) {
            throw new IllegalMoveException("Choose red, yellow, green or blue for the wild card");
        }
    }
}
