package gamebox.games.blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Deck {
    private final List<Card> cards = new ArrayList<>();
    private final Random rng;
    private final int decks;

    public Deck(int decks) {
        this(decks, new Random());
    }

    public Deck(int decks, Random rng) {
        if (decks < 1) throw new IllegalArgumentException("decks must be >= 1");
        this.decks = decks;
        this.rng = rng;
        reset();
    }

    public void reset() {
        cards.clear();
        for (int d = 0; d < decks; d++) {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards.add(new Card(r, s));
                }
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards, rng);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            reset();
            shuffle();
        }
        return cards.remove(cards.size() - 1);
    }

    public int remaining() {
        return cards.size();
    }
}

