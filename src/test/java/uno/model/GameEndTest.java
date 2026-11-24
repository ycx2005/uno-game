package uno.model;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
