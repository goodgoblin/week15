package blackjack;

public class GameState {

    public enum Phase {
        TITLE,
        BETTING,
        DEALING,
        PLAYER_TURN,
        DEALER_TURN,
        ROUND_END,
        GAME_OVER
    }

    public static final int NUM_PLAYERS = 4;
    public static final int STARTING_BANKROLL = 100;
    public static final int MIN_BET = 5;
    public static final int BET_INCREMENT = 5;
    public static final int MAX_BET = 100;

    private final Player[] players = new Player[NUM_PLAYERS];
    private final Hand dealerHand = new Hand();
    private final Deck deck = new Deck();

    private Phase phase = Phase.TITLE;
    private int activeIndex = 0;
    private String message = "";

    public GameState() {
        for (int i = 0; i < NUM_PLAYERS; i++) {
            players[i] = new Player(i, "PLAYER " + (i + 1), STARTING_BANKROLL);
        }
    }

    public Phase phase() { return phase; }
    public Player[] players() { return players; }
    public Player active() { return players[activeIndex]; }
    public int activeIndex() { return activeIndex; }
    public Hand dealer() { return dealerHand; }
    public String message() { return message; }

    public void setMessage(String m) { this.message = m; }

    public void startGame() {
        for (Player p : players) {
            p.resetBankroll(STARTING_BANKROLL);
            p.resetForRound();
            p.setStatus(Player.Status.WAITING);
        }
        beginBetting();
    }

    private void beginBetting() {
        dealerHand.clear();
        for (Player p : players) {
            p.resetForRound();
            if (p.bankroll() >= MIN_BET) {
                p.setStatus(Player.Status.WAITING);
                p.setBet(MIN_BET);
            } else {
                p.setStatus(Player.Status.OUT);
            }
        }
        activeIndex = firstActiveFrom(0);
        if (activeIndex < 0) {
            phase = Phase.GAME_OVER;
            message = "ALL PLAYERS BUSTED OUT";
            return;
        }
        phase = Phase.BETTING;
        message = active().name + " - PLACE YOUR BET";
    }

    private int firstActiveFrom(int start) {
        for (int i = start; i < NUM_PLAYERS; i++) {
            if (!players[i].isOut()) return i;
        }
        return -1;
    }

    public void raiseBet() {
        if (phase != Phase.BETTING) return;
        Player p = active();
        if (p.canIncreaseBet(BET_INCREMENT, MAX_BET)) {
            p.increaseBet(BET_INCREMENT);
        }
    }

    public void lowerBet() {
        if (phase != Phase.BETTING) return;
        Player p = active();
        if (p.bet() - BET_INCREMENT >= MIN_BET) {
            p.increaseBet(-BET_INCREMENT);
        }
    }

    public void confirmBet() {
        if (phase != Phase.BETTING) return;
        Player p = active();
        if (p.bet() < MIN_BET || p.bet() > p.bankroll()) return;
        p.chargeBet();
        int next = firstActiveFrom(activeIndex + 1);
        if (next < 0) {
            dealInitial();
        } else {
            activeIndex = next;
            message = active().name + " - PLACE YOUR BET";
        }
    }

    private void dealInitial() {
        for (int round = 0; round < 2; round++) {
            for (Player p : players) {
                if (!p.isOut()) p.hand().add(deck.draw());
            }
            dealerHand.add(deck.draw());
        }
        for (Player p : players) {
            if (p.isOut()) continue;
            if (p.hand().isBlackjack()) p.setStatus(Player.Status.BLACKJACK);
            else p.setStatus(Player.Status.PLAYING);
        }
        activeIndex = nextPlayingFrom(0);
        if (activeIndex < 0) {
            startDealerTurn();
        } else {
            phase = Phase.PLAYER_TURN;
            message = active().name + " - HIT, STAND, OR DOUBLE";
        }
    }

    private int nextPlayingFrom(int start) {
        for (int i = start; i < NUM_PLAYERS; i++) {
            if (players[i].status() == Player.Status.PLAYING) return i;
        }
        return -1;
    }

    public void hit() {
        if (phase != Phase.PLAYER_TURN) return;
        Player p = active();
        p.hand().add(deck.draw());
        if (p.hand().isBust()) {
            p.setStatus(Player.Status.BUST);
            advancePlayer();
        } else if (p.hand().value() == 21) {
            p.setStatus(Player.Status.STAND);
            advancePlayer();
        }
    }

    public void stand() {
        if (phase != Phase.PLAYER_TURN) return;
        active().setStatus(Player.Status.STAND);
        advancePlayer();
    }

    public void doubleDown() {
        if (phase != Phase.PLAYER_TURN) return;
        Player p = active();
        if (p.hand().size() != 2) return;
        if (p.bankroll() < p.bet()) return;
        p.payout(-p.bet());
        p.setBet(p.bet() * 2);
        p.hand().add(deck.draw());
        p.setStatus(p.hand().isBust() ? Player.Status.BUST : Player.Status.STAND);
        advancePlayer();
    }

    private void advancePlayer() {
        int next = nextPlayingFrom(activeIndex + 1);
        if (next < 0) {
            startDealerTurn();
        } else {
            activeIndex = next;
            message = active().name + " - HIT, STAND, OR DOUBLE";
        }
    }

    private void startDealerTurn() {
        phase = Phase.DEALER_TURN;
        message = "DEALER REVEALS...";
    }

    /** Called by UI timer to step dealer one card at a time. */
    public boolean dealerStep() {
        if (phase != Phase.DEALER_TURN) return false;
        boolean anyLive = false;
        for (Player p : players) {
            if (p.status() == Player.Status.STAND
                    || p.status() == Player.Status.BLACKJACK) {
                anyLive = true; break;
            }
        }
        if (!anyLive) { resolveRound(); return true; }
        if (dealerHand.value() < 17) {
            dealerHand.add(deck.draw());
            return false;
        }
        resolveRound();
        return true;
    }

    private void resolveRound() {
        int dv = dealerHand.value();
        boolean dBust = dealerHand.isBust();
        boolean dBJ = dealerHand.isBlackjack();
        for (Player p : players) {
            if (p.isOut()) continue;
            int pv = p.hand().value();
            if (p.status() == Player.Status.BUST) {
                p.setRoundResult("BUST  -" + p.bet());
            } else if (p.status() == Player.Status.BLACKJACK && !dBJ) {
                int win = (int) Math.round(p.bet() * 2.5);
                p.payout(win);
                p.setRoundResult("BLACKJACK +" + (win - p.bet()));
            } else if (dBJ && p.status() != Player.Status.BLACKJACK) {
                p.setRoundResult("LOSE  -" + p.bet());
            } else if (dBust || pv > dv) {
                p.payout(p.bet() * 2);
                p.setRoundResult("WIN   +" + p.bet());
            } else if (pv == dv) {
                p.payout(p.bet());
                p.setRoundResult("PUSH   0");
            } else {
                p.setRoundResult("LOSE  -" + p.bet());
            }
        }
        phase = Phase.ROUND_END;
        message = "ROUND OVER - PRESS DEAL FOR NEXT HAND";
    }

    public void nextRound() {
        if (phase != Phase.ROUND_END) return;
        int alive = 0;
        for (Player p : players) {
            if (p.bankroll() >= MIN_BET) alive++;
            else p.setStatus(Player.Status.OUT);
        }
        if (alive == 0) {
            phase = Phase.GAME_OVER;
            message = "GAME OVER - ALL PLAYERS BROKE";
            return;
        }
        beginBetting();
    }
}

