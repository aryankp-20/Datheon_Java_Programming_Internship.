# Project Report: Bank Account & ATM Simulation Engine

## 1. Introduction
An Automated Teller Machine (ATM) lets customers operate their bank accounts without visiting a counter. This project simulates that system as a Java console application, with the focus on object-oriented design and on keeping account data correct.

## 2. Problem Definition
Design a core banking engine that models savings and checking accounts and supports PIN verification, deposits, withdrawals, overdraft limits, interest computation, transaction logging and custom exceptions. Invalid or unauthorized operations must not change any data.

## 3. Objectives
- Model accounts with an abstract class and two subclasses.
- Authenticate a customer before giving access to an account.
- Reject invalid operations using validation and exceptions.
- Record every successful transaction.
- Provide a simple menu-driven interface.

## 4. System Architecture
The program has three layers.

| Layer | Classes | Responsibility |
|---|---|---|
| User interface | `ATM` | Read input, show menus and messages |
| Banking logic | `Bank`, `Customer`, `Account`, `SavingsAccount`, `CheckingAccount` | Authentication and banking rules |
| Data and support | `Transaction`, `TransactionType`, `Money`, exceptions | History, formatting, validation, errors |

```text
 ATM ----uses----> Bank ----stores 0..*----> Customer ----owns 1----> Account (abstract)
                                                                     ^          ^
                                                                     |          |
                                                          SavingsAccount   CheckingAccount

 Account ----keeps 0..*----> Transaction ----has a----> TransactionType
```

## 5. Class Descriptions
| Class | Main members | Purpose |
|---|---|---|
| `Account` | `accountNumber`, `balance`, `transactions`; `deposit`, abstract `withdraw`, abstract `calculateInterest`, protected `debit` | Common state and behaviour |
| `SavingsAccount` | `annualInterestRate` | No overdraft; earns simple interest |
| `CheckingAccount` | `overdraftLimit` | Overdraft up to the limit; no interest |
| `Customer` | `customerId`, `name`, `salt`, `pinHash`; `verifyPin` | Authentication and account ownership |
| `Bank` | map of customers; open and find accounts | Manages multiple customers |
| `Transaction` | timestamp, type, amount, resulting balance | Immutable history record |
| `TransactionType` | `DEPOSIT`, `WITHDRAWAL` | Fixed set of types |
| `Money` | `parse`, `format`, `requireValidAmount` | Shared money rules |
| `ATM` | `main`, `run`, menu methods | Console interface |

## 6. OOP Concepts
- **Encapsulation:** the balance is private and has no setter. It changes only inside `deposit` and `debit`, both of which validate first. The PIN hash has no getter.
- **Inheritance:** both account types reuse the balance, history and deposit code of `Account`.
- **Polymorphism:** the ATM holds an `Account` reference. At run time Java calls the correct `calculateInterest` or `getAvailableFunds` for the actual object.
- **Abstraction:** `Account` states what every account can do and leaves type-specific rules to subclasses.
- **Method overloading:** `deposit`, `withdraw` and `calculateInterest` each have two forms.

## 7. Exception Handling
| Exception | Raised when | Handled by |
|---|---|---|
| `InsufficientFundsException` (checked) | Withdrawal exceeds available funds | `ATM.withdraw` shows the message and the unchanged balance |
| `InvalidPINException` (checked) | Wrong PIN or blocked customer | `ATM.login` shows attempts remaining or ends the login |
| `IllegalArgumentException` (built in) | Zero, negative, badly typed or oversized amount | ATM menu methods show why it was rejected |

Checked exceptions are used for expected banking failures, so the compiler forces callers to deal with them.

## 8. Transaction Workflow
**Login:** account number, then block check, then PIN hash comparison, then account returned.

**Withdrawal:**
```text
Read amount --> valid number? --no--> reject
                    | yes
              greater than zero and within limit? --no--> reject
                    | yes
              amount <= available funds? --no--> InsufficientFundsException
                    | yes
              subtract from balance --> record Transaction --> show new balance
```
Available funds are the balance for savings, and balance plus overdraft limit for checking. All checks happen before the balance changes, so a failure leaves no partial update.

**Interest:** `interest = balance x annual rate / 100 x months / 12`, rounded to two decimals. It is an estimate and is never credited. Checking accounts return zero.

## 9. Security Design
- A random 16-byte salt per customer and PBKDF2-HMAC-SHA256 with 65,536 iterations.
- Constant-time hash comparison.
- Three consecutive wrong PINs block that customer for 60 seconds. Returning to the welcome screen does not reset the count.
- The account object is returned only by a successful `verifyPin`.

## 10. Expected Results
Correct PINs give access and wrong PINs do not. Balances change only after successful operations, savings accounts never become negative, checking accounts never fall below the overdraft limit, and the history lists each successful transaction. All 49 automated checks pass on JDK 17; see `TEST_CASES.md`.

## 11. Conclusion
The project meets the problem statement with a small set of classes, each with one clear job. It shows the four OOP principles in a practical setting and how validation and exceptions together protect data.

## 12. Future Enhancements
- Save data to files or a database.
- Transfer money between accounts.
- PIN change and an administrator role.
- Credit interest monthly and charge interest on overdrafts.
- Thread safety for several ATMs using one bank.
- A graphical interface using JavaFX.

The current design is single-user and keeps data in memory only.
