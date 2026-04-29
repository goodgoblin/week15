package gamebox.games.chess.model;

public final class Fen {
    public static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private Fen() {}

    public static void setup(Board board, String fen) {
        for (int i = 0; i < 64; i++) board.setPieceAt(i, null);
        String[] parts = fen.trim().split("\\s+");
        if (parts.length < 4) throw new IllegalArgumentException("bad fen: " + fen);

        String[] ranks = parts[0].split("/");
        if (ranks.length != 8) throw new IllegalArgumentException("bad fen ranks: " + parts[0]);
        for (int r = 0; r < 8; r++) {
            String row = ranks[7 - r];
            int file = 0;
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if (Character.isDigit(c)) {
                    file += c - '0';
                } else {
                    board.setPieceAt(Square.of(file, r), Piece.fromFenChar(c));
                    file++;
                }
            }
        }
        board.setToMove(parts[1].equals("w") ? Side.WHITE : Side.BLACK);
        String c = parts[2];
        board.castling().whiteKing  = c.indexOf('K') >= 0;
        board.castling().whiteQueen = c.indexOf('Q') >= 0;
        board.castling().blackKing  = c.indexOf('k') >= 0;
        board.castling().blackQueen = c.indexOf('q') >= 0;
        board.setEnPassant(parts[3].equals("-") ? -1 : Square.parse(parts[3]));
        board.setHalfmoveClock(parts.length > 4 ? Integer.parseInt(parts[4]) : 0);
        board.setFullmoveNumber(parts.length > 5 ? Integer.parseInt(parts[5]) : 1);
    }

    public static String toFen(Board board) {
        StringBuilder sb = new StringBuilder();
        for (int r = 7; r >= 0; r--) {
            int empty = 0;
            for (int f = 0; f < 8; f++) {
                Piece p = board.pieceAt(Square.of(f, r));
                if (p == null) {
                    empty++;
                } else {
                    if (empty > 0) { sb.append(empty); empty = 0; }
                    sb.append(p.fenChar());
                }
            }
            if (empty > 0) sb.append(empty);
            if (r > 0) sb.append('/');
        }
        sb.append(' ').append(board.toMove() == Side.WHITE ? 'w' : 'b');
        sb.append(' ');
        StringBuilder cs = new StringBuilder();
        if (board.castling().whiteKing)  cs.append('K');
        if (board.castling().whiteQueen) cs.append('Q');
        if (board.castling().blackKing)  cs.append('k');
        if (board.castling().blackQueen) cs.append('q');
        sb.append(cs.length() == 0 ? "-" : cs.toString());
        sb.append(' ').append(board.enPassant() < 0 ? "-" : Square.name(board.enPassant()));
        sb.append(' ').append(board.halfmoveClock());
        sb.append(' ').append(board.fullmoveNumber());
        return sb.toString();
    }
}

