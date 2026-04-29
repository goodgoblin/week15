package blackjack;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class CardRenderer {

    public static final int W = 64;
    public static final int H = 88;

    private CardRenderer() {}

    public static void drawBack(Graphics2D g, int x, int y) {
        // White border
        g.setColor(RetroTheme.WHITE);
        g.fillRect(x, y, W, H);
        g.setColor(RetroTheme.BG_DARK);
        g.fillRect(x + 3, y + 3, W - 6, H - 6);

        // Diamond pattern in cyan/magenta
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 5; col++) {
                int px = x + 6 + col * 11 + (row % 2) * 5;
                int py = y + 8 + row * 11;
                g.setColor((row + col) % 2 == 0 ? RetroTheme.CYAN : RetroTheme.MAGENTA);
                g.fillRect(px, py, 6, 6);
            }
        }
        // Outer pixel border
        g.setColor(RetroTheme.YELLOW);
        for (int i = 0; i < 2; i++) {
            g.drawRect(x + i, y + i, W - 1 - i * 2, H - 1 - i * 2);
        }
    }

    public static void drawFace(Graphics2D g, int x, int y, Card c) {
        // Card face
        g.setColor(RetroTheme.WHITE);
        g.fillRect(x, y, W, H);
        // Pixel border
        g.setColor(RetroTheme.BG_DARK);
        for (int i = 0; i < 2; i++) {
            g.drawRect(x + i, y + i, W - 1 - i * 2, H - 1 - i * 2);
        }

        Color ink = c.suit.red ? RetroTheme.RED : RetroTheme.BG_DARK;

        // Top-left rank + suit
        g.setColor(ink);
        g.setFont(RetroTheme.font(16));
        g.drawString(c.rank.label, x + 5, y + 18);
        g.setFont(RetroTheme.font(14));
        g.drawString(c.suit.symbol, x + 5, y + 32);

        // Bottom-right rank + suit (no rotation, just mirrored placement)
        g.setFont(RetroTheme.font(16));
        int rw = g.getFontMetrics().stringWidth(c.rank.label);
        g.drawString(c.rank.label, x + W - 5 - rw, y + H - 8);
        g.setFont(RetroTheme.font(14));
        int sw = g.getFontMetrics().stringWidth(c.suit.symbol);
        g.drawString(c.suit.symbol, x + W - 5 - sw, y + H - 22);

        // Big center suit symbol
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 36));
        int csw = g.getFontMetrics().stringWidth(c.suit.symbol);
        g.drawString(c.suit.symbol, x + W / 2 - csw / 2, y + H / 2 + 12);
    }

    /** Draw a hand of cards stacked horizontally with overlap. */
    public static void drawHand(Graphics2D g, int cx, int y, Hand hand,
                                boolean hideSecond) {
        int n = hand.size();
        if (n == 0) return;
        int step = 22;
        int totalW = W + (n - 1) * step;
        int x = cx - totalW / 2;
        for (int i = 0; i < n; i++) {
            if (hideSecond && i == 1) {
                drawBack(g, x + i * step, y);
            } else {
                drawFace(g, x + i * step, y, hand.cards().get(i));
            }
        }
    }
}

