import exceptions.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for every bank account.
 * The balance and history are private: they can change only through
 * the deposit and withdraw operations, which validate the amount first.
 */
public abstract class Account {

    private final String accountNumber;
    private BigDecimal balance;
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    /** Creates an empty account. */
    protected Account(String accountNumber) {
        this(accountNumber, BigDecimal.ZERO);
    }

    /** Creates an account with an opening balance (not listed as a transaction). */
    protected Account(String accountNumber, BigDecimal openingBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (openingBalance == null || openingBalance.signum() < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.balance = Money.of(openingBalance);
    }

    /** Adds money to the account and records the transaction. */
    public void deposit(BigDecimal amount) {
        BigDecimal valid = Money.requireValidAmount(amount);
        balance = balance.add(valid);
        transactions.add(new Transaction(TransactionType.DEPOSIT, valid, balance));
    }

    /** Overloaded version of deposit for plain numbers. */
    public void deposit(double amount) {
        deposit(BigDecimal.valueOf(amount));
    }

    /**
     * Withdraws money. Each account type applies its own limit.
     *
     * @throws InsufficientFundsException if the limit would be crossed
     * @throws IllegalArgumentException   if the amount is not valid
     */
    public abstract void withdraw(BigDecimal amount) throws InsufficientFundsException;

    /** Overloaded version of withdraw for plain numbers. */
    public void withdraw(double amount) throws InsufficientFundsException {
        withdraw(BigDecimal.valueOf(amount));
    }

    /**
     * Estimates the interest for a number of months on the current balance.
     * This never changes the balance.
     */
    public abstract BigDecimal calculateInterest(int months);

    /** Overloaded version: estimated interest for one year. */
    public BigDecimal calculateInterest() {
        return calculateInterest(12);
    }

    /** Short name of the account type. */
    public abstract String getAccountType();

    /** A sentence describing how interest works for this account type. */
    public abstract String getInterestPolicy();

    /** The most that can be withdrawn right now. */
    public BigDecimal getAvailableFunds() {
        return balance;
    }

    /**
     * Shared withdrawal step used by the subclasses. The check happens before
     * any change, so a failed withdrawal leaves balance and history untouched.
     */
    protected final void debit(BigDecimal amount) throws InsufficientFundsException {
        BigDecimal valid = Money.requireValidAmount(amount);
        if (valid.compareTo(getAvailableFunds()) > 0) {
            throw new InsufficientFundsException("Insufficient funds. Requested "
                    + Money.format(valid) + ", but only "
                    + Money.format(getAvailableFunds()) + " is available.");
        }
        balance = balance.subtract(valid);
        transactions.add(new Transaction(TransactionType.WITHDRAWAL, valid, balance));
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /** Returns a read-only copy of the history, oldest first. */
    public List<Transaction> getTransactionHistory() {
        return List.copyOf(transactions);
    }
}
