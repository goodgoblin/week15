package gamebox.games.blackjack;

import gamebox.core.GameManager;
import gamebox.core.InsufficientFundsException;
import gamebox.core.MoneyManager;
import gamebox.games.blackjack.model.BlackjackRound;
import gamebox.games.blackjack.model.Outcome;
import gamebox.games.blackjack.model.RoundState;
import gamebox.games.blackjack.view.ControlPanel;

public class BlackjackController implements ControlPanel.Listener {
    private final BlackjackRound round;
    private final MoneyManager money;
    private final BlackjackPanel view;
    private final GameManager gm;

    public BlackjackController(BlackjackRound round, MoneyManager money,
                               BlackjackPanel view, GameManager gm) {
        this.round = round;
        this.money = money;
        this.view = view;
        this.gm = gm;
    }

    @Override
    public void onDeal(int bet) {
        if (round.state() != RoundState.BETTING) {
            round.reset();
        }
        if (!money.canAfford(bet)) {
            view.hud().setMessage("NOT ENOUGH CREDITS");
            view.table().setMessage("");
            return;
        }
        try {
            money.bet(bet);
        } catch (InsufficientFundsException ex) {
            view.hud().setMessage("NOT ENOUGH CREDITS");
            return;
        }
        round.place(bet);
        view.hud().setBet(bet);
        view.table().setMessage("");

        if (round.state() == RoundState.SETTLED) {
            settle();
        } else {
            view.hud().setMessage("HIT OR STAND?");
            view.controls().setMode(ControlPanel.Mode.PLAYING);
            view.table().repaint();
        }
    }

    @Override
    public void onHit() {
        if (round.state() != RoundState.PLAYER_TURN) return;
        round.hit();
        view.table().repaint();
        if (round.state() == RoundState.SETTLED) {
            settle();
        }
    }

    @Override
    public void onStand() {
        if (round.state() != RoundState.PLAYER_TURN) return;
        round.stand();
        view.table().repaint();
        settle();
    }

    @Override
    public void onBack() {
        gm.returnToMenu();
    }

    private void settle() {
        Outcome o = round.outcome();
        int bet = round.bet();
        int award;
        String msg;
        switch (o) {
            case PLAYER_BLACKJACK:
                award = bet + (bet * 3) / 2;
                msg = "BLACKJACK!";
                break;
            case PLAYER_WIN:
                award = bet * 2;
                msg = "YOU WIN!";
                break;
            case PUSH:
                award = bet;
                msg = "PUSH";
                break;
            case DEALER_WIN:
            default:
                award = 0;
                msg = "DEALER WINS";
                break;
        }
        if (award > 0) money.award(award);
        view.hud().setBet(0);
        view.hud().setMessage(msg);
        view.table().setMessage(msg);
        view.controls().setMode(ControlPanel.Mode.BETTING);
        view.table().repaint();
    }
}

