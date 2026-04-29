package gamebox.games.chess.ai;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.model.Fen;
import gamebox.games.chess.model.Move;

public final class AnthropicChessAi implements ChessAi {
    private static final String DEFAULT_MODEL = "claude-haiku-4-5";
    private static final Pattern UCI = Pattern.compile("[a-h][1-8][a-h][1-8][qrbn]?");

    private final AnthropicClient client;
    private final ChessAi fallback = new RandomChessAi();
    private final String model;

    public AnthropicChessAi(String apiKey) {
        this(apiKey, DEFAULT_MODEL);
    }

    public AnthropicChessAi(String apiKey, String model) {
        this.model = model;
        this.client = new AnthropicClient(apiKey, model);
    }

    @Override
    public Move chooseMove(Board board, List<Move> legal) {
        if (legal.isEmpty()) return null;
        try {
            String fen = Fen.toFen(board);
            StringBuilder list = new StringBuilder();
            for (int i = 0; i < legal.size(); i++) {
                if (i > 0) list.append(' ');
                list.append(legal.get(i).uci());
            }
            String system =
                    "You are a strong chess engine playing a blitz game. "
                  + "Reply with exactly one move in UCI notation chosen from the LEGAL_MOVES list. "
                  + "Output only the move, nothing else.";
            String user =
                    "FEN: " + fen + "\n"
                  + "SIDE_TO_MOVE: " + board.toMove() + "\n"
                  + "LEGAL_MOVES: " + list + "\n"
                  + "Your move:";
            String reply = client.complete(system, user, 16);
            Move picked = matchLegal(reply, legal);
            if (picked != null) return picked;
        } catch (Exception ignored) {
        }
        return fallback.chooseMove(board, legal);
    }

    static Move matchLegal(String reply, List<Move> legal) {
        if (reply == null) return null;
        Matcher m = UCI.matcher(reply.toLowerCase());
        while (m.find()) {
            String token = m.group();
            for (Move mv : legal) {
                if (mv.uci().equals(token)) return mv;
            }
        }
        return null;
    }

    @Override
    public String name() {
        return "CLAUDE " + model;
    }
}

