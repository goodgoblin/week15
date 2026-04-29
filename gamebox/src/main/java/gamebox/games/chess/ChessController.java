package gamebox.games.chess;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import gamebox.core.GameManager;
import gamebox.core.InsufficientFundsException;
import gamebox.core.MoneyManager;
import gamebox.games.chess.ai.ChessAi;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.model.Fen;
import gamebox.games.chess.model.GameResult;
import gamebox.games.chess.model.Move;
import gamebox.games.chess.model.MoveGenerator;
import gamebox.games.chess.model.PieceType;
import gamebox.games.chess.model.Side;
import gamebox.games.chess.view.BoardPanel;
import gamebox.games.chess.view.ChessControlPanel;

public class ChessController implements ChessControlPanel.Listener, BoardPanel.SquareListener {
    private static final long INITIAL_MS = 3 * 60 * 1000L;
    private static final int  TICK_MS    = 100;
    private static final Side PLAYER     = Side.WHITE;

    private final Board board;
    private final MoveGenerator gen = new MoveGenerator();
    private final MoneyManager money;
    private final ChessPanel view;
    private final GameManager gm;
    private final ChessAi ai;

    private final Timer ticker;
    private long whiteMs = INITIAL_MS;
    private long blackMs = INITIAL_MS;
    private long lastTickNanos;

    private int bet = 0;
    private int selected = -1;
    private List<Move> selectionMoves = new ArrayList<>();
    private boolean active = false;
    private boolean aiThinking = false;

    public ChessController(Board board, MoneyManager money, ChessPanel view,
                           GameManager gm, ChessAi ai) {
        this.board = board;
        this.money = money;
        this.view = view;
        this.gm = gm;
        this.ai = ai;
        this.ticker = new Timer(TICK_MS, e -> tick());
    }

    public void resetForBetting() {
        ticker.stop();
        Fen.setup(board, Fen.START);
        whiteMs = INITIAL_MS;
        blackMs = INITIAL_MS;
        bet = 0;
        active = false;
        aiThinking = false;
        clearSelection();
        view.hud().setBet(0);
        view.hud().setWhiteMillis(whiteMs);
        view.hud().setBlackMillis(blackMs);
        view.hud().setMessage("PLACE YOUR BET");
        view.controls().setMode(ChessControlPanel.Mode.BETTING);
        view.board().setInputEnabled(false);
        view.board().repaint();
    }

    public void shutdown() {
        ticker.stop();
    }

    @Override
    public void onStart(int wager) {
        if (active) return;
        if (!money.canAfford(wager)) {
            view.hud().setMessage("NOT ENOUGH CREDITS");
            return;
        }
        try {
            money.bet(wager);
        } catch (InsufficientFundsException ex) {
            view.hud().setMessage("NOT ENOUGH CREDITS");
            return;
        }
        Fen.setup(board, Fen.START);
        whiteMs = INITIAL_MS;
        blackMs = INITIAL_MS;
        bet = wager;
        active = true;
        view.hud().setBet(bet);
        view.hud().setWhiteMillis(whiteMs);
        view.hud().setBlackMillis(blackMs);
        view.hud().setMessage("YOUR MOVE");
        view.controls().setMode(ChessControlPanel.Mode.PLAYING);
        view.board().setInputEnabled(true);
        view.board().repaint();
        lastTickNanos = System.nanoTime();
        ticker.start();
    }

    @Override
    public void onResign() {
        if (!active) return;
        endGame(GameResult.BLACK_WIN_RESIGN, "YOU RESIGNED");
    }

    @Override
    public void onBack() {
        if (active) {
            endGame(GameResult.BLACK_WIN_RESIGN, "YOU RESIGNED");
        }
        gm.returnToMenu();
    }

    @Override
    public void onSquareClicked(int sq) {
        if (!active || aiThinking || board.toMove() != PLAYER) return;
        if (selected < 0) {
            List<Move> moves = movesFrom(sq);
            if (moves.isEmpty()) return;
            selected = sq;
            selectionMoves = moves;
            view.board().setSelection(sq, moves);
            return;
        }
        if (sq == selected) {
            clearSelection();
            return;
        }
        Move chosen = pickMoveTo(sq);
        if (chosen == null) {
            List<Move> moves = movesFrom(sq);
            if (!moves.isEmpty()) {
                selected = sq;
                selectionMoves = moves;
                view.board().setSelection(sq, moves);
            } else {
                clearSelection();
            }
            return;
        }
        playMove(chosen);
    }

