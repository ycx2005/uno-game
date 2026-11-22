package uno.model;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uno.model.TestDecks.FILLER;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;

/** Tests for {@link Game#playCard(int, Color)}. The top card is always RED 5. */
class GamePlayCardTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_3 = Card.number(Color.RED, 3);
    private static final Card BLUE_5 = Card.number(Color.BLUE, 5);
    private static final Card BLUE_7 = Card.number(Color.BLUE, 7);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");

    @Test
    void matchingCardGoesFromTheHandToTheDiscardPile() {
        Game game = startWith(hand(RED_3, BLUE_7));

        game.playCard(0, null);

        assertEquals(RED_3, game.getTopCard());
        assertEquals(6, alice.getHand().size());
        assertEquals(BLUE_7, alice.getHand().get(0));
    }

    @Test
    void playingANumberCardPassesTheTurn() {
        Game game = startWith(hand(RED_3));

        game.playCard(0, null);

        assertSame(bob, game.getCurrentPlayer());
    }

    /** A card matched by number changes the active colour to its own colour. */
    @Test
    void playedCardSetsTheActiveColour() {
        Game game = startWith(hand(BLUE_5));

        game.playCard(0, null);

        assertEquals(Color.BLUE, game.getActiveColor());
    }

    /** Invalid move: nothing changes when a move is rejected. */
    @Test
    void cardThatDoesNotMatchIsRejectedAndNothingChanges() {
        Game game = startWith(hand(RED_3, BLUE_7));

        assertThrows(IllegalMoveException.class, () -> game.playCard(1, null));

        assertEquals(7, alice.getHand().size());
        assertEquals(RED_5, game.getTopCard());
        assertSame(alice, game.getCurrentPlayer());
    }

    /** Boundary values of the position: -1 and 7 (the hand size) are outside the hand. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 7})
    void positionsOutsideTheHandAreRejected(int position) {
        Game game = startWith(hand(RED_3));

        assertThrows(IllegalMoveException.class, () -> game.playCard(position, null));
    }

    /** Boundary value: 6 (hand size - 1) is the last valid position. */
    @Test
    void lastPositionCanBePlayed() {
        Card red4 = Card.number(Color.RED, 4);
        Game game = startWith(hand(FILLER, FILLER, FILLER, FILLER, FILLER, FILLER, red4));

        game.playCard(6, null);

        assertEquals(red4, game.getTopCard());
    }

    private Game startWith(List<Card> aliceHand) {
        Game game = new Game(alice, bob, dealing(aliceHand, hand(), RED_5, filler(10)), cards -> { });
        game.start();
        return game;
    }

    // ----- Card effects ---------------------------------------------------------------------------

    /** With two players Skip and Reverse both give the same player another turn. */
    @ParameterizedTest
    @EnumSource(value = CardType.class, names = {"SKIP", "REVERSE"})
    void skipAndReverseGiveTheSamePlayerAnotherTurn(CardType type) {
        Game game = startWith(hand(Card.action(Color.RED, type)));

        game.playCard(0, null);

        assertSame(alice, game.getCurrentPlayer());
        assertEquals(7, bob.getHand().size());
    }

    @Test
    void drawTwoMakesTheOpponentDrawTwoAndLoseTheTurn() {
        Game game = startWith(hand(Card.action(Color.RED, CardType.DRAW_TWO)));

        game.playCard(0, null);

        assertEquals(9, bob.getHand().size());
        assertSame(alice, game.getCurrentPlayer());
    }

    @Test
    void wildSetsTheDeclaredColourAndPassesTheTurn() {
        Game game = startWith(hand(Card.wild()));

        game.playCard(0, Color.GREEN);

        assertEquals(Card.wild(), game.getTopCard());
        assertEquals(Color.GREEN, game.getActiveColor());
        assertSame(bob, game.getCurrentPlayer());
    }

    /** Invalid partition of the declared colour: null and WILD. */
    @Test
    void wildWithoutAValidColourIsRejected() {
        Game game = startWith(hand(Card.wild()));

        assertThrows(IllegalMoveException.class, () -> game.playCard(0, null));
        assertThrows(IllegalMoveException.class, () -> game.playCard(0, Color.WILD));

        assertEquals(7, alice.getHand().size());
        assertEquals(Color.RED, game.getActiveColor());
    }

    /** For coloured cards the declared colour is ignored. */
    @Test
    void declaredColourIsIgnoredForColouredCards() {
        Game game = startWith(hand(RED_3));

        game.playCard(0, Color.BLUE);

        assertEquals(Color.RED, game.getActiveColor());
    }
}
