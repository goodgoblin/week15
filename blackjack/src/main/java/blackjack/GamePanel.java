package blackjack;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {

    private final int width;
    private final int height;
    private final GameState game = new GameState();
    private final List<RetroButton> buttons = new ArrayList<>();

    private Timer dealerTimer;
    private Timer animTimer;
    private int tick = 0;
    private boolean blink = true;

    public GamePanel(int w, int h) {
        this.width = w;
        this.height = h;
        setPreferredSize(new Dimension(w, h));
        setBackground(RetroTheme.BG);
        setFocusable(true);

        dealerTimer = new Timer(700, e -> {
            boolean done = game.dealerStep();
            rebuildButtons();
            if (done) dealerTimer.stop();
            repaint();
        });
        dealerTimer.setRepeats(true);

        animTimer = new Timer(60, e -> {
            tick++;
            if (tick % 8 == 0) blink = !blink;
            repaint();
        });
        animTimer.start();

        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                for (RetroButton b : buttons) {
                    b.hovered = b.contains(e.getX(), e.getY());
                }
                repaint();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { handleKey(e); }
        });

        rebuildButtons();
    }

    private void handleClick(int x, int y) {
        for (RetroButton b : buttons) {
            if (b.contains(x, y)) {
                b.click();
                rebuildButtons();
                maybeStartDealer();
                repaint();
                return;
            }
        }
        if (game.phase() == GameState.Phase.TITLE) {
            startGame();
        }
    }

    private void handleKey(KeyEvent e) {
        int k = e.getKeyCode();
        if (game.phase() == GameState.Phase.TITLE
                && (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER)) {
            startGame();
            return;
        }
        switch (game.phase()) {
            case BETTING -> {
                if (k == KeyEvent.VK_LEFT)  game.lowerBet();
                if (k == KeyEvent.VK_RIGHT) game.raiseBet();
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) game.confirmBet();
            }
            case PLAYER_TURN -> {
                if (k == KeyEvent.VK_H) game.hit();
                if (k == KeyEvent.VK_S) game.stand();
                if (k == KeyEvent.VK_D) game.doubleDown();
            }
            case ROUND_END -> {
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) game.nextRound();
            }
            case GAME_OVER -> {
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) startGame();
            }
            default -> { }
        }
        rebuildButtons();
        maybeStartDealer();
        repaint();
    }

    private void startGame() {
        game.startGame();
        rebuildButtons();
        maybeStartDealer();
    }

    private void maybeStartDealer() {
        if (game.phase() == GameState.Phase.DEALER_TURN && !dealerTimer.isRunning()) {
            dealerTimer.start();
        }
    }

    private void rebuildButtons() {
        buttons.clear();
        int by = 555;
        switch (game.phase()) {
            case TITLE -> {
                buttons.add(new RetroButton("PRESS START", width / 2 - 140, by, 280, 56,
                        RetroTheme.YELLOW, this::startGame));
            }
            case BETTING -> {
                addRow(by, new String[]{"- BET", "+ BET", "DEAL"},
                        new Color[]{RetroTheme.MAGENTA, RetroTheme.CYAN, RetroTheme.YELLOW},
                        new Runnable[]{game::lowerBet, game::raiseBet, game::confirmBet});
            }
            case PLAYER_TURN -> {
                Player p = game.active();
                boolean canDouble = p.hand().size() == 2 && p.bankroll() >= p.bet();
                List<String> labels = new ArrayList<>();
                List<Color> colors = new ArrayList<>();
                List<Runnable> acts = new ArrayList<>();
                labels.add("HIT");    colors.add(RetroTheme.GREEN);   acts.add(game::hit);
                labels.add("STAND");  colors.add(RetroTheme.YELLOW);  acts.add(game::stand);
                if (canDouble) {
                    labels.add("DOUBLE"); colors.add(RetroTheme.MAGENTA); acts.add(game::doubleDown);
                }
                addRow(by, labels.toArray(new String[0]),
                        colors.toArray(new Color[0]),
                        acts.toArray(new Runnable[0]));
            }
            case ROUND_END -> {
                buttons.add(new RetroButton("NEXT HAND", width / 2 - 100, by, 200, 56,
                        RetroTheme.YELLOW, game::nextRound));
            }
            case GAME_OVER -> {
                buttons.add(new RetroButton("NEW GAME", width / 2 - 100, by, 200, 56,
                        RetroTheme.GREEN, this::startGame));
            }
            default -> { }
        }
    }

    private void addRow(int by, String[] labels, Color[] colors, Runnable[] acts) {
        int bw = 160, bh = 56, gap = 20;
        int total = labels.length * bw + (labels.length - 1) * gap;
        int x0 = width / 2 - total / 2;
        for (int i = 0; i < labels.length; i++) {
            buttons.add(new RetroButton(labels[i],
                    x0 + i * (bw + gap), by, bw, bh, colors[i], acts[i]));
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        RetroTheme.pixelHints(g);

        // Background
        g.setColor(RetroTheme.BG);
        g.fillRect(0, 0, width, height);

        if (game.phase() == GameState.Phase.TITLE) {
            TitleRenderer.draw(g, width, height, blink);
        } else {
            TableRenderer.draw(g, width, height, game, tick);
        }

        for (RetroButton b : buttons) b.draw(g);
        RetroTheme.drawScanlines(g, width, height);
    }
}

