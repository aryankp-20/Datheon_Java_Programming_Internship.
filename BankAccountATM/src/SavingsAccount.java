import exceptions.InsufficientFundsException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A savings account: earns interest and can never be overdrawn. */
public class SavingsAccount extends Account {

    public static final BigDecimal DEFAULT_ANNUAL_RATE = new BigDecimal("4.00");

    /** Annual interest rate in percent, for example 4.00 means 4% a year. */
    private final BigDecimal annualInterestRate;

    public SavingsAccount(String accountNumber, BigDecimal openingBalance) {
        this(accountNumber, openingBalance, DEFAULT_ANNUAL_RATE);
    }

    public SavingsAccount(String accountNumber, BigDecimal openingBalance,
                          BigDecimal annualInterestRate) {
        super(accountNumber, openingBalance);
        if (annualInterestRate == null || annualInterestRate.signum() < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        // Available funds equal the balance, so overdrafts are impossible.
        debit(amount);
    }

    /** Simple interest: balance x rate / 100 x months / 12. */
    @Override
    public BigDecimal calculateInterest(int months) {
        if (months <= 0) {
            throw new IllegalArgumentException("Months must be greater than zero.");
        }
        return getBalance()
                .multiply(annualInterestRate)
                .multiply(BigDecimal.valueOf(months))
                .divide(BigDecimal.valueOf(1200), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public String getInterestPolicy() {
        return "Simple interest at " + annualInterestRate.toPlainString() + "% per year.";
    }
}
