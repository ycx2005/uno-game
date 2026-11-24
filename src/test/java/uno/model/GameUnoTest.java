package uno.model;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;
import static uno.model.TestDecks.keepOnly;

/**
 * Tests for calling UNO. Official rule: a player must say UNO when playing their second-to-last card;
 * if caught before the opponent begins their turn they draw two cards.
 */
class GameUnoTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_3 = Card.number(Color.RED, 3);
    private static final Card RED_4 = Card.number(Color.RED, 4);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");

    @Test
    void callingUnoWithTwoCardsIsRecorded() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);

        game.callUno();

        assertTrue(alice.hasSaidUno());
    }

    @Test
    void playerWhoCalledUnoCannotBeCaught() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);
        game.callUno();

        game.playCard(0, null);

        assertEquals(1, alice.getHand().size());
        assertFalse(game.isUnoCatchable());
    }

    @Test
    void forgettingToCallUnoMakesThePlayerCatchable() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);

        game.playCard(0, null);

        assertTrue(game.isUnoCatchable());
        assertEquals(Optional.of(alice), game.getUnoOffender());
    }

    @Test
    void catchingAForgottenUnoCostsTwoCards() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);
        game.playCard(0, null);

        game.catchUno();

        assertEquals(3, alice.getHand().size());
        assertFalse(game.isUnoCatchable());
    }

    /** Arrange: deal Alice the given cards first, then reduce her hand to {@code size} cards. */
    private Game startWithAliceHolding(int size, Card... cards) {
        List<Card> aliceHand = hand(cards);
        Game game = new Game(alice, bob, dealing(aliceHand, hand(), RED_5, filler(20)), deck -> { });
        game.start();
        keepOnly(alice, size);
        return game;
    }

    // ----- When UNO can be called and caught ------------------------------------------------------

    /** Boundary values: UNO can only be called with exactly two cards; 1 and 3 are rejected. */
    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void callingUnoWithAnotherNumberOfCardsIsRejected(int size) {
        Game game = startWithAliceHolding(size, RED_3, RED_4, RED_4);

        assertThrows(IllegalMoveException.class, game::callUno);
        assertFalse(alice.hasSaidUno());
    }

    @Test
    void catchingWhenNobodyForgotIsRejected() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);

        assertThrows(IllegalMoveException.class, game::catchUno);
    }

    /** Official rule: once the opponent begins their turn it is too late to catch the offender. */
    @Test
    void catchWindowClosesWhenTheOpponentActs() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);
        game.playCard(0, null);

        game.drawCard();                        // Bob begins his turn

        assertFalse(game.isUnoCatchable());
        assertEquals(Optional.empty(), game.getUnoOffender());
        assertThrows(IllegalMoveException.class, game::catchUno);
    }

    /** After a Skip the offender plays again: the opponent has not begun a turn, so it stays open. */
    @Test
    void catchWindowStaysOpenWhileTheOffenderKeepsTheTurn() {
        Game game = startWithAliceHolding(2, Card.action(Color.RED, CardType.SKIP), RED_4);

        game.playCard(0, null);

        assertTrue(game.isUnoCatchable());
    }

    /** With more cards in hand an earlier UNO call no longer applies. */
    @Test
    void drawingCancelsAnEarlierUnoCall() {
        Game game = startWithAliceHolding(2, RED_3, RED_4);
        game.callUno();

        game.drawCard();

        assertFalse(alice.hasSaidUno());
    }

    @Test
    void unoCannotBeCalledWhileAChallengeIsPending() {
        Game game = startWithAliceHolding(3, Card.wildDrawFour(), Card.number(Color.BLUE, 1), Card.number(Color.BLUE, 2));
        game.playCard(0, Color.BLUE);

        assertThrows(IllegalMoveException.class, game::callUno);
    }
}
