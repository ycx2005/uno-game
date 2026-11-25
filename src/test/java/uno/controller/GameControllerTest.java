package uno.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import uno.model.Card;
import uno.model.Color;
import uno.model.Game;
import uno.model.GamePhase;
import uno.model.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uno.model.TestDecks.dealing;
import static uno.model.TestDecks.filler;
import static uno.model.TestDecks.hand;
import static uno.model.TestDecks.keepOnly;

/**
 * Tests for {@link GameController}. The view is a Mockito mock that returns the commands typed by the
 * players; the model is a real {@link Game} with a deck in a known order and a no-op shuffler.
 */
class GameControllerTest {

    private static final Card RED_5 = Card.number(Color.RED, 5);
    private static final Card RED_3 = Card.number(Color.RED, 3);
    private static final Card BLUE_1 = Card.number(Color.BLUE, 1);
    private static final Card BLUE_7 = Card.number(Color.BLUE, 7);

    private final Player alice = new Player("Alice");
    private final Player bob = new Player("Bob");
    private final GameView view = mock(GameView.class);

    @Test
    void runStartsTheGameAndShowsTheTable() {
        Game game = gameWith(hand(), RED_5, filler(10));
        commands("quit");

        new GameController(game, view).run();

        assertEquals(GamePhase.PLAYING, game.getPhase());
        verify(view).showState(game);
        verify(view, never()).showWinner(any());
    }

    @Test
    void drawCommandDrawsACard() {
        Game game = gameWith(hand(), RED_5, List.of(BLUE_1));
        commands("draw", "quit");

        new GameController(game, view).run();

        assertEquals(8, alice.getHand().size());
        assertSame(bob, game.getCurrentPlayer());
    }

    /** The user types 1-based positions: "play 2" plays the second card. */
    @Test
    void playCommandPlaysTheCardAtTheTypedPosition() {
        Game game = gameWith(hand(BLUE_7, RED_3), RED_5, filler(10));
        commands("play 2", "quit");

        new GameController(game, view).run();

        assertEquals(RED_3, game.getTopCard());
        verify(view).showMessage(contains("Alice played RED 3"));
    }

    @Test
    void invalidCommandShowsAnErrorAndKeepsTheTurn() {
        Game game = gameWith(hand(), RED_5, filler(10));
        commands("dance", "quit");

        new GameController(game, view).run();

        verify(view).showError(contains("dance"));
        assertSame(alice, game.getCurrentPlayer());
    }

    /** A move rejected by the model is reported and the game does not change. */
    @Test
    void illegalMoveShowsTheReasonAndChangesNothing() {
        Game game = gameWith(hand(BLUE_7), RED_5, filler(10));
        commands("play 1", "quit");

        new GameController(game, view).run();

        verify(view).showError(contains("cannot be played"));
        assertEquals(7, alice.getHand().size());
    }

    @Test
    void helpShowsTheListOfCommands() {
        Game game = gameWith(hand(), RED_5, filler(10));
        commands("help", "quit");

        new GameController(game, view).run();

        verify(view).showMessage(GameController.HELP);
    }

    @Test
    void winnerIsShownWhenTheGameEnds() {
        Game game = gameWith(hand(RED_3), RED_5, filler(10));
        game.start();
        keepOnly(alice, 1);
        commands("play 1");

        new GameController(game, view).run();

        assertEquals(GamePhase.FINISHED, game.getPhase());
        verify(view).showWinner(alice);
    }

    private Game gameWith(List<Card> aliceHand, Card starter, List<Card> drawPile) {
        return new Game(alice, bob, dealing(aliceHand, hand(), starter, drawPile), cards -> { });
    }

    /** Stubs the commands typed by the players, in order; Mockito repeats the last one. */
    private void commands(String first, String... rest) {
        when(view.readCommand(any())).thenReturn(first, rest);
    }

    // ----- Wild cards ----------------------------------------------------------------------------

