# Change Log & Version Recovery History

This log records every change made to `BankApp.java` with timestamps so previous versions can be reviewed or restored. For one-command restoration, track the folder with Git (`git init && git add . && git commit -m "v1.3"`) and restore any version with `git checkout <commit-hash> -- BankApp.java`.

## [v1.9] — 2026-12-17 21:30 CET
- **Agent / Author:** Documentation + Changelog Agent
- **Summary:** Synchronized `DOCUMENTATION.md` and `CHANGELOG.md` with all current classes, methods, persistence, and GUI details.
- **Changes:** Expanded `DOCUMENTATION.md` with complete references for `BankAccount` persistence helpers (`fromSavedData()`, `toStorageLines()`), `BankStorage` (`DATA_FILE`, `generateNextAccountNumber()`, `loadAccounts()`, `saveAccounts()`, `escape()`, `unescape()`), and `BankAppGUI` + `bankapp.css` (fields, views, lifecycle, and styling), plus updated `BankApp` Option 8 exit persistence notes. No Java or CSS files were modified.
- **Files Modified:** `DOCUMENTATION.md`, `CHANGELOG.md`
- **To Restore v1.8:** Revert `DOCUMENTATION.md` to the previous 78-line version and remove the `[v1.9]` entry from `CHANGELOG.md`.

## [v1.8] — 2026-12-17 21:08 CET
- **Agent / Author:** Feature Developer + Documentation + Changelog Agent
- **Summary:** Added automatic sequential account number generation (`26001001`, `26001002`, ...).
- **Changes:** Added `BankStorage.generateNextAccountNumber()` scanning existing `2600...` account keys (starting at `1001`) so numbers never collide or reset across restarts. Removed manual account number input from account creation in both `BankApp.java` and `BankAppGUI.java`, and updated both UIs to clearly display the customer's newly assigned account number after creation. Updated `DOCUMENTATION.md`.
- **Files Modified:** `src/main/java/com/example/b202_advance_programming/BankStorage.java`, `src/main/java/com/example/b202_advance_programming/BankApp.java`, `src/main/java/com/example/b202_advance_programming/BankAppGUI.java`, `DOCUMENTATION.md`, `CHANGELOG.md`
- **To Restore v1.7:** Remove `generateNextAccountNumber()` from `BankStorage.java` and restore manual account number prompts/fields in `BankApp.java` and `BankAppGUI.java`.

## [v1.7] — 2026-12-17 20:54 CET
- **Agent / Author:** Feature Developer + Documentation + Changelog Agent
- **Summary:** Added persistent file storage (`bank_data.txt`) shared by both the console app and JavaFX GUI.
- **Changes:** Created `BankStorage.java` (`loadAccounts()`, `saveAccounts()`, escaping helpers) storing accounts and transaction histories in `bank_data.txt`. Added `fromSavedData()` and `toStorageLines()` to `BankAccount` in `BankApp.java` to restore accounts without duplicating opening log entries. Updated `BankApp.java` and `BankAppGUI.java` to load on startup and save after every account creation, deposit, withdrawal, transfer, and on exit. Updated `DOCUMENTATION.md`.
- **Files Modified:** `src/main/java/com/example/b202_advance_programming/BankStorage.java`, `src/main/java/com/example/b202_advance_programming/BankApp.java`, `src/main/java/com/example/b202_advance_programming/BankAppGUI.java`, `DOCUMENTATION.md`, `CHANGELOG.md`
- **To Restore v1.6:** Delete `BankStorage.java`, remove `fromSavedData()` / `toStorageLines()` from `BankAccount`, and replace `BankStorage.loadAccounts()` / `BankStorage.saveAccounts()` calls in `BankApp.java` and `BankAppGUI.java` with an empty `HashMap`.

## [v1.6] — 2026-12-17 20:38 CET
- **Agent / Author:** Feature Developer + Changelog Agent
- **Summary:** Fixed GUI launch targets and form layout scrolling.
- **Changes:** Wrapped the center view in `BankAppGUI.java` inside a `ScrollPane` (styled with `.content-scroll` in `bankapp.css`) and increased default window size to `880x640` so tall forms (`Create Account`, `Transfer Money`) never clip their submit buttons. Set `resultBox.setManaged(false)` when hidden in `Check Balance`. Updated `pom.xml` (`javafx-maven-plugin` `mainClass`) and `.idea/workspace.xml` (`selected="Application.BankAppGUI"`) so both Maven and IntelliJ target `BankAppGUI` instead of `HelloApplication` / console `BankApp`.
- **Files Modified:** `src/main/java/com/example/b202_advance_programming/BankAppGUI.java`, `src/main/resources/com/example/b202_advance_programming/bankapp.css`, `pom.xml`, `.idea/workspace.xml`, `CHANGELOG.md`
- **To Restore v1.5:** Remove the `ScrollPane` wrapper and `.content-scroll` CSS rule, revert window size to `840x560`, and revert `pom.xml` `mainClass` back to `HelloApplication`.

