package blackjack;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class RetroButton {

    public final String label;
    public final Rectangle bounds;
    public final Runnable action;
    public boolean enabled = true;
    public boolean hovered = false;
    public Color accent;

    public RetroButton(String label, int x, int y, int w, int h,
                       Color accent, Runnable action) {
        this.label = label;
        this.bounds = new Rectangle(x, y, w, h);
        this.accent = accent;
        this.action = action;
    }

    public boolean contains(int x, int y) {
        return enabled && bounds.contains(x, y);
    }

    public void click() {
        if (enabled && action != null) action.run();
    }

    public void draw(Graphics2D g) {
        Color fill = enabled
                ? (hovered ? accent.brighter() : accent)
                : RetroTheme.GREY;
        Color border = enabled ? RetroTheme.WHITE : RetroTheme.BG_DARK;

        // Pixel shadow
        g.setColor(RetroTheme.SHADOW);
        g.fillRect(bounds.x + 4, bounds.y + 4, bounds.width, bounds.height);

        RetroTheme.drawPanel(g, bounds.x, bounds.y,
                bounds.width, bounds.height, fill, border);

        Color text = enabled ? RetroTheme.BG_DARK : RetroTheme.BG;
        RetroTheme.drawTextCentered(g, label,
                bounds.x + bounds.width / 2,
                bounds.y + bounds.height / 2 + 7,
                text, null, 18);
    }
}

