package uno.view;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

import uno.controller.CommandParser;
import uno.controller.GameView;
import uno.model.Card;
import uno.model.Color;
import uno.model.GamePhase;
import uno.model.GameState;
import uno.model.Player;

/**
 * Terminal view for two players sharing one keyboard (hot seat). When the turn changes the screen is
 * scrolled away and the next player presses Enter, so that nobody sees the other player's hand.
 */
public class ConsoleView implements GameView {

    private static final String SEPARATOR = "-".repeat(64);
    private static final int BLANK_LINES_ON_HANDOVER = 40;

    private final Scanner in;
    private final PrintStream out;
    private final CardRenderer renderer;
    private Player lastPlayerShown;

    public ConsoleView(InputStream in, PrintStream out, boolean ansiColours) {
        this.in = new Scanner(in, StandardCharsets.UTF_8);
        this.out = out;
        this.renderer = new CardRenderer(ansiColours);
    }

    @Override
    public void showState(GameState game) {
        Player current = game.getCurrentPlayer();
        if (current != lastPlayerShown) {
            handOver(current);
            lastPlayerShown = current;
        }
        Card top = game.getTopCard();
        Color active = game.getActiveColor();
        Player opponent = game.getOpponent();

        out.println(SEPARATOR);
        out.printf("Top card: %s   Active colour: %s%n", renderer.render(top), renderer.render(active));
        out.printf("%s has %d card(s). Draw pile: %d card(s).%n",
                opponent.getName(), opponent.getHand().size(), game.getDrawPileSize());
        out.println();
        out.printf("%s, your hand (* = playable):%n", current.getName());
        List<Card> cards = current.getHand().cards();
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            String playable = card.canBePlayedOn(top, active) ? " *" : "";
            out.printf("  %2d) %s%s%n", i + 1, renderer.render(card), playable);
        }
        out.println();
        if (game.getPhase() == GamePhase.AWAITING_DRAWN_CARD_DECISION) {
            out.printf("You drew a playable card: 'play %d' to play it or 'pass' to keep it.%n", cards.size());
        } else {
            out.println("Commands: play <n> [colour], draw, uno, help, quit");
        }
    }

    @Override
    public String readCommand(Player player) {
        out.print(player.getName() + "> ");
        return readLine().orElse("quit");
    }

    @Override
    public Color askColor(Player player) {
        while (true) {
            out.print(player.getName() + ", choose a colour (red, yellow, green, blue): ");
            Optional<String> line = readLine();
            if (line.isEmpty()) {
                return Color.RED;   // input closed: any valid colour lets the game finish cleanly
            }
            Optional<Color> colour = CommandParser.parseColor(line.get());
            if (colour.isPresent()) {
                return colour.get();
            }
            showError("Unknown colour '" + line.get() + "'.");
        }
    }

    @Override
    public boolean askYesNo(Player player, String question) {
        while (true) {
            out.print(player.getName() + ": " + question + " (y/n) ");
            Optional<String> line = readLine();
            if (line.isEmpty()) {
                return false;
            }
            String answer = line.get().strip().toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            showError("Please answer y or n.");
        }
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void showError(String message) {
        out.println("! " + message);
    }

    @Override
    public void showWinner(Player winner) {
        out.println();
        out.println("*".repeat(40));
        out.printf("  %s wins the game! UNO!%n", winner.getName());
        out.println("*".repeat(40));
    }

    /** Asks a free-text question, used by Main for the player names. Returns null if input is closed. */
    public String ask(String prompt) {
        out.print(prompt);
        return readLine().orElse(null);
    }

    private void handOver(Player next) {
        out.print(System.lineSeparator().repeat(BLANK_LINES_ON_HANDOVER));
        out.printf("=== %s's turn. Press Enter when ready. ===%n", next.getName());
        readLine();
    }

    private Optional<String> readLine() {
        return in.hasNextLine() ? Optional.of(in.nextLine()) : Optional.empty();
    }
}
