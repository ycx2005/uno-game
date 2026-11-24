package uno.model;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;
import static uno.model.TestDecks.keepOnly;

/** Tests for the end of the round: the first player without cards wins. */
class GameEndTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_3 = Card.number(Color.RED, 3);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");

    @Test
    void playingTheLastCardWinsTheGame() {
        Game game = startWithAliceHolding(RED_3);

        game.playCard(0, null);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(Optional.of(alice), game.getWinner());
    }

    @Test
    void thereIsNoWinnerWhileTheGameIsInProgress() {
        Game game = startWithAliceHolding(RED_3);

        assertEquals(Optional.empty(), game.getWinner());
    }

    /** Arrange: Alice is left with only {@code lastCard}. */
    private Game startWithAliceHolding(Card lastCard) {
        Game game = new Game(alice, bob, dealing(hand(lastCard), hand(), RED_5, filler(20)), cards -> { });
        game.start();
        keepOnly(alice, 1);
        return game;
    }

    @Test
    void noActionIsAllowedAfterTheGameEnds() {
        Game game = startWithAliceHolding(RED_3);
        game.playCard(0, null);

        assertThrows(IllegalMoveException.class, () -> game.playCard(0, null));
        assertThrows(IllegalMoveException.class, game::drawCard);
        assertThrows(IllegalMoveException.class, game::pass);
        assertThrows(IllegalMoveException.class, game::callUno);
        assertThrows(IllegalMoveException.class, game::catchUno);
        assertThrows(IllegalMoveException.class, game::challengeWildDrawFour);
    }

    /** The round ends as soon as a hand is empty: the effect of the last card is not applied. */
    @Test
    void winningWithADrawTwoEndsTheGameImmediately() {
        Game game = startWithAliceHolding(Card.action(Color.RED, CardType.DRAW_TWO));

        game.playCard(0, null);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(7, bob.getHand().size());
    }

    /** Winning with a Wild Draw Four ends the game without a challenge. */
    @Test
    void winningWithAWildDrawFourEndsTheGameWithoutAChallenge() {
        Game game = startWithAliceHolding(Card.wildDrawFour());

        game.playCard(0, Color.BLUE);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(7, bob.getHand().size());
    }
}
