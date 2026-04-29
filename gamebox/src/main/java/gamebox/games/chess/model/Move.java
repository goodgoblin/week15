package gamebox.games.chess.model;

import java.util.Objects;

public final class Move {
    public enum Special { NONE, CASTLE_KING, CASTLE_QUEEN, EN_PASSANT, DOUBLE_PUSH, PROMOTION }

    private final int from;
    private final int to;
    private final Special special;
    private final PieceType promotion;

    public Move(int from, int to) {
        this(from, to, Special.NONE, null);
    }

    public Move(int from, int to, Special special, PieceType promotion) {
        this.from = from;
        this.to = to;
        this.special = special;
        this.promotion = promotion;
    }

    public int from()           { return from; }
    public int to()             { return to; }
    public Special special()    { return special; }
    public PieceType promotion(){ return promotion; }

    public String uci() {
        StringBuilder sb = new StringBuilder(5);
        sb.append(Square.name(from)).append(Square.name(to));
        if (promotion != null) sb.append(Character.toLowerCase(promotion.letter()));
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move)) return false;
        Move m = (Move) o;
        return from == m.from && to == m.to && special == m.special && promotion == m.promotion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, special, promotion);
    }

    @Override
    public String toString() {
        return uci();
    }
}

