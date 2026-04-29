package gamebox.games.chess.ai;

import java.util.List;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.model.Move;

public interface ChessAi {
    Move chooseMove(Board board, List<Move> legal);

    String name();
}

