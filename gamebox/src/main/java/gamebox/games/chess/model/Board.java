package gamebox.games.chess.model;

import java.util.ArrayDeque;
import java.util.Deque;

public final class Board {
    private static final int[] KNIGHT_OFFS = {-17, -15, -10, -6, 6, 10, 15, 17};
    private static final int[][] KNIGHT_FR = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
    private static final int[][] KING_FR   = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
    private static final int[][] BISHOP_FR = {{-1,-1},{-1,1},{1,-1},{1,1}};
    private static final int[][] ROOK_FR   = {{-1,0},{1,0},{0,-1},{0,1}};

    private final Piece[] sq = new Piece[64];
    private Side toMove = Side.WHITE;
    private CastlingRights castling = new CastlingRights();
    private int enPassant = -1;
    private int halfmoveClock = 0;
    private int fullmoveNumber = 1;
    private final Deque<Undo> history = new ArrayDeque<>();

    private static final class Undo {
        final Move move;
        final Piece captured;
        final int capturedSq;
        final CastlingRights castling;
        final int enPassant;
        final int halfmove;
        final int fullmove;
        final Side toMove;
        Undo(Move m, Piece cap, int capSq, CastlingRights cr, int ep, int hm, int fm, Side st) {
            this.move = m; this.captured = cap; this.capturedSq = capSq;
            this.castling = cr; this.enPassant = ep; this.halfmove = hm;
            this.fullmove = fm; this.toMove = st;
        }
    }

    public Piece pieceAt(int s)        { return sq[s]; }
    public void setPieceAt(int s, Piece p) { sq[s] = p; }
    public Side toMove()               { return toMove; }
    public void setToMove(Side s)      { toMove = s; }
    public CastlingRights castling()   { return castling; }
    public int enPassant()             { return enPassant; }
    public void setEnPassant(int e)    { enPassant = e; }
    public int halfmoveClock()         { return halfmoveClock; }
    public void setHalfmoveClock(int h){ halfmoveClock = h; }
    public int fullmoveNumber()        { return fullmoveNumber; }
    public void setFullmoveNumber(int f){ fullmoveNumber = f; }

    public int kingSquare(Side side) {
        for (int i = 0; i < 64; i++) {
            Piece p = sq[i];
            if (p != null && p.type() == PieceType.KING && p.side() == side) return i;
        }
        return -1;
    }

    public boolean inCheck(Side side) {
        int k = kingSquare(side);
        return k >= 0 && isSquareAttacked(k, side.opposite());
    }

    public boolean isSquareAttacked(int target, Side attacker) {
        int tf = Square.file(target), tr = Square.rank(target);
        int pawnDir = attacker == Side.WHITE ? 1 : -1;
        for (int df : new int[]{-1, 1}) {
            int f = tf - df, r = tr - pawnDir;
            if (Square.inBounds(f, r)) {
                Piece p = sq[Square.of(f, r)];
                if (p != null && p.side() == attacker && p.type() == PieceType.PAWN) return true;
            }
        }
        for (int[] o : KNIGHT_FR) {
            int f = tf + o[0], r = tr + o[1];
            if (Square.inBounds(f, r)) {
                Piece p = sq[Square.of(f, r)];
                if (p != null && p.side() == attacker && p.type() == PieceType.KNIGHT) return true;
            }
        }
        for (int[] o : KING_FR) {
            int f = tf + o[0], r = tr + o[1];
            if (Square.inBounds(f, r)) {
                Piece p = sq[Square.of(f, r)];
                if (p != null && p.side() == attacker && p.type() == PieceType.KING) return true;
            }
        }
        if (raySearch(tf, tr, BISHOP_FR, attacker, PieceType.BISHOP, PieceType.QUEEN)) return true;
        if (raySearch(tf, tr, ROOK_FR,   attacker, PieceType.ROOK,   PieceType.QUEEN)) return true;
        return false;
    }

