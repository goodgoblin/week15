package gamebox.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import gamebox.core.Game;
import gamebox.core.GameManager;
import gamebox.core.MoneyListener;

public class MainMenuPanel extends RetroPanel implements MoneyListener {
    private final JLabel balanceLabel;

    public MainMenuPanel(GameManager gm) {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("G A M E B O X", SwingConstants.CENTER);
        title.setFont(RetroTheme.TITLE);
        title.setForeground(RetroTheme.NEON_MAGENTA);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        for (Game g : gm.getGames()) {
            RetroButton b = new RetroButton(g.getTitle(), RetroTheme.NEON_CYAN);
            b.setPreferredSize(new Dimension(220, 120));
            b.addActionListener(e -> gm.launch(g));
            grid.add(b);
        }
        if (gm.getGames().isEmpty()) {
            JLabel empty = new JLabel("NO GAMES INSTALLED", SwingConstants.CENTER);
            empty.setFont(RetroTheme.HEADING);
            empty.setForeground(RetroTheme.FG);
            grid.add(empty);
        }
        JPanel gridWrap = new JPanel(new java.awt.GridBagLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(grid);
        add(gridWrap, BorderLayout.CENTER);

        balanceLabel = new JLabel("CREDITS: " + gm.money().getBalance(), SwingConstants.CENTER);
        balanceLabel.setFont(RetroTheme.HEADING);
        balanceLabel.setForeground(RetroTheme.NEON_YELLOW);
        add(balanceLabel, BorderLayout.SOUTH);
        gm.money().addListener(this);
    }

    @Override
    public void onBalanceChanged(int newBalance) {
        balanceLabel.setText("CREDITS: " + newBalance);
    }
}