    private Move pickMoveTo(int sq) {
        Move queenPromo = null;
        Move plain = null;
        for (Move m : selectionMoves) {
            if (m.to() != sq) continue;
            if (m.special() == Move.Special.PROMOTION) {
                if (m.promotion() == PieceType.QUEEN) queenPromo = m;
            } else {
                plain = m;
            }
        }
        return queenPromo != null ? queenPromo : plain;
    }

    private void clearSelection() {
        selected = -1;
        selectionMoves = new ArrayList<>();
        view.board().clearSelection();
    }

    private void playMove(Move m) {
        board.apply(m);
        clearSelection();
        view.board().repaint();
        GameResult result = gen.evaluate(board);
        if (result.isOver()) {
            settleResult(result);
            return;
        }
        if (board.toMove() == PLAYER) {
            view.hud().setMessage("YOUR MOVE");
        } else {
            view.hud().setMessage("CLAUDE THINKING...");
            view.board().setInputEnabled(false);
            startAiMove();
        }
    }

    private void startAiMove() {
        aiThinking = true;
        final List<Move> legal = gen.legalMoves(board);
        SwingWorker<Move, Void> worker = new SwingWorker<>() {
            @Override protected Move doInBackground() {
                return ai.chooseMove(board, legal);
            }
            @Override protected void done() {
                aiThinking = false;
                if (!active) return;
                try {
                    Move m = get();
                    if (m == null) {
                        endGame(GameResult.WHITE_WIN_CHECKMATE, "AI HAS NO MOVES");
                        return;
                    }
                    board.apply(m);
                    view.board().repaint();
                    GameResult result = gen.evaluate(board);
                    if (result.isOver()) {
                        settleResult(result);
                    } else {
                        view.hud().setMessage("YOUR MOVE");
                        view.board().setInputEnabled(true);
                    }
                } catch (Exception ex) {
                    endGame(GameResult.BLACK_WIN_RESIGN, "AI ERROR");
                }
            }
        };
        worker.execute();
    }

    private void tick() {
        long now = System.nanoTime();
        long deltaMs = (now - lastTickNanos) / 1_000_000L;
        lastTickNanos = now;
        if (!active) return;
        if (board.toMove() == Side.WHITE) {
            whiteMs -= deltaMs;
            view.hud().setWhiteMillis(whiteMs);
            if (whiteMs <= 0) {
                whiteMs = 0;
                view.hud().setWhiteMillis(0);
                endGame(GameResult.BLACK_WIN_TIMEOUT, "FLAG FELL - YOU LOSE");
                return;
            }
        } else {
            blackMs -= deltaMs;
            view.hud().setBlackMillis(blackMs);
            if (blackMs <= 0) {
                blackMs = 0;
                view.hud().setBlackMillis(0);
                endGame(GameResult.WHITE_WIN_TIMEOUT, "AI FLAGGED - YOU WIN");
                return;
            }
        }
    }

    private void settleResult(GameResult result) {
        String msg;
        switch (result) {
            case WHITE_WIN_CHECKMATE: msg = "CHECKMATE - YOU WIN"; break;
            case BLACK_WIN_CHECKMATE: msg = "CHECKMATE - YOU LOSE"; break;
            case DRAW_STALEMATE:      msg = "STALEMATE";            break;
            case DRAW_FIFTY_MOVE:     msg = "DRAW (50-MOVE)";       break;
            case DRAW_INSUFFICIENT:   msg = "DRAW (MATERIAL)";      break;
            default:                  msg = result.name();          break;
        }
        endGame(result, msg);
    }

    private void endGame(GameResult result, String message) {
        if (!active) return;
        active = false;
        ticker.stop();
        Side winner = result.winner();
        int award;
        if (winner == null) {
            award = bet;
        } else if (winner == PLAYER) {
            award = bet * 2;
        } else {
            award = 0;
        }
        if (award > 0) money.award(award);
        view.hud().setBet(0);
        view.hud().setMessage(message);
        view.controls().setMode(ChessControlPanel.Mode.BETTING);
        view.board().setInputEnabled(false);
        clearSelection();
        view.board().repaint();
    }

    private List<Move> movesFrom(int sq) {
        List<Move> out = new ArrayList<>();
        for (Move m : gen.legalMoves(board)) if (m.from() == sq) out.add(m);
        return out;
    }
}
