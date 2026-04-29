package gamebox.games.blackjack.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import gamebox.games.blackjack.model.Card;
import gamebox.ui.RetroTheme;

public final class CardRenderer {
    public static final int W = 64;
    public static final int H = 96;

    private static final Color RED   = new Color(0xC8102E);
    private static final Color BLACK = new Color(0x101018);

    public void paint(Graphics2D g, Card c, int x, int y) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, W, H, 10, 10);
        g.setColor(RetroTheme.BG);
        g.drawRoundRect(x, y, W, H, 10, 10);

        Color ink = c.getSuit().isRed() ? RED : BLACK;
        g.setColor(ink);

        Font corner = RetroTheme.SMALL;
        g.setFont(corner);
        FontMetrics fm = g.getFontMetrics();
        String label = c.getRank().label();
        g.drawString(label, x + 6, y + 6 + fm.getAscent());

        Font big = new Font(Font.MONOSPACED, Font.BOLD, 28);
        g.setFont(big);
        fm = g.getFontMetrics();
        String glyph = c.getSuit().glyph();
        int gw = fm.stringWidth(glyph);
        g.drawString(glyph, x + (W - gw) / 2, y + (H + fm.getAscent()) / 2 - 4);

        g.setFont(corner);
        fm = g.getFontMetrics();
        int lw = fm.stringWidth(label);
        g.drawString(label, x + W - 6 - lw, y + H - 8);
    }

    public void paintFaceDown(Graphics2D g, int x, int y) {
        g.setColor(RetroTheme.NEON_MAGENTA);
        g.fillRoundRect(x, y, W, H, 10, 10);
        g.setColor(RetroTheme.BG);
        g.drawRoundRect(x, y, W, H, 10, 10);
        g.setColor(new Color(0, 0, 0, 110));
        for (int yy = y + 8; yy < y + H - 8; yy += 6) {
            for (int xx = x + 8; xx < x + W - 8; xx += 6) {
                g.fillRect(xx, yy, 3, 3);
            }
        }
    }
}

