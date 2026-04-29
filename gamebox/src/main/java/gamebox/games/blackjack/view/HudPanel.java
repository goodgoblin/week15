package gamebox.games.blackjack.view;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import gamebox.core.MoneyListener;
import gamebox.core.MoneyManager;
import gamebox.ui.RetroPanel;
import gamebox.ui.RetroTheme;

public class HudPanel extends RetroPanel implements MoneyListener {
    private final JLabel balLabel = new JLabel();
    private final JLabel betLabel = new JLabel();
    private final JLabel msgLabel = new JLabel();

    public HudPanel(MoneyManager money) {
        setLayout(new GridLayout(1, 3, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        for (JLabel l : new JLabel[]{balLabel, betLabel, msgLabel}) {
            l.setFont(RetroTheme.HEADING);
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        balLabel.setForeground(RetroTheme.NEON_YELLOW);
        betLabel.setForeground(RetroTheme.NEON_CYAN);
        msgLabel.setForeground(RetroTheme.NEON_MAGENTA);
        balLabel.setText("CREDITS: " + money.getBalance());
        betLabel.setText("BET: 0");
        msgLabel.setText("PLACE YOUR BET");
        add(balLabel);
        add(betLabel);
        add(msgLabel);
    }

    public void setBet(int bet) {
        betLabel.setText("BET: " + bet);
    }

    public void setMessage(String msg) {
        msgLabel.setText(msg);
    }

    @Override
    public void onBalanceChanged(int newBalance) {
        balLabel.setText("CREDITS: " + newBalance);
    }
}

