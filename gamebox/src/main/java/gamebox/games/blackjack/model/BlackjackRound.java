package gamebox.games.blackjack.model;

public final class BlackjackRound {
    private final Deck deck;
    private final Hand player = new Hand();
    private final Hand dealer = new Hand();
    private final DealerStrategy dealerStrategy;
    private RoundState state = RoundState.BETTING;
    private int bet;

    public BlackjackRound(Deck deck, DealerStrategy strategy) {
        this.deck = deck;
        this.dealerStrategy = strategy;
    }

    public void place(int amount) {
        require(RoundState.BETTING);
        if (amount <= 0) throw new IllegalArgumentException("bet must be positive");
        bet = amount;
        state = RoundState.DEALING;
        player.add(deck.draw());
        dealer.add(deck.draw());
        player.add(deck.draw());
        dealer.add(deck.draw());
        if (player.isBlackjack() || dealer.isBlackjack()) {
            state = RoundState.SETTLED;
        } else {
            state = RoundState.PLAYER_TURN;
        }
    }

    public void hit() {
        require(RoundState.PLAYER_TURN);
        player.add(deck.draw());
        if (player.isBust()) {
            state = RoundState.SETTLED;
        }
    }

    public void stand() {
        require(RoundState.PLAYER_TURN);
        state = RoundState.DEALER_TURN;
        while (dealerStrategy.shouldHit(dealer)) {
            dealer.add(deck.draw());
        }
        state = RoundState.SETTLED;
    }

    public Outcome outcome() {
        if (state != RoundState.SETTLED) {
            throw new IllegalStateException("round not settled");
        }
        boolean pBJ = player.isBlackjack();
        boolean dBJ = dealer.isBlackjack();
        if (pBJ && dBJ) return Outcome.PUSH;
        if (pBJ) return Outcome.PLAYER_BLACKJACK;
        if (dBJ) return Outcome.DEALER_WIN;
        if (player.isBust()) return Outcome.DEALER_WIN;
        if (dealer.isBust()) return Outcome.PLAYER_WIN;
        int p = player.total();
        int d = dealer.total();
        if (p > d) return Outcome.PLAYER_WIN;
        if (d > p) return Outcome.DEALER_WIN;
        return Outcome.PUSH;
    }

    public void reset() {
        player.clear();
        dealer.clear();
        bet = 0;
        state = RoundState.BETTING;
    }

    public RoundState state() { return state; }
    public Hand player()      { return player; }
    public Hand dealer()      { return dealer; }
    public int bet()          { return bet; }

    public boolean isDealerHoleHidden() {
        return state == RoundState.PLAYER_TURN || state == RoundState.DEALING;
    }

    private void require(RoundState s) {
        if (state != s) {
            throw new IllegalStateException("expected " + s + " but was " + state);
        }
    }
}

