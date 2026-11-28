package uno.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.text.DefaultCaret;

import uno.controller.GameView;
import uno.model.Card;
import uno.model.CardType;
import uno.model.Color;
import uno.model.GamePhase;
import uno.model.GameState;
import uno.model.Player;

/**
 * Simple Swing window for two players sharing one screen (hot seat). The controller runs on its own
 * thread and blocks in {@link #readCommand(Player)} until a button is clicked; every change to the
 * window happens on the Swing event thread. When the turn changes the hand is hidden until the next
 * player clicks "Show my hand".
 */
public class SwingView implements GameView {

    private static final java.awt.Color TABLE = new java.awt.Color(0x1E, 0x5C, 0x3A);
    private static final java.awt.Color TEXT = java.awt.Color.WHITE;
    private static final Dimension CARD_SIZE = new Dimension(78, 112);

    private final BlockingQueue<String> commands = new LinkedBlockingQueue<>();
    private final JFrame frame = new JFrame("UNO");
    private final JLabel status = label("", 15);
    private final JPanel topCardSlot = transparentPanel(new FlowLayout(FlowLayout.CENTER));
    private final JPanel hand = transparentPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
    private final JTextArea log = new JTextArea(7, 60);
    private final JButton drawButton = new JButton("Draw");
    private final JButton passButton = new JButton("Pass");
    private final JButton unoButton = new JButton("UNO!");
    private Player lastPlayerShown;

    public SwingView() {
        onEdt(this::buildWindow);
    }

    // ---- GameView, called from the controller thread ----

    @Override
    public void showState(GameState game) {
        Snapshot snapshot = Snapshot.of(game);
        boolean handOver = snapshot.current != lastPlayerShown;
        lastPlayerShown = snapshot.current;
        onEdt(() -> render(snapshot, handOver));
    }

    @Override
    public String readCommand(Player player) {
        try {
            return commands.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "quit";
        }
    }

    @Override
    public Color askColor(Player player) {
        Color[] colours = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        int choice = ask(() -> JOptionPane.showOptionDialog(frame, player.getName() + ", choose a colour:",
                "Wild card", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, colours, colours[0]));
        return choice >= 0 ? colours[choice] : Color.RED;
    }

    @Override
    public boolean askYesNo(Player player, String question) {
        int choice = ask(() -> JOptionPane.showConfirmDialog(frame, player.getName() + ": " + question,
                "UNO", JOptionPane.YES_NO_OPTION));
        return choice == JOptionPane.YES_OPTION;
    }

    @Override
    public void showMessage(String message) {
        onEdt(() -> log.append(message + System.lineSeparator()));
    }

    @Override
    public void showError(String message) {
        showMessage("! " + message);
    }

    @Override
    public void showWinner(Player winner) {
        ask(() -> {
            JOptionPane.showMessageDialog(frame, winner.getName() + " wins the game! UNO!", "Game over",
                    JOptionPane.INFORMATION_MESSAGE);
            return 0;
        });
    }

    /** Asks for a player's name, used by Main. Returns null if the dialog is cancelled. */
    public String askName(int number) {
        AtomicReference<String> name = new AtomicReference<>();
        onEdtAndWait(() -> name.set(JOptionPane.showInputDialog(frame, "Name of player " + number + ":")));
        return name.get();
    }

    /** Closes the window once the game loop has finished. */
    public void close() {
        onEdt(frame::dispose);
    }

    // ---- Swing, on the event thread ----

