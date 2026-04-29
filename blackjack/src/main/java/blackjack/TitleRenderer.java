package blackjack;

import java.awt.Color;
import java.awt.Graphics2D;

public final class TitleRenderer {

    private TitleRenderer() {}

    public static void draw(Graphics2D g, int w, int h, boolean blink) {
        // Starfield-ish background dots
        g.setColor(RetroTheme.BG_DARK);
        g.fillRect(0, 0, w, h);
        long seed = 1L;
        for (int i = 0; i < 80; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int sx = (int) ((seed >>> 33) % w);
            int sy = (int) ((seed >>> 17) % h);
            if (sy < 0) sy = -sy;
            if (sx < 0) sx = -sx;
            g.setColor((i % 3 == 0) ? RetroTheme.YELLOW : RetroTheme.WHITE);
            g.fillRect(sx, sy, 2, 2);
        }

        // Title bar block
        int bx = 80, by = 110, bw = w - 160, bh = 240;
        RetroTheme.drawPanel(g, bx, by, bw, bh, RetroTheme.FELT, RetroTheme.YELLOW);

        // BLACKJACK letters - big chunky
        Color[] cycle = { RetroTheme.RED, RetroTheme.YELLOW, RetroTheme.CYAN,
                          RetroTheme.MAGENTA, RetroTheme.GREEN };
        String title = "BLACKJACK";
        g.setFont(RetroTheme.font(72));
        int tw = g.getFontMetrics().stringWidth(title);
        int tx = w / 2 - tw / 2;
        int ty = by + 110;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            int cw = g.getFontMetrics().stringWidth(ch);
            // shadow
            g.setColor(RetroTheme.BG_DARK);
            g.drawString(ch, tx + 4, ty + 4);
            g.setColor(cycle[i % cycle.length]);
            g.drawString(ch, tx, ty);
            tx += cw;
        }

        RetroTheme.drawTextCentered(g, "*  21  OR  BUST  *",
                w / 2, by + 165, RetroTheme.WHITE, RetroTheme.BG_DARK, 24);
        RetroTheme.drawTextCentered(g, "4 PLAYERS  -  $100 EACH  -  WINNER TAKES ALL",
                w / 2, by + 200, RetroTheme.CYAN, RetroTheme.BG_DARK, 16);

        // Decorative card stack
        CardRenderer.drawBack(g, 120, 400);
        CardRenderer.drawBack(g, 140, 405);
        Card aceSpades = new Card(Card.Rank.ACE, Card.Suit.SPADES);
        CardRenderer.drawFace(g, 160, 410, aceSpades);

        Card kingHearts = new Card(Card.Rank.KING, Card.Suit.HEARTS);
        CardRenderer.drawFace(g, w - 224, 410, kingHearts);
        CardRenderer.drawBack(g, w - 184, 405);
        CardRenderer.drawBack(g, w - 164, 400);

        // Press start blink
        if (blink) {
            RetroTheme.drawTextCentered(g, "PRESS  START",
                    w / 2, 480, RetroTheme.YELLOW, RetroTheme.RED, 32);
        }

        // Bottom credits
        RetroTheme.drawTextCentered(g, "(C) 2026  ARCADE BLACKJACK",
                w / 2, h - 40, RetroTheme.MAGENTA, RetroTheme.BG_DARK, 14);
        RetroTheme.drawTextCentered(g, "INSERT  COIN  TO  CONTINUE",
                w / 2, h - 18, RetroTheme.GREY, null, 12);
    }
}

