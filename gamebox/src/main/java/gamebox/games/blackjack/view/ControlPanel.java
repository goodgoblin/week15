package gamebox.games.blackjack.view;

import java.awt.FlowLayout;
import javax.swing.JLabel;
import gamebox.ui.RetroButton;
import gamebox.ui.RetroPanel;
import gamebox.ui.RetroTheme;

public class ControlPanel extends RetroPanel {
    public interface Listener {
        void onDeal(int bet);
        void onHit();
        void onStand();
        void onBack();
    }

    public enum Mode { BETTING, PLAYING, IDLE }

    private static final int BET_STEP = 25;
    private static final int BET_MIN = 25;
    private static final int BET_MAX = 1000;

    private final RetroButton dealBtn;
    private final RetroButton hitBtn;
    private final RetroButton standBtn;
    private final RetroButton betUpBtn;
    private final RetroButton betDownBtn;
    private final RetroButton backBtn;
    private final JLabel betLabel;

    private int pendingBet = BET_MIN;
    private Listener listener;

    public ControlPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 8, 12));

        betDownBtn = new RetroButton("-", RetroTheme.NEON_YELLOW);
        betUpBtn   = new RetroButton("+", RetroTheme.NEON_YELLOW);
        betLabel = new JLabel("BET: " + pendingBet);
        betLabel.setForeground(RetroTheme.NEON_YELLOW);
        betLabel.setFont(RetroTheme.HEADING);
        dealBtn  = new RetroButton("DEAL",  RetroTheme.NEON_CYAN);
        hitBtn   = new RetroButton("HIT",   RetroTheme.NEON_MAGENTA);
        standBtn = new RetroButton("STAND", RetroTheme.NEON_MAGENTA);
        backBtn  = new RetroButton("MENU",  RetroTheme.FG);

        betDownBtn.addActionListener(e -> setPendingBet(pendingBet - BET_STEP));
        betUpBtn.addActionListener(e -> setPendingBet(pendingBet + BET_STEP));
        dealBtn.addActionListener(e -> { if (listener != null) listener.onDeal(pendingBet); });
        hitBtn.addActionListener(e -> { if (listener != null) listener.onHit(); });
        standBtn.addActionListener(e -> { if (listener != null) listener.onStand(); });
        backBtn.addActionListener(e -> { if (listener != null) listener.onBack(); });

        add(betDownBtn);
        add(betLabel);
        add(betUpBtn);
        add(dealBtn);
        add(hitBtn);
        add(standBtn);
        add(backBtn);

        setMode(Mode.BETTING);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public int pendingBet() {
        return pendingBet;
    }

    private void setPendingBet(int b) {
        pendingBet = Math.max(BET_MIN, Math.min(BET_MAX, b));
        betLabel.setText("BET: " + pendingBet);
    }

    public void setMode(Mode m) {
        boolean betting = m == Mode.BETTING;
        boolean playing = m == Mode.PLAYING;
        betDownBtn.setEnabled(betting);
        betUpBtn.setEnabled(betting);
        dealBtn.setEnabled(betting);
        hitBtn.setEnabled(playing);
        standBtn.setEnabled(playing);
        backBtn.setEnabled(true);
    }
}

