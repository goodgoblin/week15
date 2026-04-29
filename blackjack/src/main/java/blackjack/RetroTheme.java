package blackjack;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class RetroTheme {

    private RetroTheme() {}

    // Tapper-style saturated arcade palette
    public static final Color BG          = new Color(8, 16, 56);
    public static final Color BG_DARK     = new Color(4, 8, 28);
    public static final Color FELT        = new Color(20, 80, 36);
    public static final Color FELT_DARK   = new Color(10, 50, 22);
    public static final Color RED         = new Color(232, 40, 40);
    public static final Color YELLOW      = new Color(248, 208, 32);
    public static final Color CYAN        = new Color(64, 216, 232);
    public static final Color MAGENTA     = new Color(232, 80, 184);
    public static final Color GREEN       = new Color(96, 224, 96);
    public static final Color WHITE       = new Color(248, 248, 248);
    public static final Color GREY        = new Color(120, 120, 144);
    public static final Color SHADOW      = new Color(0, 0, 0, 160);

    public static Font font(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    public static void pixelHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED);
    }

    /** Draw chunky text with a hard pixel shadow. */
    public static void drawText(Graphics2D g, String s, int x, int y,
                                Color fg, Color shadow, int size) {
        g.setFont(font(size));
        if (shadow != null) {
            g.setColor(shadow);
            g.drawString(s, x + 2, y + 2);
        }
        g.setColor(fg);
        g.drawString(s, x, y);
    }

    public static void drawTextCentered(Graphics2D g, String s, int cx, int y,
                                        Color fg, Color shadow, int size) {
        g.setFont(font(size));
        int w = g.getFontMetrics().stringWidth(s);
        drawText(g, s, cx - w / 2, y, fg, shadow, size);
    }

    /** Subtle horizontal scanline overlay. */
    public static void drawScanlines(Graphics2D g, int w, int h) {
        g.setColor(new Color(0, 0, 0, 48));
        for (int y = 0; y < h; y += 3) {
            g.fillRect(0, y, w, 1);
        }
    }

    /** Bordered arcade panel: flat fill with a thick contrasting outline. */
    public static void drawPanel(Graphics2D g, int x, int y, int w, int h,
                                 Color fill, Color border) {
        g.setColor(fill);
        g.fillRect(x, y, w, h);
        g.setColor(border);
        for (int i = 0; i < 3; i++) {
            g.drawRect(x + i, y + i, w - 1 - i * 2, h - 1 - i * 2);
        }
    }
}