    @Test
    void wildPlayedWithoutAColourAsksThePlayerForIt() {
        Game game = gameWith(hand(Card.wild()), RED_5, filler(10));
        commands("play 1", "quit");
        when(view.askColor(alice)).thenReturn(Color.BLUE);

        new GameController(game, view).run();

        assertEquals(Color.BLUE, game.getActiveColor());
        verify(view).askColor(alice);
    }

    @Test
    void wildPlayedWithAColourDoesNotAsk() {
        Game game = gameWith(hand(Card.wild()), RED_5, filler(10));
        commands("play 1 green", "quit");

        new GameController(game, view).run();

        assertEquals(Color.GREEN, game.getActiveColor());
        verify(view, never()).askColor(any());
    }

    /** Invalid answer (WILD) from the view: the player is asked again. */
    @Test
    void invalidColourAnswerIsAskedAgain() {
        Game game = gameWith(hand(Card.wild()), RED_5, filler(10));
        commands("play 1", "quit");
        when(view.askColor(alice)).thenReturn(Color.WILD, Color.YELLOW);

        new GameController(game, view).run();

        assertEquals(Color.YELLOW, game.getActiveColor());
        verify(view, times(2)).askColor(alice);
    }

    @Test
    void wildAsFirstCardAsksTheFirstPlayerForTheColour() {
        Game game = gameWith(hand(), Card.wild(), filler(10));
        commands("quit");
        when(view.askColor(alice)).thenReturn(Color.GREEN);

        new GameController(game, view).run();

        assertEquals(Color.GREEN, game.getActiveColor());
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    // ----- Wild Draw Four challenge ----------------------------------------------------------------

    @Test
    void opponentWhoDoesNotChallengeDrawsFour() {
        Game game = gameWith(hand(Card.wildDrawFour(), BLUE_1), RED_5, filler(20));
        commands("play 1 green", "quit");

        new GameController(game, view).run();

        verify(view).askYesNo(eq(bob), contains("Challenge"));
        assertEquals(11, bob.getHand().size());
    }

    @Test
    void successfulChallengeIsReported() {
        Game game = gameWith(hand(Card.wildDrawFour(), RED_3), RED_5, filler(20));
        commands("play 1 green", "quit");
        when(view.askYesNo(eq(bob), contains("Challenge"))).thenReturn(true);

        new GameController(game, view).run();

        assertEquals(10, alice.getHand().size());
        verify(view).showMessage(contains("Challenge successful"));
    }

    @Test
    void failedChallengeIsReported() {
        Game game = gameWith(hand(Card.wildDrawFour(), BLUE_1), RED_5, filler(20));
        commands("play 1 green", "quit");
        when(view.askYesNo(eq(bob), contains("Challenge"))).thenReturn(true);

        new GameController(game, view).run();

        assertEquals(13, bob.getHand().size());
        verify(view).showMessage(contains("Challenge failed"));
    }

    // ----- UNO -------------------------------------------------------------------------------------

    @Test
    void opponentCanCatchAForgottenUno() {
        Game game = gameWith(hand(RED_3, RED_3), RED_5, filler(10));
        game.start();
        keepOnly(alice, 2);
        commands("play 1", "quit");
        when(view.askYesNo(eq(bob), contains("UNO"))).thenReturn(true);

        new GameController(game, view).run();

        assertEquals(3, alice.getHand().size());
    }

    /** While the offence is open the loop runs several times, but the catch is offered only once. */
    @Test
    void catchIsOfferedOnlyOncePerOffence() {
        Game game = gameWith(hand(RED_3, RED_3), RED_5, filler(10));
        game.start();
        keepOnly(alice, 2);
        commands("play 1", "dance", "quit");

        new GameController(game, view).run();

        verify(view, times(1)).askYesNo(eq(bob), anyString());
    }

    @Test
    void sayingUnoProtectsThePlayer() {
        Game game = gameWith(hand(RED_3, RED_3), RED_5, filler(10));
        game.start();
        keepOnly(alice, 2);
        commands("uno", "play 1", "quit");

        new GameController(game, view).run();

        verify(view).showMessage("Alice says UNO!");
        verify(view, never()).askYesNo(any(), anyString());
    }
}
