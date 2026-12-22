# Bank Account & ATM Simulation Engine

## Introduction
A console-based Java application that simulates the core of a bank and its ATM. Customers log in with an account number and PIN, then deposit, withdraw, estimate interest and view their transaction history. It is written as an Object-Oriented Programming (OOP) assignment and uses only the standard JDK.

## Problem Statement
Architect a core banking engine that models customer bank accounts. It must support checking and savings accounts, interest computation, PIN verification, deposits, withdrawals, overdraft limits, custom exceptions and transaction logging, while preventing unauthorized or invalid operations.

## Objectives
- Apply encapsulation, inheritance, polymorphism and abstraction to a realistic problem.
- Use custom checked exceptions to protect transaction integrity.
- Keep an accurate history of every successful transaction.
- Handle all user input without crashing.

## Features
- Savings and checking accounts, found by account number
- Open a new account of either type
- Login and logout, with several customers
- PIN stored only as a salted PBKDF2 hash
- Block for 60 seconds after three wrong PINs in a row
- Deposits and withdrawals with validation
- Overdraft of up to Rs. 5,000 on checking accounts
- Interest estimate for savings accounts (4% a year by default)
- Transaction history with date, type, amount and resulting balance

## Technologies Used
Java 17, `java.math.BigDecimal`, `java.time`, Java Collections and `javax.crypto` (PBKDF2). No external libraries, database or GUI.

## OOP Concepts Implemented
| Concept | Where to see it |
|---|---|
| Encapsulation | Private fields in `Account` and `Customer`; no PIN getter; read-only history copy |
| Inheritance | `SavingsAccount` and `CheckingAccount` extend `Account` |
| Polymorphism | `ATM.showAccountMenu` works on an `Account` reference; overrides of `withdraw`, `calculateInterest`, `getAvailableFunds` |
| Abstraction | Abstract class `Account`; `Bank` hides how customers are stored |
| Constructors | Chained constructors in `Account`, `SavingsAccount`, `CheckingAccount`, `Customer` |
| Overloading | `deposit(BigDecimal)` / `deposit(double)`, `withdraw(...)`, `calculateInterest()` / `calculateInterest(int)` |
| Collections | `ArrayList<Transaction>` and a `LinkedHashMap` of customers |
| Exceptions | `InsufficientFundsException`, `InvalidPINException` |
| Packages | `exceptions` |

## Folder Structure
```text
BankAccountATM/
|-- src/
|   |-- ATM.java                 main program and menus
|   |-- Bank.java                stores customers, sample data
|   |-- Customer.java            customer details and PIN check
|   |-- Account.java             abstract account
|   |-- SavingsAccount.java
|   |-- CheckingAccount.java
|   |-- Transaction.java         one history entry
|   |-- TransactionType.java     DEPOSIT or WITHDRAWAL
|   |-- Money.java               formatting and amount validation
|   `-- exceptions/
|       |-- InsufficientFundsException.java
|       `-- InvalidPINException.java
|-- test/BankTests.java          automated checks
|-- .vscode/settings.json
|-- README.md
|-- PROJECT_REPORT.md
`-- TEST_CASES.md
```

## Installation Requirements
Install JDK 17 or newer, then confirm with `java -version` and `javac -version`.

## Compilation
Open a terminal in the `BankAccountATM` folder:
```bash
javac -sourcepath src -d out src/ATM.java
```

## Execution
```bash
java -cp out ATM
```
The PIN is hidden while you type in a normal terminal, so it is expected that nothing appears.

### VS Code
1. Install the **Extension Pack for Java**.
2. Use **File > Open Folder** and choose `BankAccountATM`.
3. Open `src/ATM.java` and click **Run** above `main`.

### IntelliJ IDEA
1. **File > Open** and choose the `BankAccountATM` folder.
2. In **File > Project Structure > Project**, select JDK 17 or newer and set a compiler output folder (for example `out`) if it is empty.
3. Right-click `src` > **Mark Directory as > Sources Root**. Right-click `test` > **Mark Directory as > Test Sources Root**.
4. Open `ATM.java` and click the green run arrow.

IDE run panels may show the PIN as you type. Use a terminal to see it hidden.

## Sample Login Credentials
| Account number | Customer | PIN | Type | Opening balance |
|---|---|---|---|---|
| SAV1001 | Aarav Sharma | 1234 | Savings | Rs. 25,000.00 |
| SAV1002 | Priya Nair | 2580 | Savings | Rs. 8,000.00 |
| CHK2001 | Rohan Mehta | 4321 | Checking | Rs. 10,000.00 |
| CHK2002 | Sneha Iyer | 9876 | Checking | Rs. 1,500.00 |

These are demonstration values only.

## Sample Output
Taken from a real run. PINs are hidden, and your dates and times will differ.

**Login**

```text
Account number: SAV1001
Enter 4-digit PIN: 
Authentication successful. Welcome, Aarav Sharma!

====================================================================
  MAIN MENU - Savings SAV1001
====================================================================
1. Check Account Balance
2. Deposit Money
3. Withdraw Money
4. Calculate Interest
5. View Transaction History
6. Account Information
7. Logout / Exit
```

**Deposit**

```text
Amount to deposit: 5000
Deposit of Rs. 5,000.00 successful.
Updated balance: Rs. 30,000.00
```

**Rejected withdrawal**

```text
Amount to withdraw: 999999
ERROR: Insufficient funds. Requested Rs. 999,999.00, but only Rs. 28,000.00 is available.
Balance unchanged: Rs. 28,000.00
```

**Interest estimate**

```text
Simple interest at 4.00% per year.
Current balance              : Rs. 28,000.00
Estimated interest (1 month) : Rs. 93.33
Estimated interest (1 year)  : Rs. 1,120.00
NOTE: This is an estimate only. Nothing has been credited,
      and your balance has not changed.
```

**Transaction history**

```text
--------------------------------------------------------------------
DATE AND TIME        TYPE                   AMOUNT           BALANCE
--------------------------------------------------------------------
11-12-2026 01:07:02  DEPOSIT          Rs. 5,000.00     Rs. 30,000.00
11-12-2026 01:07:03  WITHDRAWAL       Rs. 2,000.00     Rs. 28,000.00
--------------------------------------------------------------------
```

**Three wrong PINs**

```text
Account number: SAV1002
Enter 4-digit PIN: 
ERROR: Incorrect PIN. Attempts remaining: 2
Enter 4-digit PIN: 
ERROR: Incorrect PIN. Attempts remaining: 1
Enter 4-digit PIN: 
ERROR: Incorrect PIN entered 3 times. Session blocked for 60 seconds.
```

## Testing
```bash
javac -sourcepath src -d out src/ATM.java test/BankTests.java
java -cp out BankTests
```
The last line should read `Passed: 49, Failed: 0`. Manual test steps are in [TEST_CASES.md](TEST_CASES.md).

## Limitations
- Data is kept in memory, so closing the program resets all accounts and blocks.
- A 4-digit PIN has only 10,000 possibilities. Hashing avoids storing it as plain text, but could not stop someone who copied the hash from guessing it. Real banks add hardware security and server-side controls.
