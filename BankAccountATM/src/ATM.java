import exceptions.InsufficientFundsException;
import exceptions.InvalidPINException;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;

/** The console user interface and the entry point of the program. */
public class ATM {

    private static final String DOUBLE_LINE = "=".repeat(68);
    private static final String SINGLE_LINE = "-".repeat(68);

    private final Bank bank;
    private final Console console = System.console();
    private final BufferedReader reader =
            new BufferedReader(new InputStreamReader(System.in));

    /** Signals that the input stream was closed (for example Ctrl+D). */
    private static class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public ATM(Bank bank) {
        this.bank = bank;
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.loadSampleData();
        new ATM(bank).run();
    }

    /** Shows the welcome screen until the user chooses to exit. */
    public void run() {
        try {
            boolean running = true;
            while (running) {
                printHeading("WELCOME TO THE JAVA BANK ATM");
                System.out.println("1. Login");
                System.out.println("2. Open New Account");
                System.out.println("3. Exit");
                switch (prompt("Choose an option (1-3): ")) {
                    case "1" -> login();
                    case "2" -> openAccount();
                    case "3" -> running = false;
                    default -> System.out.println("Invalid option. Please enter 1, 2 or 3.");
                }
            }
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("Input closed.");
        }
        System.out.println("Thank you for using Java Bank. Goodbye!");
    }

    // ----- Login and account creation -----

    private void login() {
        String accountNumber = prompt("Account number: ");
        Customer customer = bank.findByAccountNumber(accountNumber);
        if (customer == null) {
            System.out.println("No account found with that number.");
            return;
        }
        if (customer.isBlocked()) {
            System.out.println("Access is temporarily blocked. Try again in "
                    + customer.getBlockSecondsRemaining() + " seconds.");
            return;
        }
        while (true) {
            try {
                Account account = customer.verifyPin(promptPin("Enter 4-digit PIN: "));
                System.out.println("Authentication successful. Welcome, "
                        + customer.getName() + "!");
                showAccountMenu(customer, account);
                return;
            } catch (InvalidPINException e) {
                System.out.println("ERROR: " + e.getMessage());
                if (e.getAttemptsRemaining() == 0) {
                    return;
                }
            }
        }
    }

