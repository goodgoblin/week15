package gamebox.games.chess.model;

import java.util.ArrayList;
import java.util.List;

public final class MoveGenerator {
    private static final int[][] KNIGHT_FR = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
    private static final int[][] KING_FR   = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
    private static final int[][] BISHOP_FR = {{-1,-1},{-1,1},{1,-1},{1,1}};
    private static final int[][] ROOK_FR   = {{-1,0},{1,0},{0,-1},{0,1}};

    public List<Move> legalMoves(Board board) {
        List<Move> pseudo = new ArrayList<>();
        Side us = board.toMove();
        for (int s = 0; s < 64; s++) {
            Piece p = board.pieceAt(s);
            if (p == null || p.side() != us) continue;
            switch (p.type()) {
                case PAWN:   pawnMoves(board, s, us, pseudo); break;
                case KNIGHT: stepMoves(board, s, us, KNIGHT_FR, pseudo); break;
                case BISHOP: rayMoves(board, s, us, BISHOP_FR, pseudo); break;
                case ROOK:   rayMoves(board, s, us, ROOK_FR, pseudo); break;
                case QUEEN:  rayMoves(board, s, us, BISHOP_FR, pseudo);
                             rayMoves(board, s, us, ROOK_FR, pseudo); break;
                case KING:   stepMoves(board, s, us, KING_FR, pseudo);
                             castlingMoves(board, s, us, pseudo); break;
            }
        }
        List<Move> legal = new ArrayList<>(pseudo.size());
        for (Move m : pseudo) {
            board.apply(m);
            if (!board.isSquareAttacked(board.kingSquare(us), us.opposite())) legal.add(m);
            board.undo();
        }
        return legal;
    }

    private void stepMoves(Board b, int from, Side us, int[][] offs, List<Move> out) {
        int ff = Square.file(from), fr = Square.rank(from);
        for (int[] o : offs) {
            int tf = ff + o[0], tr = fr + o[1];
            if (!Square.inBounds(tf, tr)) continue;
            int to = Square.of(tf, tr);
            Piece dest = b.pieceAt(to);
            if (dest == null || dest.side() != us) out.add(new Move(from, to));
        }
    }

    private void rayMoves(Board b, int from, Side us, int[][] dirs, List<Move> out) {
        int ff = Square.file(from), fr = Square.rank(from);
        for (int[] d : dirs) {
            int tf = ff + d[0], tr = fr + d[1];
            while (Square.inBounds(tf, tr)) {
                int to = Square.of(tf, tr);
                Piece dest = b.pieceAt(to);
                if (dest == null) {
                    out.add(new Move(from, to));
                } else {
                    if (dest.side() != us) out.add(new Move(from, to));
                    break;
                }
                tf += d[0]; tr += d[1];
            }
        }
    }

    private void pawnMoves(Board b, int from, Side us, List<Move> out) {
        int dir = us == Side.WHITE ? 1 : -1;
        int startRank = us == Side.WHITE ? 1 : 6;
        int promoRank = us == Side.WHITE ? 7 : 0;
        int ff = Square.file(from), fr = Square.rank(from);
        int tr = fr + dir;
        if (Square.inBounds(ff, tr) && b.pieceAt(Square.of(ff, tr)) == null) {
            int to = Square.of(ff, tr);
            if (tr == promoRank) addPromotions(from, to, out);
            else                 out.add(new Move(from, to));
            int tr2 = fr + 2 * dir;
            if (fr == startRank && b.pieceAt(Square.of(ff, tr2)) == null) {
                out.add(new Move(from, Square.of(ff, tr2), Move.Special.DOUBLE_PUSH, null));
            }
        }
        for (int df : new int[]{-1, 1}) {
            int cf = ff + df;
            if (!Square.inBounds(cf, tr)) continue;
            int to = Square.of(cf, tr);
            Piece dest = b.pieceAt(to);
            if (dest != null && dest.side() != us) {
                if (tr == promoRank) addPromotions(from, to, out);
                else                 out.add(new Move(from, to));
            } else if (dest == null && to == b.enPassant()) {
                out.add(new Move(from, to, Move.Special.EN_PASSANT, null));
            }
        }
    }

    private void addPromotions(int from, int to, List<Move> out) {
        out.add(new Move(from, to, Move.Special.PROMOTION, PieceType.QUEEN));
        out.add(new Move(from, to, Move.Special.PROMOTION, PieceType.ROOK));
        out.add(new Move(from, to, Move.Special.PROMOTION, PieceType.BISHOP));
        out.add(new Move(from, to, Move.Special.PROMOTION, PieceType.KNIGHT));
    }

    private void castlingMoves(Board b, int from, Side us, List<Move> out) {
        int r = us == Side.WHITE ? 0 : 7;
        if (from != Square.of(4, r)) return;
        if (b.isSquareAttacked(from, us.opposite())) return;
        boolean kSide = us == Side.WHITE ? b.castling().whiteKing  : b.castling().blackKing;
        boolean qSide = us == Side.WHITE ? b.castling().whiteQueen : b.castling().blackQueen;
        if (kSide
                && b.pieceAt(Square.of(5, r)) == null
                && b.pieceAt(Square.of(6, r)) == null
                && !b.isSquareAttacked(Square.of(5, r), us.opposite())
                && !b.isSquareAttacked(Square.of(6, r), us.opposite())) {
            out.add(new Move(from, Square.of(6, r), Move.Special.CASTLE_KING, null));
        }
        if (qSide
                && b.pieceAt(Square.of(1, r)) == null
                && b.pieceAt(Square.of(2, r)) == null
                && b.pieceAt(Square.of(3, r)) == null
                && !b.isSquareAttacked(Square.of(3, r), us.opposite())
                && !b.isSquareAttacked(Square.of(2, r), us.opposite())) {
            out.add(new Move(from, Square.of(2, r), Move.Special.CASTLE_QUEEN, null));
        }
    }

    public GameResult evaluate(Board board) {
        List<Move> moves = legalMoves(board);
        if (moves.isEmpty()) {
            if (board.inCheck(board.toMove())) {
                return board.toMove() == Side.WHITE
                        ? GameResult.BLACK_WIN_CHECKMATE : GameResult.WHITE_WIN_CHECKMATE;
            }
            return GameResult.DRAW_STALEMATE;
        }
        if (board.halfmoveClock() >= 100) return GameResult.DRAW_FIFTY_MOVE;
        if (insufficientMaterial(board)) return GameResult.DRAW_INSUFFICIENT;
        return GameResult.ONGOING;
    }

    private boolean insufficientMaterial(Board b) {
        int minors = 0;
        for (int s = 0; s < 64; s++) {
            Piece p = b.pieceAt(s);
            if (p == null) continue;
            switch (p.type()) {
                case PAWN: case ROOK: case QUEEN: return false;
                case BISHOP: case KNIGHT: minors++; break;
                default: break;
            }
        }
        return minors <= 1;
    }
}

