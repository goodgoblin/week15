package gamebox.games.blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Hand {
    private final List<Card> cards = new ArrayList<>();

    public void add(Card c) {
        cards.add(c);
    }

    public void clear() {
        cards.clear();
    }

    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }

    public int size() {
        return cards.size();
    }

    public int total() {
        int total = 0;
        int aces = 0;
        for (Card c : cards) {
            total += rawValue(c.getRank());
            if (c.getRank() == Rank.ACE) aces++;
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

    public boolean isBust() {
        return total() > 21;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && total() == 21;
    }

    private static int rawValue(Rank r) {
        switch (r) {
            case TWO:   return 2;
            case THREE: return 3;
            case FOUR:  return 4;
            case FIVE:  return 5;
            case SIX:   return 6;
            case SEVEN: return 7;
            case EIGHT: return 8;
            case NINE:  return 9;
            case TEN:
            case JACK:
            case QUEEN:
            case KING:  return 10;
            case ACE:   return 11;
            default:    return 0;
        }
    }
}

