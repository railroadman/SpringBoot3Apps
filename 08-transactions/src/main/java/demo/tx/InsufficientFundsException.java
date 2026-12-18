package demo.tx;

/** Unchecked: Spring rolls back by default. */
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String msg) { super(msg); }
}
