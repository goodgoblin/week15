package gamebox.games.chess.ai;

import java.util.List;
import java.util.Random;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.model.Move;

public final class RandomChessAi implements ChessAi {
    private final Random rng = new Random();

    @Override
    public Move chooseMove(Board board, List<Move> legal) {
        if (legal.isEmpty()) return null;
        return legal.get(rng.nextInt(legal.size()));
    }

    @Override
    public String name() {
        return "RANDOM";
    }
}

