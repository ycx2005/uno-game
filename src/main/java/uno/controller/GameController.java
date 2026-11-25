package uno.controller;

import java.util.Objects;
import java.util.Optional;

import uno.model.Card;
import uno.model.Game;
import uno.model.GamePhase;
import uno.model.IllegalMoveException;
import uno.model.Player;

/** Runs the game loop: reads commands from the view, applies them to the model and reports results. */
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

    public GameController(Game game, GameView view) {
        this.game = Objects.requireNonNull(game, "game");
        this.view = Objects.requireNonNull(view, "view");
    }

    /** Starts the game if needed and plays until someone wins or quits. */
    public void run() {
        if (game.getPhase() == GamePhase.NOT_STARTED) {
            game.start();
        }
        boolean running = true;
        while (running && game.getPhase() != GamePhase.FINISHED) {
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
            case PLAY -> {
                game.playCard(command.cardIndex(), command.color());
                view.showMessage(player.getName() + " played " + game.getTopCard());
            }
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
}
