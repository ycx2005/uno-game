package uno.model;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.hand;

/** Tests for {@link Game#drawCard()} and {@link Game#pass()}. The top card is always RED 5. */
class GameDrawTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_2 = Card.number(Color.RED, 2);
    private static final Card RED_3 = Card.number(Color.RED, 3);
    private static final Card BLUE_1 = Card.number(Color.BLUE, 1);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");
    private final Shuffler shuffler = mock(Shuffler.class);

    @Test
    void drawnCardComesFromTheTopOfTheDrawPile() {
        Game game = startWith(hand(), List.of(BLUE_1, RED_2));

        Optional<Card> drawn = game.drawCard();

        assertEquals(Optional.of(BLUE_1), drawn);
        assertEquals(8, alice.getHand().size());
        assertEquals(BLUE_1, alice.getHand().get(7));
        assertEquals(1, game.getDrawPileSize());
    }

    /** Partition "drawn card cannot be played": the turn passes. */
    @Test
    void drawingAnUnplayableCardPassesTheTurn() {
        Game game = startWith(hand(), List.of(BLUE_1));

        game.drawCard();

        assertSame(bob, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    /** Partition "drawn card can be played": the player decides. */
    @Test
    void drawingAPlayableCardLetsThePlayerDecide() {
        Game game = startWith(hand(), List.of(RED_2));

        game.drawCard();

        assertSame(alice, game.getCurrentPlayer());
        assertEquals(GamePhase.AWAITING_DRAWN_CARD_DECISION, game.getPhase());
    }

    @Test
    void drawnPlayableCardCanBePlayedStraightAway() {
        Game game = startWith(hand(), List.of(RED_2));
        game.drawCard();

        game.playCard(7, null);

        assertEquals(RED_2, game.getTopCard());
        assertSame(bob, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    @Test
    void drawnPlayableCardCanBeKeptByPassing() {
        Game game = startWith(hand(), List.of(RED_2));
        game.drawCard();

        game.pass();

        assertEquals(8, alice.getHand().size());
        assertSame(bob, game.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    /** Official rule: a player may draw even when they hold a playable card. */
    @Test
    void drawingIsAllowedWithAPlayableCardInHand() {
        Game game = startWith(hand(RED_3), List.of(BLUE_1));

        game.drawCard();

        assertEquals(8, alice.getHand().size());
    }

    private Game startWith(List<Card> aliceHand, List<Card> drawPile) {
        Game game = new Game(alice, bob, dealing(aliceHand, hand(), RED_5, drawPile), shuffler);
        game.start();
        return game;
    }
}