    private boolean raySearch(int tf, int tr, int[][] dirs, Side attacker, PieceType a, PieceType b) {
        for (int[] d : dirs) {
            int f = tf + d[0], r = tr + d[1];
            while (Square.inBounds(f, r)) {
                Piece p = sq[Square.of(f, r)];
                if (p != null) {
                    if (p.side() == attacker && (p.type() == a || p.type() == b)) return true;
                    break;
                }
                f += d[0]; r += d[1];
            }
        }
        return false;
    }

    public void apply(Move m) {
        Piece moving = sq[m.from()];
        Piece captured = null;
        int capSq = m.to();
        if (m.special() == Move.Special.EN_PASSANT) {
            capSq = m.to() + (moving.side() == Side.WHITE ? -8 : 8);
            captured = sq[capSq];
            sq[capSq] = null;
        } else if (sq[m.to()] != null) {
            captured = sq[m.to()];
        }
        history.push(new Undo(m, captured, capSq, castling.copy(), enPassant,
                halfmoveClock, fullmoveNumber, toMove));

        sq[m.to()] = moving;
        sq[m.from()] = null;
        if (m.special() == Move.Special.PROMOTION) {
            sq[m.to()] = new Piece(m.promotion(), moving.side());
        }
        if (m.special() == Move.Special.CASTLE_KING) {
            int r = Square.rank(m.from());
            sq[Square.of(5, r)] = sq[Square.of(7, r)];
            sq[Square.of(7, r)] = null;
        } else if (m.special() == Move.Special.CASTLE_QUEEN) {
            int r = Square.rank(m.from());
            sq[Square.of(3, r)] = sq[Square.of(0, r)];
            sq[Square.of(0, r)] = null;
        }
        updateCastlingRights(moving, m, captured);
        enPassant = (m.special() == Move.Special.DOUBLE_PUSH)
                ? m.from() + (moving.side() == Side.WHITE ? 8 : -8) : -1;
        if (moving.type() == PieceType.PAWN || captured != null) halfmoveClock = 0;
        else halfmoveClock++;
        if (toMove == Side.BLACK) fullmoveNumber++;
        toMove = toMove.opposite();
    }

    public void undo() {
        Undo u = history.pop();
        Move m = u.move;
        Piece moving = sq[m.to()];
        if (m.special() == Move.Special.PROMOTION) {
            moving = new Piece(PieceType.PAWN, u.toMove);
        }
        sq[m.from()] = moving;
        sq[m.to()] = null;
        if (u.captured != null) sq[u.capturedSq] = u.captured;
        if (m.special() == Move.Special.CASTLE_KING) {
            int r = Square.rank(m.from());
            sq[Square.of(7, r)] = sq[Square.of(5, r)];
            sq[Square.of(5, r)] = null;
        } else if (m.special() == Move.Special.CASTLE_QUEEN) {
            int r = Square.rank(m.from());
            sq[Square.of(0, r)] = sq[Square.of(3, r)];
            sq[Square.of(3, r)] = null;
        }
        castling = u.castling;
        enPassant = u.enPassant;
        halfmoveClock = u.halfmove;
        fullmoveNumber = u.fullmove;
        toMove = u.toMove;
    }

    private void updateCastlingRights(Piece moving, Move m, Piece captured) {
        if (moving.type() == PieceType.KING) {
            if (moving.side() == Side.WHITE) { castling.whiteKing = false; castling.whiteQueen = false; }
            else                              { castling.blackKing = false; castling.blackQueen = false; }
        }
        clearRookRight(m.from()); clearRookRight(m.to());
    }

    private void clearRookRight(int s) {
        if (s == Square.of(0, 0)) castling.whiteQueen = false;
        if (s == Square.of(7, 0)) castling.whiteKing  = false;
        if (s == Square.of(0, 7)) castling.blackQueen = false;
        if (s == Square.of(7, 7)) castling.blackKing  = false;
    }
}

