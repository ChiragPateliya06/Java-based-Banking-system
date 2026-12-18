# Java-based Banking System

A multi-user **Bank Management System** built in Java with both a **JavaFX desktop GUI** and a **console interface**, using local file storage (`bank_data.txt`).

## Features

- **Create Account:** Auto-generates sequential account numbers (`26001001`, `26001002`, ...) protected by a PIN and password.
- **Check Balance:** Authenticated view of account holder details and current balance.
- **Deposit & Withdraw:** Validates positive amounts and checks funds before withdrawals.
- **Money Transfer:** Authenticated transfers between accounts with self-transfer protection.
- **Transaction History:** Chronological log saved per account.
- **Public Summary:** Lists account numbers and holder names without exposing balances.
- **Persistent Storage:** Automatically saves and loads all accounts via `bank_data.txt`.

## Files (`code/`)

- `BankApp.java` — `BankAccount` model and console menu
- `BankAppGUI.java` — JavaFX desktop application
- `BankStorage.java` — File persistence and account ID generator
- `bankapp.css` — Stylesheet for the JavaFX interface
- `module-info.java` — Java module configuration

## Run

Run `BankAppGUI` (JavaFX GUI) or `BankApp` (Console) in your IDE with JavaFX 17+ configured.