## [v1.5] — 2026-12-17 20:26 CET
- **Agent / Author:** Feature Developer + Documentation + Changelog Agent
- **Summary:** Added a basic CSS-styled JavaFX GUI (`BankAppGUI.java` and `bankapp.css`) supporting all 8 banking operations.
- **Changes:** Added `getBalance()` and `getTransactionHistory()` (defensive copy) to `BankAccount` in `BankApp.java`. Created `src/main/java/com/example/b202_advance_programming/BankAppGUI.java` with sidebar navigation for Create Account, Check Balance, Deposit, Withdraw, Transfer, Transaction History, Public Account Summary, and Exit, plus a status bar for validation feedback. Created `src/main/resources/com/example/b202_advance_programming/bankapp.css` for styling. Added `BankAppGUI` run configuration in `.idea/workspace.xml` and updated `DOCUMENTATION.md`.
- **Files Modified:** `src/main/java/com/example/b202_advance_programming/BankApp.java`, `src/main/java/com/example/b202_advance_programming/BankAppGUI.java`, `src/main/resources/com/example/b202_advance_programming/bankapp.css`, `.idea/workspace.xml`, `DOCUMENTATION.md`, `CHANGELOG.md`
- **To Restore v1.4:** Delete `BankAppGUI.java` and `bankapp.css`, remove `getBalance()` and `getTransactionHistory()` from `BankAccount`, and remove the `BankAppGUI` run configuration from `.idea/workspace.xml`.

## [v1.4] — 2026-12-17 19:40 CET
- **Agent / Author:** Feature Developer + QA & Security Reviewer + Documentation + Changelog Agent
- **Summary:** Fixed Java module boot-layer crash (`InvalidModuleDescriptorException`) and hardened numeric/password input validation.
- **Changes:** Moved `BankApp.java` into package `com.example.b202_advance_programming` (`src/main/java/com/example/b202_advance_programming/BankApp.java`) to comply with `module-info.java`. Removed unnamed-package `.class` files from `target/classes` and the root directory. Updated `.idea/workspace.xml` `MAIN_CLASS_NAME` to `com.example.b202_advance_programming.BankApp`. Added `Double.isFinite()` checks in `readDouble()` and `BankAccount` methods to reject `NaN` and `Infinity`, used `Objects.equals` for null-safe comparisons, and rejected whitespace-only passwords. Updated `DOCUMENTATION.md`.
- **Files Modified:** `src/main/java/com/example/b202_advance_programming/BankApp.java`, `.idea/workspace.xml`, `DOCUMENTATION.md`, `CHANGELOG.md`
- **To Restore v1.3:** Move `BankApp.java` back to the default package (remove the `package` statement), remove `Double.isFinite()` checks and `Objects.equals` calls, and revert `password.trim().isEmpty()` to `password.isEmpty()`.

## [v1.3] — 2026-12-17 16:20 CET
- **Agent / Author:** Feature Developer + Documentation Agent
- **Summary:** Added safe numeric input handling (`try-catch`) to prevent crashes when users type letters instead of numbers.
- **Changes:** Added `readInt()` and `readDouble()` using `parseInt` / `parseDouble` wrapped in `try-catch (NumberFormatException)`. Replaced all raw `scanner.nextInt()` and `scanner.nextDouble()` calls. Removed leftover `scanner.nextLine()` buffer clears. Created `DOCUMENTATION.md`, `AGENTS.md`, and `CHANGELOG.md`.
- **Files Modified:** `BankApp.java`, `DOCUMENTATION.md`, `AGENTS.md`, `CHANGELOG.md`
- **To Restore v1.2:** Replace `readInt` / `readDouble` calls back with `scanner.nextInt()` / `scanner.nextDouble()` followed by `scanner.nextLine()`, and delete both helper methods.

## [v1.2] — 2026-12-17
- **Agent / Author:** Feature Developer
- **Summary:** Added PIN/password authentication and per-account transaction history logging.
- **Changes:** Added `pin`, `password`, and `transactionHistory` fields to `BankAccount`. Added `authenticate()` and `printTransactionHistory()`. Updated `deposit()`, `withdraw()`, and `transfer()` to log transactions (transfers log to both accounts). Added `verifyUser()` helper to `BankApp`. Expanded menu to 8 options; restricted Options 2, 4, 5, and 6; made Option 7 a public summary hiding balances.
- **Files Modified:** `BankApp.java`
- **To Restore v1.1:** Remove `pin`, `password`, `transactionHistory`, `authenticate()`, `printTransactionHistory()`, and `verifyUser()`, and revert menu Option 6/7 to unauthenticated access.

## [v1.1] — 2026-12-17
- **Agent / Author:** Feature Developer
- **Summary:** Upgraded from single-account to multi-user banking with account-to-account transfers.
- **Changes:** Replaced single `BankAccount myAccount` with `HashMap<String, BankAccount> accounts`. Added `getAccountNumber()`, `getAccountHolder()`, and `transfer(BankAccount, double)`. Updated menu to 7 options. Added `null` checks and self-transfer prevention.
- **Files Modified:** `BankApp.java`
- **To Restore v1.0:** Replace `HashMap` with a single `BankAccount myAccount` created before the loop, remove `transfer()`, and reduce menu to 4 options.

## [v1.0] — 2026-12-17
- **Agent / Author:** Feature Developer
- **Summary:** Initial beginner-friendly single-account Bank Management System.
- **Changes:** Created `BankAccount` class with `accountHolder`, `accountNumber`, `balance`, `deposit()`, `withdraw()`, and `displayBalance()`. Created `BankApp` class with `Scanner`, `while (running)` loop, and 4-option `switch` menu.
- **Files Modified:** `BankApp.java`
