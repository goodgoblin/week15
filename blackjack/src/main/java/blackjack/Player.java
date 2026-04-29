package blackjack;

public class Player {

    public enum Status {
        WAITING,
        PLAYING,
        STAND,
        BUST,
        BLACKJACK,
        OUT
    }

    public final String name;
    public final int seat;

    private int bankroll;
    private int bet;
    private final Hand hand = new Hand();
    private Status status = Status.WAITING;
    private String roundResult = "";

    public Player(int seat, String name, int startingBankroll) {
        this.seat = seat;
        this.name = name;
        this.bankroll = startingBankroll;
    }

    public int bankroll() { return bankroll; }
    public int bet() { return bet; }
    public Hand hand() { return hand; }
    public Status status() { return status; }
    public String roundResult() { return roundResult; }

    public void setStatus(Status s) { this.status = s; }
    public void setRoundResult(String r) { this.roundResult = r; }

    public void resetForRound() {
        hand.clear();
        bet = 0;
        roundResult = "";
    }

    public void resetBankroll(int amount) {
        this.bankroll = amount;
    }

    public boolean isOut() {
        return status == Status.OUT;
    }

    public boolean canIncreaseBet(int delta, int max) {
        return !isOut() && bet + delta <= bankroll && bet + delta <= max;
    }

    public void increaseBet(int delta) {
        bet += delta;
    }

    public void setBet(int amount) {
        bet = amount;
    }

    public void payout(int amount) {
        bankroll += amount;
    }

    public void chargeBet() {
        bankroll -= bet;
    }
}

