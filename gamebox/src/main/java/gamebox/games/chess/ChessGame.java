package gamebox.games.chess;

import javax.swing.JPanel;
import gamebox.core.Game;
import gamebox.core.GameManager;
import gamebox.core.MoneyManager;
import gamebox.games.chess.ai.AnthropicChessAi;
import gamebox.games.chess.ai.ApiKeyLoader;
import gamebox.games.chess.ai.ChessAi;
import gamebox.games.chess.ai.RandomChessAi;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.view.BoardPanel;
import gamebox.games.chess.view.ChessControlPanel;
import gamebox.games.chess.view.ChessHudPanel;

public class ChessGame implements Game {
    private final ChessPanel panel;
    private final ChessController controller;

    public ChessGame(MoneyManager money, GameManager gm) {
        Board board = new Board();
        ChessAi ai = buildAi();

        ChessHudPanel hud = new ChessHudPanel(money);
        money.addListener(hud);
        BoardPanel boardPanel = new BoardPanel(board);
        ChessControlPanel controls = new ChessControlPanel();
        this.panel = new ChessPanel(hud, boardPanel, controls);

        this.controller = new ChessController(board, money, panel, gm, ai);
        controls.setListener(controller);
        boardPanel.setListener(controller);
    }

    private static ChessAi buildAi() {
        String key = ApiKeyLoader.loadAnthropicKey();
        if (key == null) return new RandomChessAi();
        return new AnthropicChessAi(key);
    }

    @Override
    public String getId() {
        return "chess";
    }

    @Override
    public String getTitle() {
        return "CHESS (BLITZ)";
    }

    @Override
    public JPanel getView() {
        return panel;
    }

    @Override
    public void start() {
        controller.resetForBetting();
    }

    @Override
    public void stop() {
        controller.shutdown();
    }
}

