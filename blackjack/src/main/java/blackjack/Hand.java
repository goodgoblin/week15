package blackjack;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private final List<Card> cards = new ArrayList<>();

    public void clear() {
        cards.clear();
    }

    public void add(Card c) {
        cards.add(c);
    }

    public List<Card> cards() {
        return cards;
    }

    public int size() {
        return cards.size();
    }

    public int value() {
        int total = 0;
        int aces = 0;
        for (Card c : cards) {
            total += c.value();
            if (c.isAce()) aces++;
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && value() == 21;
    }

    public boolean isBust() {
        return value() > 21;
    }
}

