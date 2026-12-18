package com.example.b202_advance_programming;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Scanner;

class BankAccount {
    private String accountHolder;
    private String accountNumber;
    private String pin;
    private String password;
    private double balance;
    private ArrayList<String> transactionHistory;

    public BankAccount(String accountHolder, String accountNumber, String pin, String password, double initialBalance) {
        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.password = password;
        this.balance = Double.isFinite(initialBalance) ? Math.max(initialBalance, 0) : 0;
        this.transactionHistory = new ArrayList<>();
        this.transactionHistory.add(String.format("Account opened with initial balance: $%.2f", this.balance));
    }

    private BankAccount(String accountHolder, String accountNumber, String pin, String password,
                        double balance, ArrayList<String> transactionHistory) {
        this.accountHolder = accountHolder;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.password = password;
        this.balance = Double.isFinite(balance) ? Math.max(balance, 0) : 0;
        this.transactionHistory = new ArrayList<>(transactionHistory);
    }

    static BankAccount fromSavedData(String accountHolder, String accountNumber, String pin,
                                     String password, double balance, ArrayList<String> history) {
        return new BankAccount(accountHolder, accountNumber, pin, password, balance, history);
    }

    ArrayList<String> toStorageLines() {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("[ACCOUNT]");
        lines.add("accountNumber=" + BankStorage.escape(accountNumber));
        lines.add("accountHolder=" + BankStorage.escape(accountHolder));
        lines.add("pin=" + BankStorage.escape(pin));
        lines.add("password=" + BankStorage.escape(password));
        lines.add("balance=" + balance);
        for (String entry : transactionHistory) {
            lines.add("history=" + BankStorage.escape(entry));
        }
        lines.add("[END]");
        return lines;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    public ArrayList<String> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public boolean authenticate(String pin, String pass) {
        if (pin == null || pass == null) {
            return false;
        }
        return Objects.equals(this.pin, pin) && Objects.equals(this.password, pass);
    }

    public void deposit(double amount) {
        if (Double.isFinite(amount) && amount > 0) {
            balance += amount;
            transactionHistory.add(String.format("Deposited: +$%.2f | New Balance: $%.2f", amount, balance));
            System.out.printf("Successfully deposited $%.2f. New balance: $%.2f%n", amount, balance);
        } else {
            System.out.println("Error: Deposit amount must be a valid number greater than 0.");
        }
    }

    public boolean withdraw(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Error: Withdrawal amount must be a valid number greater than 0.");
            return false;
        }
        if (amount <= balance) {
            balance -= amount;
            transactionHistory.add(String.format("Withdrew: -$%.2f | New Balance: $%.2f", amount, balance));
            System.out.printf("Successfully withdrew $%.2f. New balance: $%.2f%n", amount, balance);
            return true;
        }
        System.out.println("Error: Insufficient funds for withdrawal.");
        return false;
    }

    public void transfer(BankAccount recipient, double amount) {
        if (recipient == null) {
            System.out.println("Error: Recipient account not found.");
            return;
        }
        if (recipient == this || Objects.equals(this.accountNumber, recipient.accountNumber)) {
            System.out.println("Error: Cannot transfer money to the same account.");
            return;
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Error: Transfer amount must be a valid number greater than 0.");
            return;
        }
        if (amount > this.balance) {
            System.out.println("Error: Insufficient funds for transfer.");
            return;
        }

        this.balance -= amount;
        recipient.balance += amount;

        this.transactionHistory.add(String.format(
                "Transferred -$%.2f to %s (%s) | New Balance: $%.2f",
                amount, recipient.accountHolder, recipient.accountNumber, this.balance));
        recipient.transactionHistory.add(String.format(
                "Received +$%.2f from %s (%s) | New Balance: $%.2f",
                amount, this.accountHolder, this.accountNumber, recipient.balance));

        System.out.printf("Successfully transferred $%.2f to %s (%s).%n",
                amount, recipient.accountHolder, recipient.accountNumber);
    }

    public void printTransactionHistory() {
        System.out.println("\n--- Transaction History for " + accountHolder + " (" + accountNumber + ") ---");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions recorded.");
        } else {
            for (int i = 0; i < transactionHistory.size(); i++) {
                System.out.println((i + 1) + ". " + transactionHistory.get(i));
            }
        }
    }

    public void displayDetails() {
        System.out.println("\n--- Account Details ---");
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Account Holder: " + accountHolder);
        System.out.printf("Current Balance: $%.2f%n", balance);
    }
}

