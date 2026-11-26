package uno;

import java.util.Arrays;

import uno.controller.GameController;
import uno.model.Deck;
import uno.model.Game;
import uno.model.Player;
import uno.model.RandomShuffler;
import uno.view.ConsoleView;

/** Entry point: {@code java -jar uno-game.jar [--color]}. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean colours = Arrays.asList(args).contains("--color");
        ConsoleView view = new ConsoleView(System.in, System.out, colours);
        view.showMessage("UNO - two players, official rules. Type 'help' during the game.");

        Player first = askPlayer(view, 1);
        Player second = askPlayer(view, 2);
        Game game = new Game(first, second, Deck.standard(), new RandomShuffler());
        new GameController(game, view).run();
    }

    private static Player askPlayer(ConsoleView view, int number) {
        while (true) {
            String name = view.ask("Name of player " + number + ": ");
            if (name == null) {
                return new Player("Player " + number);  // input closed: use a default name
            }
            try {
                return new Player(name);
            } catch (IllegalArgumentException e) {
                view.showError(e.getMessage());
            }
        }
    }
}
