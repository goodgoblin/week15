package gamebox.core;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(int requested, int balance) {
        super("Requested " + requested + " but balance is " + balance);
    }
}

