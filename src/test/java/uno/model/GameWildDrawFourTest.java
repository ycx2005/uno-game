package uno.model;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;

/**
 * Tests for the Wild Draw Four card and its challenge. Alice plays it on RED 5. Official rule: it is
 * only legal if Alice has no card of the active colour (RED); Bob may challenge it.
 */
class GameWildDrawFourTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_3 = Card.number(Color.RED, 3);
    private static final Card BLUE_1 = Card.number(Color.BLUE, 1);
    private static final Card WILD_DRAW_FOUR = Card.wildDrawFour();

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");

    @Test
    void wildDrawFourAsksTheOpponentToChallengeOrAccept() {
        Game game = startWith(hand(WILD_DRAW_FOUR, BLUE_1));

        game.playCard(0, Color.GREEN);

        assertEquals(GamePhase.AWAITING_CHALLENGE_DECISION, game.getPhase());
        assertSame(bob, game.getCurrentPlayer());
        assertEquals(Color.GREEN, game.getActiveColor());
        assertEquals(7, bob.getHand().size(), "nothing is drawn until Bob decides");
    }

    @Test
    void acceptingMakesTheOpponentDrawFourAndLoseTheTurn() {
        Game game = startWith(hand(WILD_DRAW_FOUR, BLUE_1));
        game.playCard(0, Color.GREEN);

        game.acceptWildDrawFour();

        assertEquals(11, bob.getHand().size());
        assertSame(alice, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    /** Legal play (Alice had no RED card): the challenger draws six and loses the turn. */
    @Test
    void failedChallengeMakesTheChallengerDrawSix() {
        Game game = startWith(hand(WILD_DRAW_FOUR, BLUE_1));
        game.playCard(0, Color.GREEN);

        assertFalse(game.challengeWildDrawFour());

        assertEquals(13, bob.getHand().size());
        assertSame(alice, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    /** Illegal play (Alice had RED 3): Alice draws four and Bob plays normally. */
    @Test
    void successfulChallengeMakesTheOffenderDrawFour() {
        Game game = startWith(hand(WILD_DRAW_FOUR, RED_3));
        game.playCard(0, Color.GREEN);

        assertTrue(game.challengeWildDrawFour());

        assertEquals(6 + 4, alice.getHand().size());
        assertEquals(7, bob.getHand().size());
        assertSame(bob, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    private Game startWith(List<Card> aliceHand) {
        Game game = new Game(alice, bob, dealing(aliceHand, hand(), RED_5, filler(20)), cards -> { });
        game.start();
        return game;
    }

    // ----- Phase restrictions ------------------------------------------------------------------

    @Test
    void whileTheDecisionIsPendingOnlyChallengeOrAcceptAreAllowed() {
        Game game = startWith(hand(WILD_DRAW_FOUR, BLUE_1));
        game.playCard(0, Color.GREEN);

        assertThrows(IllegalMoveException.class, () -> game.playCard(0, null));
        assertThrows(IllegalMoveException.class, game::drawCard);
        assertThrows(IllegalMoveException.class, game::pass);
    }

    @Test
    void challengeAndAcceptAreOnlyAllowedAfterAWildDrawFour() {
        Game game = startWith(hand(WILD_DRAW_FOUR, BLUE_1));

        assertThrows(IllegalMoveException.class, game::challengeWildDrawFour);
        assertThrows(IllegalMoveException.class, game::acceptWildDrawFour);
    }

    // ----- Legality: only the active colour counts ------------------------------------------------

    /** Partition: a card with the same number but another colour does not make it illegal. */
    @Test
    void holdingACardWithTheSameNumberKeepsItLegal() {
        Game game = startWith(hand(WILD_DRAW_FOUR, Card.number(Color.BLUE, 5)));
        game.playCard(0, Color.GREEN);

        assertFalse(game.challengeWildDrawFour());
        assertEquals(13, bob.getHand().size());
    }

    /** Partition: holding another wild card does not make it illegal. */
    @Test
    void holdingAnotherWildKeepsItLegal() {
        Game game = startWith(hand(WILD_DRAW_FOUR, Card.wild()));
        game.playCard(0, Color.GREEN);

        assertFalse(game.challengeWildDrawFour());
    }

    /** Partition: an action card of the active colour makes it illegal. */
    @Test
    void holdingAnActionCardOfTheActiveColourMakesItIllegal() {
        Game game = startWith(hand(WILD_DRAW_FOUR, Card.action(Color.RED, CardType.SKIP)));
        game.playCard(0, Color.GREEN);

        assertTrue(game.challengeWildDrawFour());
    }
}
