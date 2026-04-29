package gamebox.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GameManager {
    public static final String MENU = "menu";

    private final ScreenManager screens;
    private final MoneyManager money;
    private final List<Game> games = new ArrayList<>();
    private Game active;

    public GameManager(ScreenManager screens, MoneyManager money) {
        this.screens = screens;
        this.money = money;
    }

    public void register(Game g) {
        games.add(g);
        screens.register(g.getId(), g.getView());
    }

    public List<Game> getGames() {
        return Collections.unmodifiableList(games);
    }

    public MoneyManager money() {
        return money;
    }

    public void launch(Game g) {
        if (active != null) active.stop();
        active = g;
        g.start();
        screens.show(g.getId());
    }

    public void returnToMenu() {
        if (active != null) {
            active.stop();
            active = null;
        }
        screens.show(MENU);
    }
}