    private void buildWindow() {
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                commands.add("quit");
                frame.dispose();
            }
        });

        JPanel table = transparentPanel(new BorderLayout(8, 8));
        table.setOpaque(true);
        table.setBackground(TABLE);
        table.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        topCardSlot.setPreferredSize(new Dimension(CARD_SIZE.width, CARD_SIZE.height + 10));
        JPanel top = transparentPanel(new BorderLayout());
        top.add(status, BorderLayout.NORTH);
        top.add(topCardSlot, BorderLayout.CENTER);
        table.add(top, BorderLayout.NORTH);

        JScrollPane handScroll = new JScrollPane(hand);
        handScroll.setOpaque(false);
        handScroll.getViewport().setOpaque(false);
        handScroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TEXT), "Your hand",
                0, 0, null, TEXT));
        handScroll.setPreferredSize(new Dimension(900, CARD_SIZE.height + 60));
        handScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        table.add(handScroll, BorderLayout.CENTER);

        JPanel buttons = transparentPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        drawButton.addActionListener(e -> commands.add("draw"));
        passButton.addActionListener(e -> commands.add("pass"));
        unoButton.addActionListener(e -> commands.add("uno"));
        buttons.add(drawButton);
        buttons.add(passButton);
        buttons.add(unoButton);

        log.setEditable(false);
        log.setLineWrap(true);
        ((DefaultCaret) log.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        JPanel bottom = transparentPanel(new BorderLayout(0, 8));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(new JScrollPane(log), BorderLayout.CENTER);
        table.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(table);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void render(Snapshot s, boolean handOver) {
        status.setText(String.format("%s's turn  ·  %s has %d card(s)  ·  draw pile: %d  ·  active colour: %s",
                s.current.getName(), s.opponent.getName(), s.opponentCards, s.drawPile, s.activeColor));
        topCardSlot.removeAll();
        topCardSlot.add(cardButton(s.top, s.activeColor));

        if (handOver) {
            showHiddenHand(s);
        } else {
            showHand(s);
        }
        frame.revalidate();
        frame.repaint();
    }

    /** Hot seat: the next player has to click before seeing their cards. */
    private void showHiddenHand(Snapshot s) {
        setActionsEnabled(false);
        hand.removeAll();
        JButton reveal = new JButton(s.current.getName() + ": show my hand");
        reveal.addActionListener(e -> showHand(s));
        hand.add(reveal);
    }

    private void showHand(Snapshot s) {
        setActionsEnabled(true);
        drawButton.setEnabled(s.phase != GamePhase.AWAITING_DRAWN_CARD_DECISION);
        passButton.setEnabled(s.phase == GamePhase.AWAITING_DRAWN_CARD_DECISION);
        hand.removeAll();
        for (int i = 0; i < s.cards.size(); i++) {
            Card card = s.cards.get(i);
            JButton button = cardButton(card, card.getColor());
            boolean playable = s.phase == GamePhase.AWAITING_DRAWN_CARD_DECISION
                    ? i == s.cards.size() - 1          // only the card just drawn may be played
                    : card.canBePlayedOn(s.top, s.activeColor);
            button.setEnabled(playable);
            String command = "play " + (i + 1);
            button.addActionListener(e -> commands.add(command));
            hand.add(button);
        }
        hand.revalidate();
        hand.repaint();
    }

    private void setActionsEnabled(boolean enabled) {
        drawButton.setEnabled(enabled);
        passButton.setEnabled(enabled);
        unoButton.setEnabled(enabled);
    }

    private static JButton cardButton(Card card, Color colour) {
        JButton button = new JButton("<html><center>" + label(card) + "</center></html>");
        button.setPreferredSize(CARD_SIZE);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, card.getType() == CardType.NUMBER ? 30 : 14));
        button.setBackground(awt(colour));
        button.setForeground(colour == Color.YELLOW ? java.awt.Color.BLACK : java.awt.Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(java.awt.Color.WHITE, 3));
        button.setToolTipText(card.toString());
        return button;
    }

    private static String label(Card card) {
        return switch (card.getType()) {
            case NUMBER -> String.valueOf(card.getNumber());
            case SKIP -> "SKIP";
            case REVERSE -> "REVERSE";
            case DRAW_TWO -> "+2";
            case WILD -> "WILD";
            case WILD_DRAW_FOUR -> "WILD<br>+4";
        };
    }

    private static java.awt.Color awt(Color colour) {
        return switch (colour) {
            case RED -> new java.awt.Color(0xD7, 0x26, 0x00);
            case YELLOW -> new java.awt.Color(0xEC, 0xD4, 0x07);
            case GREEN -> new java.awt.Color(0x37, 0x97, 0x11);
            case BLUE -> new java.awt.Color(0x09, 0x56, 0xBF);
            case WILD -> new java.awt.Color(0x22, 0x22, 0x22);
        };
    }

    private static JLabel label(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(TEXT);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        return label;
    }

    private static JPanel transparentPanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    // ---- threading helpers ----

    private int ask(Supplier<Integer> dialog) {
        AtomicReference<Integer> answer = new AtomicReference<>(-1);
        onEdtAndWait(() -> answer.set(dialog.get()));
        return answer.get();
    }

    private static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

    private static void onEdtAndWait(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    /** Copy of the game state taken on the controller thread, so Swing never reads the live game. */
    private record Snapshot(GamePhase phase, Player current, Player opponent, int opponentCards, Card top,
            Color activeColor, int drawPile, List<Card> cards) {

        static Snapshot of(GameState game) {
            return new Snapshot(game.getPhase(), game.getCurrentPlayer(), game.getOpponent(),
                    game.getOpponent().getHand().size(), game.getTopCard(), game.getActiveColor(),
                    game.getDrawPileSize(), List.copyOf(game.getCurrentPlayer().getHand().cards()));
        }
    }
}
