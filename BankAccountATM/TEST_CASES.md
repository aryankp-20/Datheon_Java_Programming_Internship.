# Test Cases

## Automated tests
```bash
javac -sourcepath src -d out src/ATM.java test/BankTests.java
java -cp out BankTests
```
Result on JDK 17: **Passed: 49, Failed: 0**

## Manual tests
Start the program with `java -cp out ATM`. Restart it before each test so that balances match the sample data. "Login SAV1001" means choose 1, type the account number, then the PIN from README.md.

| No. | Scenario | Steps | Expected result | Status |
|---|---|---|---|---|
| 1 | Correct PIN | Login SAV1001, PIN 1234 | "Authentication successful" and menu | Pass |
| 2 | Incorrect PIN | Login SAV1001, PIN 0000 | InvalidPINException message, 2 attempts remaining | Pass |
| 3 | Three incorrect PINs | Enter a wrong PIN three times, then log in again | Session blocked for 60 seconds | Pass |
| 4 | Positive deposit | Login SAV1001, option 2, 5000 | Balance Rs. 30,000.00 | Pass |
| 5 | Negative deposit | Option 2, -100 | Rejected, balance unchanged | Pass |
| 6 | Valid withdrawal | Login SAV1001, option 3, 2000 | Balance Rs. 23,000.00 | Pass |
| 7 | Beyond savings balance | Option 3, 999999 | InsufficientFundsException message, balance unchanged | Pass |
| 8 | Within checking overdraft | Login CHK2001, option 3, 13000 | Success, balance -Rs. 3,000.00 | Pass |
| 9 | Beyond overdraft | Login CHK2001, option 3, 15000.01 | InsufficientFundsException message, balance Rs. 10,000.00 | Pass |
| 10 | Savings interest | Login SAV1001, option 4 | 1 month Rs. 83.33, 1 year Rs. 1,000.00, balance unchanged | Pass |
| 11 | Transaction history | Deposit, withdraw, then option 5 | Both rows with date, type, amount, balance | Pass |
| 12 | Empty history | Login SAV1001, option 5 first | "No transactions yet." | Pass |
| 13 | Invalid menu selection | Type 9, abc or just press Enter | Error message, menu shown again | Pass |
| 14 | Failed transaction | Do test 7, then options 1 and 5 | Balance unchanged, nothing added to history | Pass |
| 15 | Zero withdrawal | Option 3, 0 | Rejected | Pass |
| 16 | Non-numeric amount | Option 2, xyz | Rejected, program continues | Pass |
| 17 | Unknown account | Login SAV9999 | "No account found with that number." | Pass |
| 18 | Open new account | Choose 2 on the welcome screen, enter details, then log in | Account created and login works | Pass |
| 19 | Mismatched PINs | Open an account, confirm a different PIN | No account created | Pass |
| 20 | Input closed | Press Ctrl+D (Windows: Ctrl+Z, Enter) | Program ends without a crash | Pass (Ctrl+D / end of input) |

Expiry of the 60-second block is checked by the automated test "Block expires", which uses a test clock instead of waiting. The Windows key combination in test 20 was not tried.
