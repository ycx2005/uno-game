package uno.model;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