public class BankApp {

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (!Double.isFinite(value)) {
                    System.out.println("Invalid input. Please enter a finite decimal number.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid decimal number.");
            }
        }
    }

    private static boolean verifyUser(Scanner scanner, BankAccount account) {
        if (account == null) {
            System.out.println("Error: Account not found.");
            return false;
        }
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (account.authenticate(pin, password)) {
            return true;
        }
        System.out.println("Error: Authentication failed. Invalid PIN or password.");
        return false;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HashMap<String, BankAccount> accounts = BankStorage.loadAccounts();
        boolean running = true;

        System.out.println("========================================");
        System.out.println("   Welcome to Bank Management System    ");
        System.out.println("========================================");

        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Create New Account");
            System.out.println("2. Check Account Balance");
            System.out.println("3. Deposit / Credit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. View Transaction History");
            System.out.println("7. View All Accounts (Summary)");
            System.out.println("8. Exit");

            int choice = readInt(scanner, "Choose an option (1-8): ");

            switch (choice) {
                case 1:
                    System.out.print("Enter Account Holder Name: ");
                    String holder = scanner.nextLine().trim();
                    if (holder.isEmpty()) {
                        System.out.println("Error: Account holder name cannot be empty.");
                        break;
                    }

                    System.out.print("Set PIN: ");
                    String pin = scanner.nextLine().trim();
                    if (pin.isEmpty()) {
                        System.out.println("Error: PIN cannot be empty.");
                        break;
                    }

                    System.out.print("Set Password: ");
                    String password = scanner.nextLine();
                    if (password.trim().isEmpty()) {
                        System.out.println("Error: Password cannot be empty.");
                        break;
                    }

                    double initialBalance = readDouble(scanner, "Enter initial balance: ");
                    if (initialBalance < 0) {
                        System.out.println("Note: Negative initial balance is not allowed. Setting opening balance to $0.00.");
                    }

                    String accNum = BankStorage.generateNextAccountNumber(accounts);
                    BankAccount newAccount = new BankAccount(holder, accNum, pin, password, initialBalance);
                    accounts.put(accNum, newAccount);
                    BankStorage.saveAccounts(accounts);
                    System.out.println("Account created successfully for " + holder + "!");
                    System.out.println("Your new Account Number is: " + accNum);
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    String checkAccNum = scanner.nextLine().trim();
                    BankAccount checkAcc = accounts.get(checkAccNum);
                    if (verifyUser(scanner, checkAcc)) {
                        checkAcc.displayDetails();
                    }
                    break;

                case 3:
                    System.out.print("Enter Account Number to credit: ");
                    String depositAccNum = scanner.nextLine().trim();
                    BankAccount depositAcc = accounts.get(depositAccNum);
                    if (depositAcc == null) {
                        System.out.println("Error: Account not found.");
                        break;
                    }
                    double depositAmount = readDouble(scanner, "Enter deposit amount: ");
                    depositAcc.deposit(depositAmount);
                    BankStorage.saveAccounts(accounts);
                    break;

                case 4:
                    System.out.print("Enter Account Number: ");
                    String withdrawAccNum = scanner.nextLine().trim();
                    BankAccount withdrawAcc = accounts.get(withdrawAccNum);
                    if (verifyUser(scanner, withdrawAcc)) {
                        double withdrawAmount = readDouble(scanner, "Enter withdrawal amount: ");
                        if (withdrawAcc.withdraw(withdrawAmount)) {
                            BankStorage.saveAccounts(accounts);
                        }
                    }
                    break;

                case 5:
                    System.out.print("Enter Sender Account Number: ");
                    String senderAccNum = scanner.nextLine().trim();
                    BankAccount senderAcc = accounts.get(senderAccNum);
                    if (!verifyUser(scanner, senderAcc)) {
                        break;
                    }

                    System.out.print("Enter Recipient Account Number: ");
                    String recipientAccNum = scanner.nextLine().trim();
                    if (recipientAccNum.equals(senderAccNum)) {
                        System.out.println("Error: Cannot transfer money to your own account.");
                        break;
                    }

                    BankAccount recipientAcc = accounts.get(recipientAccNum);
                    if (recipientAcc == null) {
                        System.out.println("Error: Recipient account not found.");
                        break;
                    }

                    double transferAmount = readDouble(scanner, "Enter transfer amount: ");
                    senderAcc.transfer(recipientAcc, transferAmount);
                    BankStorage.saveAccounts(accounts);
                    break;

                case 6:
                    System.out.print("Enter Account Number: ");
                    String historyAccNum = scanner.nextLine().trim();
                    BankAccount historyAcc = accounts.get(historyAccNum);
                    if (verifyUser(scanner, historyAcc)) {
                        historyAcc.printTransactionHistory();
                    }
                    break;

                case 7:
                    System.out.println("\n--- All Accounts (Public Summary) ---");
                    if (accounts.isEmpty()) {
                        System.out.println("No accounts registered yet.");
                    } else {
                        for (BankAccount acc : accounts.values()) {
                            System.out.println("Account Number: " + acc.getAccountNumber()
                                    + " | Account Holder: " + acc.getAccountHolder());
                        }
                    }
                    break;

                case 8:
                    BankStorage.saveAccounts(accounts);
                    running = false;
                    System.out.println("Thank you for using Bank Management System. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose a number between 1 and 8.");
                    break;
            }
        }

        scanner.close();
    }
}
