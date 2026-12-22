import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One successful transaction. Objects are immutable: once recorded,
 * a history entry can never be edited.
 */
public final class Transaction {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal resultingBalance;

    public Transaction(TransactionType type, BigDecimal amount, BigDecimal resultingBalance) {
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getResultingBalance() {
        return resultingBalance;
    }

    /** One row of the transaction history table. */
    @Override
    public String toString() {
        return String.format("%-20s %-11s %17s %17s",
                timestamp.format(DISPLAY_FORMAT), type,
                Money.format(amount), Money.format(resultingBalance));
    }
}
