import exceptions.InsufficientFundsException;

import java.math.BigDecimal;

/** A checking account: pays no interest but allows a limited overdraft. */
public class CheckingAccount extends Account {

    public static final BigDecimal DEFAULT_OVERDRAFT_LIMIT = new BigDecimal("5000.00");

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String accountNumber, BigDecimal openingBalance) {
        this(accountNumber, openingBalance, DEFAULT_OVERDRAFT_LIMIT);
    }

    public CheckingAccount(String accountNumber, BigDecimal openingBalance,
                           BigDecimal overdraftLimit) {
        super(accountNumber, openingBalance);
        if (overdraftLimit == null || overdraftLimit.signum() < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = Money.of(overdraftLimit);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        // The balance may fall below zero, but not below -overdraftLimit.
        debit(amount);
    }

    @Override
    public BigDecimal getAvailableFunds() {
        return getBalance().add(overdraftLimit);
    }

    /** Bank policy: checking accounts earn no interest. */
    @Override
    public BigDecimal calculateInterest(int months) {
        if (months <= 0) {
            throw new IllegalArgumentException("Months must be greater than zero.");
        }
        return Money.of(BigDecimal.ZERO);
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }

    @Override
    public String getInterestPolicy() {
        return "Checking accounts do not earn interest.";
    }
}
