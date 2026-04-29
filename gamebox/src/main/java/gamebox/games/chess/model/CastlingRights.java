package gamebox.games.chess.model;

public final class CastlingRights {
    public boolean whiteKing;
    public boolean whiteQueen;
    public boolean blackKing;
    public boolean blackQueen;

    public CastlingRights() {
        this(true, true, true, true);
    }

    public CastlingRights(boolean wk, boolean wq, boolean bk, boolean bq) {
        this.whiteKing = wk;
        this.whiteQueen = wq;
        this.blackKing = bk;
        this.blackQueen = bq;
    }

    public CastlingRights copy() {
        return new CastlingRights(whiteKing, whiteQueen, blackKing, blackQueen);
    }
}

