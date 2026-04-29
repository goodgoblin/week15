package blackjack;

public class Card {

    public enum Suit {
        SPADES("\u2660", false),
        CLUBS("\u2663", false),
        HEARTS("\u2665", true),
        DIAMONDS("\u2666", true);

        public final String symbol;
        public final boolean red;

        Suit(String symbol, boolean red) {
            this.symbol = symbol;
            this.red = red;
        }
    }

    public enum Rank {
        TWO("2", 2), THREE("3", 3), FOUR("4", 4), FIVE("5", 5),
        SIX("6", 6), SEVEN("7", 7), EIGHT("8", 8), NINE("9", 9),
        TEN("10", 10), JACK("J", 10), QUEEN("Q", 10), KING("K", 10),
        ACE("A", 11);

        public final String label;
        public final int value;

        Rank(String label, int value) {
            this.label = label;
            this.value = value;
        }
    }

    public final Rank rank;
    public final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public boolean isAce() {
        return rank == Rank.ACE;
    }

    public int value() {
        return rank.value;
    }
}

