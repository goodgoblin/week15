package gamebox.games.blackjack.model;

public enum Suit {
    CLUBS("\u2663"),
    DIAMONDS("\u2666"),
    HEARTS("\u2665"),
    SPADES("\u2660");

    private final String glyph;

    Suit(String glyph) {
        this.glyph = glyph;
    }

    public boolean isRed() {
        return this == DIAMONDS || this == HEARTS;
    }

    public String glyph() {
        return glyph;
    }
}

