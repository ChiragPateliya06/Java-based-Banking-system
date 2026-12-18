# BankApp — Technical Documentation (Current Code Only)

## 1. Overview
The Bank Management System in `com.example.b202_advance_programming` provides both a console interface (`BankApp.java`) and a CSS-styled JavaFX desktop GUI (`BankAppGUI.java` + `bankapp.css`). Users can create accounts with auto-generated sequential account numbers (`26001001`, `26001002`, ...) protected by a PIN and password, deposit and withdraw funds, transfer money between accounts, view per-account transaction histories, and persist all data across restarts in `bank_data.txt`.

- **Console Entry Point:** `com.example.b202_advance_programming.BankApp.main(String[] args)`
- **GUI Entry Point:** `com.example.b202_advance_programming.BankAppGUI.main(String[] args)`
- **Storage:** In-memory `HashMap<String, BankAccount>` backed by `bank_data.txt` (via `BankStorage`), automatically loaded on startup and saved after account creation, deposits, withdrawals, transfers, and on exit.
- **Dependencies:** Standard Java library (`java.io.*`, `java.nio.file.*`, `java.util.ArrayList`, `java.util.HashMap`, `java.util.Objects`, `java.util.Scanner`) and JavaFX 17 (`javafx.controls`) styled with `bankapp.css`.

## 2. How to Compile & Run
Run `BankApp` (console) or `BankAppGUI` (JavaFX + CSS GUI) directly from IntelliJ IDEA, or run via:
```bash
java -cp target/classes com.example.b202_advance_programming.BankApp
```

## 3. Architecture Breakdown
1. `BankAccount` (`BankApp.java`) — Data model and business logic for a single user's account.
2. `BankApp` (`BankApp.java`) — Console UI controller, authentication gate, and safe input utilities.
3. `BankStorage` (`BankStorage.java`) — Plain-text file persistence manager reading/writing `bank_data.txt` and generating sequential account numbers.
4. `BankAppGUI` (`BankAppGUI.java`) — JavaFX `Application` providing a sidebar-navigated desktop GUI sharing `BankAccount` and `BankStorage`.
5. `bankapp.css` (`src/main/resources/com/example/b202_advance_programming/bankapp.css`) — External stylesheet styling the header, sidebar navigation, scroll container, cards, inputs, buttons, lists, and status bar.

## 4. `BankAccount` Class Reference
All fields are marked `private` to enforce encapsulation and prevent direct external modification.

| Field | Type | Purpose |
| :--- | :--- | :--- |
| `accountHolder` | `String` | Full name of the account owner. |
| `accountNumber` | `String` | Unique identifier used as the key in the `HashMap`. |
| `pin` | `String` | Numeric/text PIN required for private actions. |
| `password` | `String` | Password required alongside the PIN for private actions. |
| `balance` | `double` | Current account balance. Protected from direct external modification. |
| `transactionHistory` | `ArrayList<String>` | Chronological list of log entries for this account. |

### Constructors & Factory
- `public BankAccount(String accountHolder, String accountNumber, String pin, String password, double initialBalance)` — Initializes all fields, clamps negative or non-finite starting balances to `0` (`Double.isFinite(initialBalance) ? Math.max(initialBalance, 0) : 0`), creates `transactionHistory`, and records the opening balance entry.
- `static BankAccount fromSavedData(String accountHolder, String accountNumber, String pin, String password, double balance, ArrayList<String> history)` — Package-private factory used by `BankStorage` to restore saved accounts without duplicating the opening log entry.

### Methods
| Method | Returns | Behavior |
| :--- | :--- | :--- |
| `getAccountNumber()` | `String` | Returns the account number. |
| `getAccountHolder()` | `String` | Returns the account holder's name. |
| `getBalance()` | `double` | Returns the current account balance. |
| `getTransactionHistory()` | `ArrayList<String>` | Returns a defensive copy of `transactionHistory`. |
| `authenticate(pin, pass)` | `boolean` | Compares both PIN and password using `Objects.equals()`. Returns `true` only if both match. |
| `deposit(amount)` | `void` | If `Double.isFinite(amount) && amount > 0`, adds to `balance`, appends a log entry, and prints confirmation. Otherwise prints an error. |
| `withdraw(amount)` | `boolean` | If `Double.isFinite(amount) && amount > 0 && amount <= balance`, subtracts from `balance`, logs the withdrawal, and returns `true`. Otherwise prints an error and returns `false`. |
| `transfer(recipient, amount)` | `void` | Validates `recipient`, prevents self-transfers, validates finite `amount > 0` and sufficient sender funds. Subtracts from `this.balance`, adds to `recipient.balance`, and logs the transfer in **both** accounts. |
| `printTransactionHistory()` | `void` | Prints all entries in `transactionHistory` in chronological order. |
| `displayDetails()` | `void` | Prints the account number, holder name, and current balance. |
| `toStorageLines()` | `ArrayList<String>` | Package-private helper formatting the account and its history into `[ACCOUNT] ... [END]` lines for `BankStorage`. |

## 5. `BankApp` Class Reference (Console UI)

