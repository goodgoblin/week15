package gamebox.games.blackjack;

import javax.swing.JPanel;
import gamebox.core.Game;
import gamebox.core.GameManager;
import gamebox.core.MoneyManager;
import gamebox.games.blackjack.model.BlackjackRound;
import gamebox.games.blackjack.model.DealerStrategy;
import gamebox.games.blackjack.model.Deck;
import gamebox.games.blackjack.view.ControlPanel;
import gamebox.games.blackjack.view.HudPanel;
import gamebox.games.blackjack.view.TablePanel;

public class BlackjackGame implements Game {
    private final BlackjackPanel panel;
    private final BlackjackRound round;

    public BlackjackGame(MoneyManager money, GameManager gm) {
        Deck deck = new Deck(6);
        deck.shuffle();
        this.round = new BlackjackRound(deck, DealerStrategy.standOn17());

        HudPanel hud = new HudPanel(money);
        money.addListener(hud);
        TablePanel table = new TablePanel(round);
        ControlPanel controls = new ControlPanel();
        this.panel = new BlackjackPanel(hud, table, controls);

        BlackjackController controller = new BlackjackController(round, money, panel, gm);
        controls.setListener(controller);
    }

    @Override
    public String getId() {
        return "blackjack";
    }

    @Override
    public String getTitle() {
        return "BLACKJACK";
    }

    @Override
    public JPanel getView() {
        return panel;
    }

    @Override
    public void start() {
        round.reset();
        panel.hud().setBet(0);
        panel.hud().setMessage("PLACE YOUR BET");
        panel.table().setMessage("");
        panel.controls().setMode(ControlPanel.Mode.BETTING);
        panel.table().repaint();
    }

    @Override
    public void stop() {
    }
}

