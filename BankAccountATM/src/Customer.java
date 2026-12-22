import exceptions.InvalidPINException;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * A bank customer who owns one account.
 * The PIN itself is never stored: only a random salt and a salted hash.
 * The account is handed out only after the correct PIN is given.
 */
public class Customer {

    public static final int MAX_PIN_ATTEMPTS = 3;
    public static final Duration BLOCK_DURATION = Duration.ofSeconds(60);

    private static final int HASH_ITERATIONS = 65_536;
    private static final int HASH_BITS = 256;

    private final String customerId;
    private final String name;
    private final Account account;
    private final byte[] salt = new byte[16];
    private final byte[] pinHash;
    private final Clock clock;

    private int failedAttempts;
    private Instant blockedUntil;

    public Customer(String customerId, String name, String pin, Account account) {
        this(customerId, name, pin, account, Clock.systemUTC());
    }

    /** The clock can be replaced, so tests need not wait for a block to expire. */
    public Customer(String customerId, String name, String pin, Account account, Clock clock) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (!isValidPinFormat(pin)) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
        if (account == null) {
            throw new IllegalArgumentException("A customer needs an account.");
        }
        this.customerId = customerId;
        this.name = name.trim();
        this.account = account;
        this.clock = clock;
        new SecureRandom().nextBytes(salt);
        this.pinHash = hash(pin);
    }

    public static boolean isValidPinFormat(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }

    /**
     * Checks the PIN and returns the customer's account if it is correct.
     * After three wrong attempts in a row the customer is blocked for a short time.
     *
     * @throws InvalidPINException if the PIN is wrong or the customer is blocked
     */
    public Account verifyPin(String enteredPin) throws InvalidPINException {
        if (isBlocked()) {
            throw new InvalidPINException("Access is temporarily blocked. Try again in "
                    + getBlockSecondsRemaining() + " seconds.");
        }
        // isEqual compares in constant time.
        if (isValidPinFormat(enteredPin) && MessageDigest.isEqual(pinHash, hash(enteredPin))) {
            failedAttempts = 0;
            return account;
        }
        failedAttempts++;
        if (failedAttempts >= MAX_PIN_ATTEMPTS) {
            blockedUntil = clock.instant().plus(BLOCK_DURATION);
            failedAttempts = 0;
            throw new InvalidPINException("Incorrect PIN entered " + MAX_PIN_ATTEMPTS
                    + " times. Session blocked for " + BLOCK_DURATION.toSeconds() + " seconds.");
        }
        int remaining = MAX_PIN_ATTEMPTS - failedAttempts;
        throw new InvalidPINException(
                "Incorrect PIN. Attempts remaining: " + remaining, remaining);
    }

    public boolean isBlocked() {
        return blockedUntil != null && clock.instant().isBefore(blockedUntil);
    }

    /** Seconds left in the block, rounded up; zero if not blocked. */
    public long getBlockSecondsRemaining() {
        if (!isBlocked()) {
            return 0;
        }
        return (Duration.between(clock.instant(), blockedUntil).toMillis() + 999) / 1000;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getAccountNumber() {
        return account.getAccountNumber();
    }

    /** Salted, deliberately slow hash (PBKDF2), built into the JDK. */
    private byte[] hash(String pin) {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PIN hashing is not available.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
