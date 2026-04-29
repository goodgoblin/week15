package gamebox.core;

import java.util.ArrayList;
import java.util.List;

public class MoneyManager {
    private int balance;
    private final List<MoneyListener> listeners = new ArrayList<>();

    public MoneyManager(int starting) {
        if (starting < 0) throw new IllegalArgumentException("starting balance must be non-negative");
        this.balance = starting;
    }

    public int getBalance() {
        return balance;
    }

    public boolean canAfford(int amount) {
        return amount > 0 && amount <= balance;
    }

    public void bet(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("bet must be positive");
        if (amount > balance) throw new InsufficientFundsException(amount, balance);
        balance -= amount;
        fire();
    }

    public void award(int amount) {
        if (amount < 0) throw new IllegalArgumentException("award must be non-negative");
        balance += amount;
        fire();
    }

    public void addListener(MoneyListener l) {
        listeners.add(l);
    }

    public void removeListener(MoneyListener l) {
        listeners.remove(l);
    }

    private void fire() {
        for (MoneyListener l : new ArrayList<>(listeners)) {
            l.onBalanceChanged(balance);
        }
    }
}

