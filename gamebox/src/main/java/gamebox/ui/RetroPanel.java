package gamebox.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

public class RetroPanel extends JPanel {
    public RetroPanel() {
        setBackground(RetroTheme.BG);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(new Color(255, 255, 255, 14));
        for (int y = 0; y < getHeight(); y += 3) {
            g2.fillRect(0, y, getWidth(), 1);
        }
        g2.dispose();
    }
}