    private void openAccount() {
        printHeading("OPEN NEW ACCOUNT");
        System.out.println("1. Savings Account  (earns interest, no overdraft)");
        System.out.println("2. Checking Account (overdraft up to "
                + Money.format(CheckingAccount.DEFAULT_OVERDRAFT_LIMIT) + ", no interest)");
        String type = prompt("Choose account type (1-2): ");
        if (!type.equals("1") && !type.equals("2")) {
            System.out.println("Invalid account type. No account was created.");
            return;
        }
        String name = prompt("Your full name: ");
        if (!name.matches("\\p{L}[\\p{L}\\p{M} .'-]{1,49}")) {
            System.out.println("Name must be 2-50 letters. No account was created.");
            return;
        }
        String pin = promptPin("Choose a 4-digit PIN: ");
        if (!Customer.isValidPinFormat(pin)) {
            System.out.println("PIN must be exactly 4 digits. No account was created.");
            return;
        }
        if (!pin.equals(promptPin("Confirm PIN: "))) {
            System.out.println("PINs do not match. No account was created.");
            return;
        }
        try {
            BigDecimal opening = Money.parse(prompt("Opening deposit (0 for none): "));
            if (opening.signum() != 0) {
                Money.requireValidAmount(opening);
            }
            Customer customer = type.equals("1")
                    ? bank.openSavingsAccount(name, pin, BigDecimal.ZERO)
                    : bank.openCheckingAccount(name, pin, BigDecimal.ZERO);
            if (opening.signum() > 0) {
                // Deposit through the account so that it appears in the history.
                customer.verifyPin(pin).deposit(opening);
            }
            System.out.println("Account created. Your account number is "
                    + customer.getAccountNumber() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage() + " No account was created.");
        } catch (InvalidPINException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // ----- Menu for a logged-in customer -----

    /** Works with any account type through the Account reference (polymorphism). */
    private void showAccountMenu(Customer customer, Account account) {
        while (true) {
            printHeading("MAIN MENU - " + account.getAccountType() + " "
                    + account.getAccountNumber());
            System.out.println("1. Check Account Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Calculate Interest");
            System.out.println("5. View Transaction History");
            System.out.println("6. Account Information");
            System.out.println("7. Logout / Exit");
            switch (prompt("Choose an option (1-7): ")) {
                case "1" -> showBalance(account);
                case "2" -> deposit(account);
                case "3" -> withdraw(account);
                case "4" -> showInterest(account);
                case "5" -> showHistory(account);
                case "6" -> showAccountInformation(customer, account);
                case "7" -> {
                    System.out.println("You have been logged out.");
                    return;
                }
                default -> System.out.println("Invalid option. Please enter a number from 1 to 7.");
            }
        }
    }

    private void showBalance(Account account) {
        System.out.println("Current balance : " + Money.format(account.getBalance()));
        System.out.println("Available funds : " + Money.format(account.getAvailableFunds()));
    }

    private void deposit(Account account) {
        try {
            BigDecimal amount = Money.parse(prompt("Amount to deposit: "));
            account.deposit(amount);
            System.out.println("Deposit of " + Money.format(amount) + " successful.");
            System.out.println("Updated balance: " + Money.format(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit rejected: " + e.getMessage());
        }
    }

    private void withdraw(Account account) {
        try {
            BigDecimal amount = Money.parse(prompt("Amount to withdraw: "));
            account.withdraw(amount);
            System.out.println("Withdrawal of " + Money.format(amount) + " successful.");
            System.out.println("Remaining balance: " + Money.format(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal rejected: " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("ERROR: " + e.getMessage());
            System.out.println("Balance unchanged: " + Money.format(account.getBalance()));
        }
    }

    private void showInterest(Account account) {
        System.out.println(account.getInterestPolicy());
        System.out.println("Current balance              : "
                + Money.format(account.getBalance()));
        System.out.println("Estimated interest (1 month) : "
                + Money.format(account.calculateInterest(1)));
        System.out.println("Estimated interest (1 year)  : "
                + Money.format(account.calculateInterest()));
        System.out.println("NOTE: This is an estimate only. Nothing has been credited,");
        System.out.println("      and your balance has not changed.");
    }

    private void showHistory(Account account) {
        List<Transaction> history = account.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println(SINGLE_LINE);
        System.out.printf("%-20s %-11s %17s %17s%n", "DATE AND TIME", "TYPE", "AMOUNT", "BALANCE");
        System.out.println(SINGLE_LINE);
        history.forEach(System.out::println);
        System.out.println(SINGLE_LINE);
    }

    private void showAccountInformation(Customer customer, Account account) {
        System.out.println("Customer name   : " + customer.getName());
        System.out.println("Customer ID     : " + customer.getCustomerId());
        System.out.println("Account number  : " + account.getAccountNumber());
        System.out.println("Account type    : " + account.getAccountType());
        System.out.println("Balance         : " + Money.format(account.getBalance()));
        System.out.println("Interest policy : " + account.getInterestPolicy());
        if (account instanceof CheckingAccount checking) {
            System.out.println("Overdraft limit : " + Money.format(checking.getOverdraftLimit()));
        }
    }

    // ----- Input and output helpers -----

    private void printHeading(String title) {
        System.out.println();
        System.out.println(DOUBLE_LINE);
        System.out.println("  " + title);
        System.out.println(DOUBLE_LINE);
    }

    /** Prints a message and reads one trimmed line. */
    private String prompt(String message) {
        System.out.print(message);
        System.out.flush();
        String line;
        if (console != null) {
            line = console.readLine();
        } else {
            try {
                line = reader.readLine();
            } catch (IOException e) {
                throw new InputClosedException();
            }
        }
        if (line == null) {
            throw new InputClosedException();
        }
        return line.trim();
    }

    /** Reads a PIN, hiding the typed digits when a real terminal is available. */
    private String promptPin(String message) {
        if (console == null) {
            return prompt(message); // Some IDE consoles cannot hide input.
        }
        System.out.print(message);
        System.out.flush();
        char[] pin = console.readPassword();
        if (pin == null) {
            throw new InputClosedException();
        }
        return new String(pin).trim();
    }
}
