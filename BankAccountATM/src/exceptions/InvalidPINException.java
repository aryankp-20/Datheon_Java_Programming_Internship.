package exceptions;

/**
 * Thrown when PIN verification fails, either because the PIN is wrong
 * or because the customer is temporarily blocked.
 */
public class InvalidPINException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Attempts left before blocking. Zero means the customer is blocked. */
    private final int attemptsRemaining;

    public InvalidPINException() {
        this("Invalid PIN.", 0);
    }

    public InvalidPINException(String message) {
        this(message, 0);
    }

    public InvalidPINException(String message, int attemptsRemaining) {
        super(message);
        this.attemptsRemaining = attemptsRemaining;
    }

    public int getAttemptsRemaining() {
        return attemptsRemaining;
    }
}
