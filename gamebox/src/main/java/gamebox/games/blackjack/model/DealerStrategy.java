package gamebox.games.blackjack.model;

public interface DealerStrategy {
    boolean shouldHit(Hand dealer);

    static DealerStrategy standOn17() {
        return h -> h.total() < 17;
    }
}

