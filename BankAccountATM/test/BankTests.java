import exceptions.InsufficientFundsException;
import exceptions.InvalidPINException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Automated checks that need no external library. Run with: java -cp out BankTests */
public class BankTests {

    private static int passed;
    private static int failed;

    /** A clock that the test can move forward. */
    private static class TestClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration time) {
            now = now.plus(time);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    /** A piece of code that may throw. */
    private interface Action {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        pinTests();
        depositTests();
        savingsTests();
        checkingTests();
        interestAndHistoryTests();
        bankAndMoneyTests();

        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void pinTests() throws Exception {
        TestClock clock = new TestClock();
        Account account = savings("100");
        Customer customer = new Customer("C1", "Test User", "1234", account, clock);

        check("Correct PIN authenticates", customer.verifyPin("1234") == account);
        expect("Incorrect PIN throws InvalidPINException", InvalidPINException.class,
                () -> customer.verifyPin("0000"));
        expect("Second incorrect PIN", InvalidPINException.class,
                () -> customer.verifyPin("0000"));
        check("Not blocked after two failures", !customer.isBlocked());
        expect("Third incorrect PIN", InvalidPINException.class,
                () -> customer.verifyPin("0000"));
        check("Blocked after three failures", customer.isBlocked());
        expect("Correct PIN refused while blocked", InvalidPINException.class,
                () -> customer.verifyPin("1234"));
        clock.advance(Customer.BLOCK_DURATION.plusSeconds(1));
        check("Block expires", customer.verifyPin("1234") == account);

        expect("Counter: failure one", InvalidPINException.class,
                () -> customer.verifyPin("0000"));
        customer.verifyPin("1234");
        try {
            customer.verifyPin("0000");
        } catch (InvalidPINException e) {
            check("Successful login resets the counter", e.getAttemptsRemaining() == 2);
        }
        expect("Non-4-digit PIN rejected at creation", IllegalArgumentException.class,
                () -> new Customer("C2", "Test", "12a4", account));
    }

    private static void depositTests() {
        Account account = savings("100");
        account.deposit(50.25);
        check("Positive deposit increases balance", is(account.getBalance(), "150.25"));
        check("Deposit is recorded", account.getTransactionHistory().size() == 1);
        expect("Negative deposit rejected", IllegalArgumentException.class,
                () -> account.deposit(-10));
        expect("Zero deposit rejected", IllegalArgumentException.class,
                () -> account.deposit(0));
        expect("Three decimal places rejected", IllegalArgumentException.class,
                () -> account.deposit(1.005));
        expect("Oversized deposit rejected", IllegalArgumentException.class,
                () -> account.deposit(Money.MAX_AMOUNT.add(BigDecimal.ONE)));
        check("Failed deposits leave balance unchanged", is(account.getBalance(), "150.25"));
        check("Failed deposits are not recorded", account.getTransactionHistory().size() == 1);
    }

    private static void savingsTests() throws Exception {
        Account account = savings("1000");
        account.withdraw(400);
        check("Valid withdrawal decreases balance", is(account.getBalance(), "600"));
        expect("Savings overdraw throws InsufficientFundsException",
                InsufficientFundsException.class, () -> account.withdraw(600.01));
        expect("Zero withdrawal rejected", IllegalArgumentException.class,
                () -> account.withdraw(0));
        expect("Negative withdrawal rejected", IllegalArgumentException.class,
                () -> account.withdraw(-5));
        check("Failed withdrawals leave balance unchanged", is(account.getBalance(), "600"));
        check("Failed withdrawals are not recorded", account.getTransactionHistory().size() == 1);
        account.withdraw(600);
        check("Entire savings balance can be withdrawn", is(account.getBalance(), "0"));
    }

    private static void checkingTests() throws Exception {
        Account account = new CheckingAccount("CHK1", new BigDecimal("1000"),
                new BigDecimal("500"));
        account.withdraw(1200);
        check("Withdrawal within overdraft succeeds", is(account.getBalance(), "-200"));
        expect("Beyond overdraft throws InsufficientFundsException",
                InsufficientFundsException.class, () -> account.withdraw(300.01));
        check("Balance unchanged after overdraft failure", is(account.getBalance(), "-200"));
        account.withdraw(300);
        check("Exactly the overdraft limit is allowed", is(account.getBalance(), "-500"));
        expect("Nothing more can be withdrawn at the limit",
                InsufficientFundsException.class, () -> account.withdraw(0.01));
        account.deposit(700);
        check("Deposit repays the overdraft", is(account.getBalance(), "200"));
        check("Checking interest is zero", is(account.calculateInterest(), "0"));
    }

    private static void interestAndHistoryTests() throws Exception {
        Account account = savings("25000");
        check("Yearly interest at 4%", is(account.calculateInterest(), "1000"));
        check("Monthly interest is rounded", is(account.calculateInterest(1), "83.33"));
        check("Configurable rate", is(new SavingsAccount("S2", new BigDecimal("10000"),
                new BigDecimal("6.5")).calculateInterest(), "650"));
        check("Interest does not change balance", is(account.getBalance(), "25000"));
        check("New account has empty history", account.getTransactionHistory().isEmpty());
        account.deposit(100);
        account.withdraw(40);
        Transaction last = account.getTransactionHistory().get(1);
        check("History keeps type, amount, balance and time",
                last.getType() == TransactionType.WITHDRAWAL
                        && is(last.getAmount(), "40")
                        && is(last.getResultingBalance(), "25060")
                        && last.getTimestamp() != null);
        expect("History cannot be modified from outside", UnsupportedOperationException.class,
                () -> account.getTransactionHistory().clear());
    }

    private static void bankAndMoneyTests() {
        Bank bank = new Bank();
        bank.loadSampleData();
        check("Find by account number ignores case",
                bank.findByAccountNumber(" sav1001 ") != null);
        check("Unknown account returns null", bank.findByAccountNumber("SAV9999") == null);
        check("Currency formatting", Money.format(new BigDecimal("-1234.5"))
                .equals("-Rs. 1,234.50"));
        for (String bad : new String[] {"", "abc", "1,000", "1e5", "NaN", "10.999"}) {
            expect("Input '" + bad + "' rejected", IllegalArgumentException.class,
                    () -> Money.parse(bad));
        }
    }

    private static Account savings(String balance) {
        return new SavingsAccount("SAV1", new BigDecimal(balance));
    }

    private static boolean is(BigDecimal actual, String expected) {
        return actual.compareTo(new BigDecimal(expected)) == 0;
    }

    private static void check(String name, boolean condition) {
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
        if (condition) {
            passed++;
        } else {
            failed++;
        }
    }

    private static void expect(String name, Class<? extends Exception> type, Action action) {
        try {
            action.run();
            check(name, false);
        } catch (Exception e) {
            check(name, type.isInstance(e));
        }
    }
}
