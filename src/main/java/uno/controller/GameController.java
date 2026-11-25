package uno.controller;

import java.util.Objects;
import java.util.Optional;

import uno.model.Card;
import uno.model.Color;
import uno.model.Game;
import uno.model.GamePhase;
import uno.model.Hand;
import uno.model.IllegalMoveException;
import uno.model.Player;

/**
 * Runs the game loop: reads commands from the view, applies them to the model and reports results.
 *
 * <p>Two-player hot-seat game on one terminal. Decisions that belong to the player who is not on turn
 * (catching a forgotten UNO, challenging a Wild Draw Four) are asked through
 * {@link GameView#askYesNo(Player, String)}.
 */
public class GameController {

    static final String HELP = String.join(System.lineSeparator(),
            "play <n> [colour]  play the n-th card of your hand (wild cards: 'play 3 red')",
            "draw               draw a card",
            "pass               keep the card you just drew",
            "uno                say UNO before playing your second-to-last card",
            "help               show this help",
            "quit               leave the game");

    private final Game game;
    private final GameView view;
    private final CommandParser parser = new CommandParser();
    /** Whether the opponent has already been offered to catch the current UNO offence. */
    private boolean catchOffered;

    public GameController(Game game, GameView view) {
        this.game = Objects.requireNonNull(game, "game");
        this.view = Objects.requireNonNull(view, "view");
    }

    /** Starts the game if needed and plays until someone wins or quits. */
    public void run() {
        if (game.getPhase() == GamePhase.NOT_STARTED) {
            game.start();
        }
        if (game.getPhase() == GamePhase.AWAITING_INITIAL_COLOR) {
            Player first = game.getCurrentPlayer();
            view.showState(game);
            view.showMessage("The first card is a WILD: " + first.getName() + " chooses the colour.");
            game.chooseInitialColor(askColor(first));
        }
        boolean running = true;
        while (running && game.getPhase() != GamePhase.FINISHED) {
            offerUnoCatch();
            if (game.getPhase() == GamePhase.AWAITING_CHALLENGE_DECISION) {
                resolveWildDrawFour();
                continue;
            }
            view.showState(game);
            running = handle(view.readCommand(game.getCurrentPlayer()));
        }
        game.getWinner().ifPresent(view::showWinner);
    }

    /** @return false if the player quit */
    private boolean handle(String line) {
        try {
            return execute(parser.parse(line));
        } catch (InvalidCommandException | IllegalMoveException e) {
            view.showError(e.getMessage());
            return true;
        }
    }

    private boolean execute(Command command) {
        Player player = game.getCurrentPlayer();
        switch (command.type()) {
            case PLAY -> play(player, command);
            case DRAW -> draw(player);
            case PASS -> {
                game.pass();
                view.showMessage(player.getName() + " keeps the card.");
            }
            case UNO -> {
                game.callUno();
                view.showMessage(player.getName() + " says UNO!");
            }
            case HELP -> view.showMessage(HELP);
            case QUIT -> {
                view.showMessage("Game abandoned.");
                return false;
            }
        }
        return true;
    }

    private void play(Player player, Command command) {
        Hand hand = player.getHand();
        int index = command.cardIndex();
        Color colour = command.color();
        boolean wild = index >= 0 && index < hand.size() && hand.get(index).isWild();
        if (wild && colour == null) {
            colour = askColor(player);
        }
        game.playCard(index, colour);
        Card played = game.getTopCard();
        view.showMessage(player.getName() + " played " + played
                + (played.isWild() ? " and chose " + game.getActiveColor() : ""));
    }

    private void draw(Player player) {
        Optional<Card> drawn = game.drawCard();
        if (drawn.isEmpty()) {
            view.showMessage("There are no cards left to draw. The turn passes.");
        } else if (game.getPhase() == GamePhase.AWAITING_DRAWN_CARD_DECISION) {
            view.showMessage(player.getName() + " drew " + drawn.get() + ". Play it with 'play "
                    + player.getHand().size() + "' or keep it with 'pass'.");
        } else {
            view.showMessage(player.getName() + " drew a card that cannot be played. The turn passes.");
        }
    }

    /** Keeps asking until the view returns one of the four playable colours. */
    private Color askColor(Player player) {
        Color colour = view.askColor(player);
        while (colour == null || !colour.isPlayable()) {
            view.showError("Choose red, yellow, green or blue.");
            colour = view.askColor(player);
        }
        return colour;
    }

    private void resolveWildDrawFour() {
        Player decider = game.getCurrentPlayer();
        Player offender = game.getOpponent();
        view.showState(game);
        boolean challenge = view.askYesNo(decider,
                offender.getName() + " played WILD DRAW FOUR. Challenge it?");
        if (!challenge) {
            game.acceptWildDrawFour();
            view.showMessage(decider.getName() + " draws 4 cards and loses the turn.");
        } else if (game.challengeWildDrawFour()) {
            view.showMessage("Challenge successful! " + offender.getName() + " had a "
                    + "matching colour and draws 4 cards.");
        } else {
            view.showMessage("Challenge failed! " + decider.getName() + " draws 6 cards and loses the turn.");
        }
    }

    /** Offers the opponent of a player who forgot to say UNO one chance to catch them. */
    private void offerUnoCatch() {
        if (!game.isUnoCatchable()) {
            catchOffered = false;
            return;
        }
        if (catchOffered) {
            return;
        }
        catchOffered = true;
        Player offender = game.getUnoOffender().orElseThrow();
        Player catcher = opponentOf(offender);
        if (view.askYesNo(catcher, offender.getName() + " has one card left and did not say UNO! Catch them?")) {
            game.catchUno();
            view.showMessage(offender.getName() + " was caught and draws 2 cards.");
        }
    }

    private Player opponentOf(Player player) {
        return game.getPlayers().get(0) == player ? game.getPlayers().get(1) : game.getPlayers().get(0);
    }
}
