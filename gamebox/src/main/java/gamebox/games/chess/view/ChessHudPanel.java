package gamebox.games.chess.view;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import gamebox.core.MoneyListener;
import gamebox.core.MoneyManager;
import gamebox.ui.RetroPanel;
import gamebox.ui.RetroTheme;

public class ChessHudPanel extends RetroPanel implements MoneyListener {
    private final JLabel balLabel    = new JLabel();
    private final JLabel betLabel    = new JLabel();
    private final JLabel whiteClock  = new JLabel();
    private final JLabel blackClock  = new JLabel();
    private final JLabel msgLabel    = new JLabel();

    public ChessHudPanel(MoneyManager money) {
        setLayout(new GridLayout(1, 5, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        for (JLabel l : new JLabel[]{balLabel, betLabel, whiteClock, blackClock, msgLabel}) {
            l.setFont(RetroTheme.HEADING);
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        balLabel.setForeground(RetroTheme.NEON_YELLOW);
        betLabel.setForeground(RetroTheme.NEON_CYAN);
        whiteClock.setForeground(RetroTheme.FG);
        blackClock.setForeground(RetroTheme.FG);
        msgLabel.setForeground(RetroTheme.NEON_MAGENTA);
        balLabel.setText("CREDITS: " + money.getBalance());
        betLabel.setText("BET: 0");
        whiteClock.setText("W 3:00");
        blackClock.setText("B 3:00");
        msgLabel.setText("PLACE YOUR BET");
        add(balLabel);
        add(betLabel);
        add(whiteClock);
        add(blackClock);
        add(msgLabel);
    }

    public void setBet(int bet)            { betLabel.setText("BET: " + bet); }
    public void setMessage(String msg)     { msgLabel.setText(msg); }

    public void setWhiteMillis(long ms) {
        whiteClock.setText("W " + formatClock(ms));
    }

    public void setBlackMillis(long ms) {
        blackClock.setText("B " + formatClock(ms));
    }

    private static String formatClock(long ms) {
        if (ms < 0) ms = 0;
        long total = ms / 1000;
        long m = total / 60;
        long s = total % 60;
        return String.format("%d:%02d", m, s);
    }

    @Override
    public void onBalanceChanged(int newBalance) {
        balLabel.setText("CREDITS: " + newBalance);
    }
}

