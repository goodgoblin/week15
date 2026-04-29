package gamebox.games.chess.model;

import java.util.Objects;

public final class Piece {
    private final PieceType type;
    private final Side side;

    public Piece(PieceType type, Side side) {
        this.type = Objects.requireNonNull(type);
        this.side = Objects.requireNonNull(side);
    }

    public PieceType type() {
        return type;
    }

    public Side side() {
        return side;
    }

    public char fenChar() {
        char c = type.letter();
        return side == Side.WHITE ? c : Character.toLowerCase(c);
    }

    public static Piece fromFenChar(char c) {
        Side s = Character.isUpperCase(c) ? Side.WHITE : Side.BLACK;
        return new Piece(PieceType.fromLetter(c), s);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece)) return false;
        Piece p = (Piece) o;
        return type == p.type && side == p.side;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, side);
    }

    @Override
    public String toString() {
        return String.valueOf(fenChar());
    }
}

