package gamebox.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class RetroButton extends JButton {
    private final Color accent;

    public RetroButton(String text) {
        this(text, RetroTheme.NEON_CYAN);
    }

    public RetroButton(String text, Color accent) {
        super(text);
        this.accent = accent;
        setFont(RetroTheme.BODY);
        setForeground(accent);
        setBackground(RetroTheme.BG);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorder(BorderFactory.createLineBorder(accent, 2));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (isEnabled() && getModel().isRollover()) {
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
            g2.fillRect(0, 0, getWidth(), getHeight());
        } else if (!isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 120));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

