package uno.model;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;

/** Tests for {@link Game#start()}: dealing and the first card. The Shuffler is a Mockito mock. */
class GameStartTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");
    private final Shuffler shuffler = mock(Shuffler.class);

    @Test
    void sevenCardsAreDealtToEachPlayerFromTheStandardDeck() {
        Game game = new Game(alice, bob, Deck.standard(), shuffler);

        game.start();

        assertEquals(7, alice.getHand().size());
        assertEquals(7, bob.getHand().size());
        assertEquals(108 - 2 * 7 - 1, game.getDrawPileSize(), "dealt cards and the first card leave the pile");
    }

    /** Cards are dealt one at a time, alternating between the players. */
    @Test
    void cardsAreDealtAlternately() {
        List<Card> first = List.of(red(0), red(1), red(2), red(3), red(4), red(5), red(6));
        List<Card> second = List.of(blue(0), blue(1), blue(2), blue(3), blue(4), blue(5), blue(6));
        Game game = new Game(alice, bob, dealing(first, second, RED_5, filler(5)), shuffler);

        game.start();

        assertEquals(first, alice.getHand().cards());
        assertEquals(second, bob.getHand().cards());
    }

    @Test
    void firstCardIsFlippedAndSetsTheActiveColour() {
        Game game = startedWith(RED_5);

        assertEquals(RED_5, game.getTopCard());
        assertEquals(Color.RED, game.getActiveColor());
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());
        assertSame(bob, game.getOpponent());
        assertEquals(List.of(alice, bob), game.getPlayers());
    }

    /** Mock verification: the deck is shuffled exactly once before dealing. */
    @Test
    void deckIsShuffledOnceBeforeDealing() {
        startedWith(RED_5);

        verify(shuffler, times(1)).shuffle(anyList());
    }

    private Game startedWith(Card starter) {
        Game game = new Game(alice, bob, dealing(hand(), hand(), starter, filler(10)), shuffler);
        game.start();
        return game;
    }

    private static Card red(int number) {
        return Card.number(Color.RED, number);
    }

    private static Card blue(int number) {
        return Card.number(Color.BLUE, number);
    }

    // ----- Validation -----------------------------------------------------------------------------

    /** Invalid partition: the same player twice, or missing arguments. */
    @Test
    void gameNeedsTwoDifferentPlayers() {
        Deck deck = Deck.standard();

        assertThrows(IllegalArgumentException.class, () -> new Game(alice, alice, deck, shuffler));
        assertThrows(NullPointerException.class, () -> new Game(null, bob, deck, shuffler));
        assertThrows(NullPointerException.class, () -> new Game(alice, bob, null, shuffler));
        assertThrows(NullPointerException.class, () -> new Game(alice, bob, deck, null));
    }

    @Test
    void gameCannotBeStartedTwice() {
        Game game = startedWith(RED_5);

        assertThrows(IllegalStateException.class, game::start);
    }

    // ----- Official rules for the first card --------------------------------------------------------

    /** Skip, and Reverse (which acts as Skip with two players): the first player loses the turn. */
    @ParameterizedTest
    @EnumSource(value = CardType.class, names = {"SKIP", "REVERSE"})
    void skipOrReverseAsFirstCardSkipsTheFirstPlayer(CardType type) {
        Game game = startedWith(Card.action(Color.RED, type));

        assertSame(bob, game.getCurrentPlayer());
        assertEquals(7, alice.getHand().size());
    }

    @Test
    void drawTwoAsFirstCardMakesTheFirstPlayerDrawTwoAndLoseTheTurn() {
        Game game = startedWith(Card.action(Color.RED, CardType.DRAW_TWO));

        assertEquals(9, alice.getHand().size());
        assertSame(bob, game.getCurrentPlayer());
    }

    @Test
    void wildAsFirstCardLetsTheFirstPlayerChooseTheColour() {
        Game game = startedWith(Card.wild());
        assertEquals(GamePhase.AWAITING_INITIAL_COLOR, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());

        game.chooseInitialColor(Color.BLUE);

        assertEquals(Color.BLUE, game.getActiveColor());
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());
    }

    /** Invalid partition: WILD and null cannot be declared. */
    @Test
    void declaredColourMustBeAPlayableColour() {
        Game game = startedWith(Card.wild());

        assertThrows(IllegalMoveException.class, () -> game.chooseInitialColor(Color.WILD));
        assertThrows(IllegalMoveException.class, () -> game.chooseInitialColor(null));
        assertEquals(GamePhase.AWAITING_INITIAL_COLOR, game.getPhase());
    }

    @Test
    void colourCanOnlyBeChosenWhenTheFirstCardIsAWild() {
        Game game = startedWith(RED_5);

        assertThrows(IllegalMoveException.class, () -> game.chooseInitialColor(Color.BLUE));
    }

    /** A Wild Draw Four cannot start the game: it goes back into the deck and another card is flipped. */
    @Test
    void wildDrawFourAsFirstCardIsReturnedToTheDeck() {
        Game game = new Game(alice, bob, dealing(hand(), hand(), Card.wildDrawFour(), List.of(RED_5)), shuffler);

        game.start();

        assertEquals(RED_5, game.getTopCard());
        assertEquals(1, game.getDrawPileSize(), "the Wild Draw Four is back in the draw pile");
        verify(shuffler, times(2)).shuffle(anyList());
    }

    /** Boundary: several Wild Draw Four cards in a row are all returned. */
    @Test
    void consecutiveWildDrawFourCardsAreAllReturned() {
        Card green2 = Card.number(Color.GREEN, 2);
        Game game = new Game(alice, bob,
                dealing(hand(), hand(), Card.wildDrawFour(), List.of(Card.wildDrawFour(), green2)), shuffler);

        game.start();

        assertEquals(green2, game.getTopCard());
        assertEquals(2, game.getDrawPileSize());
        verify(shuffler, times(3)).shuffle(anyList());
    }

    /** Degenerate case (white box, loop guard): a deck with only Wild Draw Four cards left cannot start. */
    @Test
    void deckWithOnlyWildDrawFourCardsLeftCannotStart() {
        Game game = new Game(alice, bob,
                dealing(hand(), hand(), Card.wildDrawFour(), List.of(Card.wildDrawFour())), shuffler);

        assertThrows(IllegalStateException.class, game::start);
    }
}
