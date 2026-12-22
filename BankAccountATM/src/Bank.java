import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Keeps all customers in memory and finds them by account number.
 * Data lasts only while the program is running.
 */
public class Bank {

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private int nextCustomerNumber = 1;
    private int nextSavingsNumber = 1001;
    private int nextCheckingNumber = 2001;

    /** Creates a customer with a new savings account. */
    public Customer openSavingsAccount(String name, String pin, BigDecimal openingBalance) {
        Account account = new SavingsAccount("SAV" + nextSavingsNumber, openingBalance);
        Customer customer = register(name, pin, account);
        nextSavingsNumber++;
        return customer;
    }

    /** Creates a customer with a new checking account. */
    public Customer openCheckingAccount(String name, String pin, BigDecimal openingBalance) {
        Account account = new CheckingAccount("CHK" + nextCheckingNumber, openingBalance);
        Customer customer = register(name, pin, account);
        nextCheckingNumber++;
        return customer;
    }

    /** Returns the customer for an account number, or null if there is none. */
    public Customer findByAccountNumber(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        return customers.get(accountNumber.trim().toUpperCase(Locale.ROOT));
    }

    /** Adds the demonstration customers listed in README.md. */
    public void loadSampleData() {
        openSavingsAccount("Aarav Sharma", "1234", new BigDecimal("25000.00"));
        openSavingsAccount("Priya Nair", "2580", new BigDecimal("8000.00"));
        openCheckingAccount("Rohan Mehta", "4321", new BigDecimal("10000.00"));
        openCheckingAccount("Sneha Iyer", "9876", new BigDecimal("1500.00"));
    }

    private Customer register(String name, String pin, Account account) {
        String customerId = String.format("CUST%03d", nextCustomerNumber);
        Customer customer = new Customer(customerId, name, pin, account);
        customers.put(account.getAccountNumber(), customer);
        nextCustomerNumber++;
        return customer;
    }
}
