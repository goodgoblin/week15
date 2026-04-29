package blackjack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Deck {

    private final Deque<Card> cards = new ArrayDeque<>();

    public Deck() {
        reset();
    }

    public final void reset() {
        cards.clear();
        List<Card> all = new ArrayList<>(52);
        for (Card.Suit s : Card.Suit.values()) {
            for (Card.Rank r : Card.Rank.values()) {
                all.add(new Card(r, s));
            }
        }
        Collections.shuffle(all);
        cards.addAll(all);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            reset();
        }
        return cards.pop();
    }

    public int size() {
        return cards.size();
    }
}

