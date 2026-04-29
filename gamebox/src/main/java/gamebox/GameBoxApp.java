package gamebox;

import javax.swing.SwingUtilities;
import gamebox.core.GameManager;
import gamebox.core.MoneyManager;
import gamebox.core.ScreenManager;
import gamebox.games.blackjack.BlackjackGame;
import gamebox.games.chess.ChessGame;
import gamebox.ui.MainMenuPanel;

public final class GameBoxApp {
    private GameBoxApp() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameBoxApp::launch);
    }

    private static void launch() {
        ScreenManager screens = new ScreenManager("GAMEBOX", 820, 640);
        MoneyManager money = new MoneyManager(500);
        GameManager gm = new GameManager(screens, money);

        gm.register(new BlackjackGame(money, gm));
        gm.register(new ChessGame(money, gm));

        MainMenuPanel menu = new MainMenuPanel(gm);
        screens.register(GameManager.MENU, menu);
        screens.show(GameManager.MENU);
        screens.open();
    }
}

