package gamebox.games.chess.model;

public enum GameResult {
    ONGOING,
    WHITE_WIN_CHECKMATE,
    BLACK_WIN_CHECKMATE,
    WHITE_WIN_TIMEOUT,
    BLACK_WIN_TIMEOUT,
    WHITE_WIN_RESIGN,
    BLACK_WIN_RESIGN,
    DRAW_STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT;

    public boolean isOver() {
        return this != ONGOING;
    }

    public Side winner() {
        switch (this) {
            case WHITE_WIN_CHECKMATE:
            case WHITE_WIN_TIMEOUT:
            case WHITE_WIN_RESIGN:
                return Side.WHITE;
            case BLACK_WIN_CHECKMATE:
            case BLACK_WIN_TIMEOUT:
            case BLACK_WIN_RESIGN:
                return Side.BLACK;
            default:
                return null;
        }
    }
}

