package demo.tx;

/** Checked: Spring does NOT roll back by default (commit!) unless rollbackFor is set. */
public class TransferFailedException extends Exception {
    public TransferFailedException(String msg) { super(msg); }
}
