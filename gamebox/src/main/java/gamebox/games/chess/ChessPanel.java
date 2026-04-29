package gamebox.games.chess;

import java.awt.BorderLayout;
import gamebox.games.chess.view.BoardPanel;
import gamebox.games.chess.view.ChessControlPanel;
import gamebox.games.chess.view.ChessHudPanel;
import gamebox.ui.RetroPanel;

public class ChessPanel extends RetroPanel {
    private final ChessHudPanel hud;
    private final BoardPanel board;
    private final ChessControlPanel controls;

    public ChessPanel(ChessHudPanel hud, BoardPanel board, ChessControlPanel controls) {
        this.hud = hud;
        this.board = board;
        this.controls = controls;
        setLayout(new BorderLayout());
        add(hud, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    public ChessHudPanel hud()           { return hud; }
    public BoardPanel board()            { return board; }
    public ChessControlPanel controls()  { return controls; }
}

