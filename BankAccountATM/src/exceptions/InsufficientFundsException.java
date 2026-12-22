package exceptions;

/**
 * Thrown when a withdrawal is larger than the money the account may pay out.
 * It is a checked exception, so every caller is forced to handle it.
 */
public class InsufficientFundsException extends Exception {

    private static final long serialVersionUID = 1L;

    public InsufficientFundsException() {
        super("Insufficient funds for this transaction.");
    }

    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
    }
}
