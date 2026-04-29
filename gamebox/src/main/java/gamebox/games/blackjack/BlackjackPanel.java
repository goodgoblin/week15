package gamebox.games.blackjack;

import java.awt.BorderLayout;
import gamebox.games.blackjack.view.ControlPanel;
import gamebox.games.blackjack.view.HudPanel;
import gamebox.games.blackjack.view.TablePanel;
import gamebox.ui.RetroPanel;

public class BlackjackPanel extends RetroPanel {
    private final HudPanel hud;
    private final TablePanel table;
    private final ControlPanel controls;

    public BlackjackPanel(HudPanel hud, TablePanel table, ControlPanel controls) {
        this.hud = hud;
        this.table = table;
        this.controls = controls;
        setLayout(new BorderLayout());
        add(hud, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    public HudPanel hud()         { return hud; }
    public TablePanel table()     { return table; }
    public ControlPanel controls(){ return controls; }
}