### Helper Methods
| Helper Method | Visibility | Purpose |
| :--- | :--- | :--- |
| `readInt(Scanner, String)` | `private static` | Loops until the user enters a valid whole number via `scanner.nextLine()` and `Integer.parseInt()`. Catches `NumberFormatException` to prevent crashes. |
| `readDouble(Scanner, String)` | `private static` | Loops until the user enters a valid finite decimal number via `Double.parseDouble()` and `Double.isFinite()`. Catches `NumberFormatException` to prevent crashes. |
| `verifyUser(Scanner, BankAccount)` | `private static` | Checks if `account` is `null` (not found). Prompts for PIN and password, calls `account.authenticate()`, and returns `true` if valid. |

### Main Menu Operations (`BankApp.main`)
| Option | Action | Auth Required | Notes |
| :--- | :--- | :--- | :--- |
| `1` | Create New Account | No | Rejects empty holder/PIN/password, auto-generates sequential account number (`26001001`, `26001002`, ...) via `BankStorage.generateNextAccountNumber()`, saves to `bank_data.txt`, and prints the assigned account number. |
| `2` | Check Account Balance | Yes | Calls `verifyUser()`; displays full details. |
| `3` | Deposit / Credit Money | No | Anyone can credit an existing account number; saves changes to `bank_data.txt`. |
| `4` | Withdraw Money | Yes | Debits account if balance is sufficient; saves changes to `bank_data.txt`. |
| `5` | Transfer Money | Yes (Sender) | Prevents self-transfers and missing recipients; saves changes to `bank_data.txt`. |
| `6` | View Transaction History | Yes | Prints full `transactionHistory` list. |
| `7` | View All Accounts (Summary) | No | Public summary: account numbers and names only. |
| `8` | Exit | No | Saves accounts via `BankStorage.saveAccounts()`, sets `running = false`, closes `Scanner`. |

## 6. `BankStorage` Class Reference (`BankStorage.java`)

### Constants & Data File
- `DATA_FILE = "bank_data.txt"` — UTF-8 text file in the project root storing each account inside `[ACCOUNT] ... [END]` blocks (`accountNumber`, `accountHolder`, `pin`, `password`, `balance`, and `history` entries).
- `ACCOUNT_PREFIX = "2600"` and `STARTING_SEQUENCE = 1000L` — Defines the `26001001`, `26001002`, ... account number series.

### Methods (Package-Private `static`)
| Method | Returns | Purpose |
| :--- | :--- | :--- |
| `generateNextAccountNumber(accounts)` | `String` | Scans existing `2600...` keys in `accounts` to find the highest numeric suffix (starting from `1000`) and returns the next unique `"2600" + nextSuffix` string. |
| `loadAccounts()` | `HashMap<String, BankAccount>` | Reads `bank_data.txt` (returns an empty map if the file does not exist yet) and reconstructs accounts via `BankAccount.fromSavedData()`. |
| `saveAccounts(accounts)` | `void` | Writes all accounts in `accounts` to `bank_data.txt` in UTF-8 using `toStorageLines()`. |
| `escape(text)` / `unescape(text)` | `String` | Escapes and unescapes backslashes and newlines so string values remain single-line in `bank_data.txt`. |

## 7. `BankAppGUI` Class Reference (`BankAppGUI.java` & `bankapp.css`)

### Fields & Lifecycle
- `accounts` (`HashMap<String, BankAccount>`) — Loaded via `BankStorage.loadAccounts()` at startup.
- `contentHolder` (`StackPane`) inside a `ScrollPane` (`.content-scroll`) — Hosts the active operation card inside an `880x640` window (min `760x540`), styled by `bankapp.css`.
- `statusLabel` (`Label`) — Bottom status bar displaying neutral, success (`.status-success`), or error (`.status-error`) feedback.
- `navButtons` (`ArrayList<Button>`) — Sidebar navigation buttons with active styling (`.nav-btn-active`).
- `stage.setOnCloseRequest(...)` — Calls `BankStorage.saveAccounts(accounts)` when the window closes.

### GUI Views & Actions
1. **Create Account (`showCreateAccountView`)** — Prompts for holder name, PIN, password, and initial balance; auto-generates `2600...` account number, saves to `bank_data.txt`, and displays the new account number in a confirmation box and the status bar.
2. **Check Balance (`showCheckBalanceView`)** — Authenticates account and reveals account details and balance in `.info-box`.
3. **Deposit / Credit (`showDepositView`)** — Validates finite `amount > 0`, deposits into target account, and saves to `bank_data.txt`.
4. **Withdraw Money (`showWithdrawView`)** — Authenticates account, validates finite `amount > 0` and sufficient funds, withdraws, and saves to `bank_data.txt`.
5. **Transfer Money (`showTransferView`)** — Authenticates sender, checks self-transfer, missing recipient, finite `amount > 0`, and sender funds, transfers, and saves to `bank_data.txt`.
6. **Transaction History (`showHistoryView`)** — Authenticates account and displays chronological entries in a `ListView<String>`.
7. **View All Accounts (`showSummaryView`)** — Displays public summary (account numbers and holder names only) in a `ListView<String>` with a Refresh button.
8. **Exit** — Header **Exit** button saves `accounts` via `BankStorage.saveAccounts()` and calls `Platform.exit()`.

## 8. Known Limitations
- **Plain-Text Storage & Credentials:** `pin` and `password` are stored as plain `String` values in memory and in `bank_data.txt` (suitable for learning; production apps should hash credentials and use a database).
- **Floating-Point Math:** Uses `double` for currency (production banking systems typically use `BigDecimal`).
