# Java-based Banking System

A multi-user **Bank Management System** built in Java with both a **JavaFX desktop GUI** and a **console interface**, backed by persistent file storage (`bank_data.txt`).

---

## Features

- **Account Creation with Auto-Generated IDs** — Automatically assigns sequential account numbers (`26001001`, `26001002`, ...) so numbers never collide across restarts.
- **PIN & Password Authentication** — Protects private actions (checking balance, withdrawing, transferring, and viewing transaction history).
- **Deposit / Credit Money** — Credit any existing account by account number with positive-amount validation.
- **Withdraw Money** — Authenticated withdrawals with insufficient-funds and invalid-amount checks.
- **Account-to-Account Transfers** — Authenticated sender transfers that prevent self-transfers, verify recipient existence, and log entries on both accounts.
- **Transaction History** — Chronological per-account log of opening balances, deposits, withdrawals, and transfers.
- **Public Account Summary** — Displays registered account numbers and holder names without exposing balances or credentials.
- **Shared File Persistence** — Automatically loads saved accounts at startup and saves changes to `bank_data.txt`, shared seamlessly between the GUI and console app.
- **Safe Input Handling** — Guards against non-numeric input, `NaN`/`Infinity`, negative/zero amounts, empty fields, and missing accounts.

---

## Tech Stack

- **Language:** Java (source/target `24` in `pom.xml`)
- **GUI:** JavaFX 17 (`javafx-controls`, `javafx-fxml`) + custom CSS (`bankapp.css`)
- **Build Tool:** Maven (with included Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Storage:** UTF-8 flat-file persistence (`bank_data.txt`)

---

## Project Structure

```text
.
├── pom.xml                                                      # Maven build & JavaFX configuration
├── mvnw / mvnw.cmd                                              # Maven Wrapper scripts
├── bank_data.txt                                                # Local runtime storage (gitignored)
├── DOCUMENTATION.md                                             # Technical reference of classes and methods
├── CHANGELOG.md                                                 # Version history and rollback notes
├── docs/
│   └── BankApp Project Documentation.pdf                        # Project documentation PDF
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java                                 # Java module descriptor
        │   └── com/example/b202_advance_programming/
        │       ├── BankApp.java                                 # BankAccount model & Console CLI
        │       ├── BankAppGUI.java                              # JavaFX desktop GUI application
        │       └── BankStorage.java                             # File persistence & account number generator
        └── resources/
            └── com/example/b202_advance_programming/
                └── bankapp.css                                  # Stylesheet for the JavaFX GUI
```

---

## Getting Started

### Prerequisites

- **JDK 24** (or update `<source>` / `<target>` in `pom.xml` to match your installed JDK)
- **Maven** (optional — you can use the included `mvnw` / `mvnw.cmd` wrapper)

### 1. Run the JavaFX GUI

Using the Maven Wrapper:

- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd clean javafx:run
  ```
- **macOS / Linux:**
  ```bash
  ./mvnw clean javafx:run
  ```

Or with Maven installed globally:

```bash
mvn clean javafx:run
```

### 2. Run the Console Application

Compile the project and launch `BankApp`:

```bash
mvn compile
java -cp target/classes com.example.b202_advance_programming.BankApp
```

*(On Windows without global Maven, use `.\mvnw.cmd compile` first.)*

### 3. Run in IntelliJ IDEA

1. Open the project folder as a **Maven** project.
2. Run `BankAppGUI` for the desktop GUI, or `BankApp` for the console menu.

---

## Operations Overview

Both the **Console Menu (`1–8`)** and the **JavaFX Sidebar** support the same core operations:

| # | Operation | Authentication Required | Description |
| :-: | :--- | :-: | :--- |
| 1 | **Create New Account** | No | Registers a holder name, PIN, password, and opening balance; assigns a `2600...` account number. |
| 2 | **Check Account Balance** | Yes | Displays account number, holder name, and current balance. |
| 3 | **Deposit / Credit Money** | No | Credits a positive amount to any valid account number. |
| 4 | **Withdraw Money** | Yes | Debits the account if the amount is valid and funds are sufficient. |
| 5 | **Transfer Money** | Yes (Sender) | Moves funds to another account and records the transfer in both histories. |
| 6 | **View Transaction History** | Yes | Lists all recorded transactions for the account in chronological order. |
| 7 | **View All Accounts (Summary)** | No | Shows a public list of account numbers and holder names. |
| 8 | **Exit** | No | Saves all accounts to `bank_data.txt` and closes the application. |

---

## Data Persistence (`bank_data.txt`)

`BankStorage` reads and writes account blocks to `bank_data.txt` in the project root using UTF-8 encoding:

```text
[ACCOUNT]
accountNumber=26001001
accountHolder=Alice
pin=1234
password=secret
balance=500.0
history=Account opened with initial balance: $500.00
[END]
```

Because both `BankApp` and `BankAppGUI` use `BankStorage`, accounts created in the console app appear in the GUI and vice versa.

---

## Known Limitations

- **Plain-Text Credentials & Storage:** PINs and passwords are stored as plain text in `bank_data.txt`. This is intended for learning purposes; production systems should hash credentials and use a database.
- **Floating-Point Currency:** Balances use `double` rather than `BigDecimal`.

---

## Additional Documentation

- [DOCUMENTATION.md](DOCUMENTATION.md) — Detailed technical breakdown of classes, methods, and GUI views.
- [CHANGELOG.md](CHANGELOG.md) — Timestamped development history and restore instructions.
- [docs/BankApp Project Documentation.pdf](docs/BankApp%20Project%20Documentation.pdf) — Printable project documentation PDF.
