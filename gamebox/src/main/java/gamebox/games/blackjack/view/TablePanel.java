package gamebox.games.blackjack.view;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import gamebox.games.blackjack.model.BlackjackRound;
import gamebox.ui.RetroPanel;
import gamebox.ui.RetroTheme;

public class TablePanel extends RetroPanel {
    private final BlackjackRound round;
    private final HandRenderer hr = new HandRenderer();
    private String message = "";

    public TablePanel(BlackjackRound round) {
        this.round = round;
        setPreferredSize(new Dimension(720, 400));
    }

    public void setMessage(String m) {
        this.message = m == null ? "" : m;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int margin = 24;
        int w = getWidth() - 2 * margin;
        int h = getHeight() - 2 * margin;
        g2.setColor(RetroTheme.FELT_DARK);
        g2.fillRoundRect(margin, margin, w, h, 36, 36);
        g2.setColor(RetroTheme.FELT);
        g2.fillRoundRect(margin + 6, margin + 6, w - 12, h - 12, 30, 30);
        g2.setColor(RetroTheme.NEON_CYAN);
        g2.drawRoundRect(margin, margin, w, h, 36, 36);

        g2.setFont(RetroTheme.SMALL);
        g2.setColor(RetroTheme.FG);
        int dealerY = margin + 30;
        g2.drawString("DEALER", margin + 30, dealerY);
        int hideIdx = round.isDealerHoleHidden() ? 1 : -1;
        hr.paint(g2, round.dealer(), margin + 30, dealerY + 8, hideIdx);
        if (!round.isDealerHoleHidden() && round.dealer().size() > 0) {
            g2.setColor(RetroTheme.NEON_YELLOW);
            g2.drawString("TOTAL: " + round.dealer().total(),
                    margin + 30, dealerY + 8 + CardRenderer.H + 18);
        }

        int playerY = getHeight() - margin - 30 - CardRenderer.H;
        g2.setColor(RetroTheme.FG);
        g2.drawString("YOU", margin + 30, playerY - 6);
        hr.paint(g2, round.player(), margin + 30, playerY, -1);
        if (round.player().size() > 0) {
            g2.setColor(RetroTheme.NEON_YELLOW);
            g2.drawString("TOTAL: " + round.player().total(),
                    margin + 30, playerY + CardRenderer.H + 18);
        }

        if (!message.isEmpty()) {
            g2.setFont(RetroTheme.TITLE);
            g2.setColor(RetroTheme.NEON_MAGENTA);
            FontMetrics fm = g2.getFontMetrics();
            int mw = fm.stringWidth(message);
            g2.drawString(message, (getWidth() - mw) / 2, getHeight() / 2 + fm.getAscent() / 2);
        }

        g2.dispose();
    }
}

