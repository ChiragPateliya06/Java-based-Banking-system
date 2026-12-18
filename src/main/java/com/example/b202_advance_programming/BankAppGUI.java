package com.example.b202_advance_programming;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

public class BankAppGUI extends Application {

    private final HashMap<String, BankAccount> accounts = BankStorage.loadAccounts();
    private final StackPane contentHolder = new StackPane();
    private final Label statusLabel = new Label("Ready. Create an account or choose an operation.");
    private final ArrayList<Button> navButtons = new ArrayList<>();

    private ListView<String> accountsSummaryList;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        root.setTop(createHeader());
        root.setLeft(createSidebar());

        contentHolder.getStyleClass().add("content-area");
        ScrollPane scrollPane = new ScrollPane(contentHolder);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("content-scroll");
        root.setCenter(scrollPane);
        root.setBottom(createStatusBar());

        showCreateAccountView();

        Scene scene = new Scene(root, 880, 640);
        URL cssUrl = getClass().getResource("bankapp.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Bank Management System");
        stage.setMinWidth(760);
        stage.setMinHeight(540);
        stage.setOnCloseRequest(e -> BankStorage.saveAccounts(accounts));
        stage.setScene(scene);
        stage.show();
    }

    private HBox createHeader() {
        Label title = new Label("Bank Management System");
        title.getStyleClass().add("header-title");

        Label subtitle = new Label("Multi-User Banking (JavaFX + CSS)");
        subtitle.getStyleClass().add("header-subtitle");

        VBox titleBox = new VBox(2, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exitBtn = new Button("Exit");
        exitBtn.getStyleClass().add("exit-btn");
        exitBtn.setOnAction(e -> {
            BankStorage.saveAccounts(accounts);
            Platform.exit();
        });

        HBox header = new HBox(12, titleBox, spacer, exitBtn);
        header.getStyleClass().add("header-bar");
        return header;
    }

    private VBox createSidebar() {
        Label menuLabel = new Label("OPERATIONS");
        menuLabel.getStyleClass().add("sidebar-label");

        Button createBtn = createNavButton("1. Create Account", this::showCreateAccountView);
        Button balanceBtn = createNavButton("2. Check Balance", this::showCheckBalanceView);
        Button depositBtn = createNavButton("3. Deposit / Credit", this::showDepositView);
        Button withdrawBtn = createNavButton("4. Withdraw Money", this::showWithdrawView);
        Button transferBtn = createNavButton("5. Transfer Money", this::showTransferView);
        Button historyBtn = createNavButton("6. Transaction History", this::showHistoryView);
        Button summaryBtn = createNavButton("7. View All Accounts", this::showSummaryView);

        setActiveNav(createBtn);

        VBox sidebar = new VBox(menuLabel, createBtn, balanceBtn, depositBtn, withdrawBtn, transferBtn, historyBtn, summaryBtn);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button createNavButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-btn");
        btn.setOnAction(e -> {
            setActiveNav(btn);
            action.run();
        });
        navButtons.add(btn);
        return btn;
    }

    private void setActiveNav(Button active) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("nav-btn-active");
        }
        active.getStyleClass().add("nav-btn-active");
    }

    private HBox createStatusBar() {
        statusLabel.getStyleClass().add("status-neutral");
        HBox bar = new HBox(statusLabel);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    private void setStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-neutral", "status-success", "status-error");
        statusLabel.getStyleClass().add(success ? "status-success" : "status-error");
    }

    private void setView(Node node) {
        contentHolder.getChildren().setAll(node);
    }

    private Double parseFiniteDouble(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BankAccount authenticateAccount(String accNum, String pin, String password) {
        BankAccount account = accounts.get(accNum.trim());
        if (account == null) {
            setStatus("Error: Account not found.", false);
            return null;
        }
        if (!account.authenticate(pin.trim(), password)) {
            setStatus("Error: Authentication failed. Invalid PIN or password.", false);
            return null;
        }
        return account;
    }

    private VBox createCard(String titleText, String descText) {
        Label title = new Label(titleText);
        title.getStyleClass().add("card-title");
        Label desc = new Label(descText);
        desc.getStyleClass().add("card-desc");

        VBox card = new VBox(10, title, desc);
        card.getStyleClass().add("card");
        return card;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void showCreateAccountView() {
        VBox card = createCard("Create New Account",
                "Account numbers are auto-generated in the 2600... series (26001001, 26001002, ...).");

        TextField holderField = new TextField();
        holderField.setPromptText("Full name");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        TextField balanceField = new TextField();
        balanceField.setPromptText("Initial balance (e.g. 500.00)");

        Label createdTitle = new Label("Account Created Successfully!");
        createdTitle.getStyleClass().add("field-label");
        Label createdHolderLabel = new Label("Account Holder: -");
        Label createdAccNumLabel = new Label("Account Number: -");
        createdAccNumLabel.getStyleClass().add("balance-value");

        VBox createdBox = new VBox(4, createdTitle, createdHolderLabel, createdAccNumLabel);
        createdBox.getStyleClass().add("info-box");
        createdBox.setVisible(false);
        createdBox.setManaged(false);

        Button submitBtn = new Button("Create Account");
        submitBtn.getStyleClass().add("primary-btn");
        submitBtn.setOnAction(e -> {
            String holder = holderField.getText().trim();
            String pin = pinField.getText().trim();
            String password = passField.getText();

            if (holder.isEmpty()) {
                setStatus("Error: Account holder name cannot be empty.", false);
                return;
            }
            if (pin.isEmpty()) {
                setStatus("Error: PIN cannot be empty.", false);
                return;
            }
            if (password.trim().isEmpty()) {
                setStatus("Error: Password cannot be empty.", false);
                return;
            }

            Double initialBalance = parseFiniteDouble(balanceField.getText());
            if (initialBalance == null) {
                setStatus("Error: Please enter a valid finite initial balance.", false);
                return;
            }

            String accNum = BankStorage.generateNextAccountNumber(accounts);
            BankAccount newAccount = new BankAccount(holder, accNum, pin, password, initialBalance);
            accounts.put(accNum, newAccount);
            BankStorage.saveAccounts(accounts);

            createdHolderLabel.setText("Account Holder: " + holder);
            createdAccNumLabel.setText("Your Account Number: " + accNum);
            createdBox.setVisible(true);
            createdBox.setManaged(true);

            String note = initialBalance < 0 ? " (Negative balance clamped to $0.00)" : "";
            setStatus("Account created for " + holder + "! Your Account Number is: " + accNum + note, true);

            holderField.clear();
            pinField.clear();
            passField.clear();
            balanceField.clear();
        });

        card.getChildren().addAll(
                fieldLabel("Account Holder Name"), holderField,
                fieldLabel("PIN"), pinField,
                fieldLabel("Password"), passField,
                fieldLabel("Initial Balance ($)"), balanceField,
                submitBtn,
                createdBox
        );
        setView(card);
    }

    private void showCheckBalanceView() {
        VBox card = createCard("Check Account Balance", "Authentication required to view full account details.");

        TextField accNumField = new TextField();
        accNumField.setPromptText("Account number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Label resultHolder = new Label("Holder: -");
        Label resultAccNum = new Label("Account Number: -");
        Label resultBalance = new Label("$0.00");
        resultBalance.getStyleClass().add("balance-value");

        VBox resultBox = new VBox(4, resultAccNum, resultHolder, resultBalance);
        resultBox.getStyleClass().add("info-box");
        resultBox.setVisible(false);
        resultBox.setManaged(false);

        Button checkBtn = new Button("Check Balance");
        checkBtn.getStyleClass().add("primary-btn");
        checkBtn.setOnAction(e -> {
            BankAccount account = authenticateAccount(accNumField.getText(), pinField.getText(), passField.getText());
            if (account == null) {
                resultBox.setVisible(false);
                resultBox.setManaged(false);
                return;
            }
            resultAccNum.setText("Account Number: " + account.getAccountNumber());
            resultHolder.setText("Account Holder: " + account.getAccountHolder());
            resultBalance.setText(String.format("Current Balance: $%.2f", account.getBalance()));
            resultBox.setVisible(true);
            resultBox.setManaged(true);
            setStatus("Balance retrieved for " + account.getAccountNumber() + ".", true);
        });

        card.getChildren().addAll(
                fieldLabel("Account Number"), accNumField,
                fieldLabel("PIN"), pinField,
                fieldLabel("Password"), passField,
                checkBtn,
                resultBox
        );
        setView(card);
    }

    private void showDepositView() {
        VBox card = createCard("Deposit / Credit Money", "Anyone can credit an existing account number.");

        TextField accNumField = new TextField();
        accNumField.setPromptText("Recipient account number");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount to deposit");

        Button depositBtn = new Button("Deposit Money");
        depositBtn.getStyleClass().add("primary-btn");
        depositBtn.setOnAction(e -> {
            BankAccount account = accounts.get(accNumField.getText().trim());
            if (account == null) {
                setStatus("Error: Account not found.", false);
                return;
            }
            Double amount = parseFiniteDouble(amountField.getText());
            if (amount == null || amount <= 0) {
                setStatus("Error: Deposit amount must be a valid number greater than 0.", false);
                return;
            }
            account.deposit(amount);
            BankStorage.saveAccounts(accounts);
            setStatus(String.format("Deposited $%.2f into %s. New balance: $%.2f",
                    amount, account.getAccountNumber(), account.getBalance()), true);
            amountField.clear();
        });

        card.getChildren().addAll(
                fieldLabel("Account Number"), accNumField,
                fieldLabel("Deposit Amount ($)"), amountField,
                depositBtn
        );
        setView(card);
    }

    private void showWithdrawView() {
        VBox card = createCard("Withdraw Money", "Authentication and sufficient funds are required.");

        TextField accNumField = new TextField();
        accNumField.setPromptText("Account number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount to withdraw");

        Button withdrawBtn = new Button("Withdraw Money");
        withdrawBtn.getStyleClass().add("primary-btn");
        withdrawBtn.setOnAction(e -> {
            BankAccount account = authenticateAccount(accNumField.getText(), pinField.getText(), passField.getText());
            if (account == null) {
                return;
            }
            Double amount = parseFiniteDouble(amountField.getText());
            if (amount == null || amount <= 0) {
                setStatus("Error: Withdrawal amount must be a valid number greater than 0.", false);
                return;
            }
            if (account.withdraw(amount)) {
                BankStorage.saveAccounts(accounts);
                setStatus(String.format("Withdrew $%.2f from %s. New balance: $%.2f",
                        amount, account.getAccountNumber(), account.getBalance()), true);
                amountField.clear();
            } else {
                setStatus("Error: Insufficient funds for withdrawal.", false);
            }
        });

        card.getChildren().addAll(
                fieldLabel("Account Number"), accNumField,
                fieldLabel("PIN"), pinField,
                fieldLabel("Password"), passField,
                fieldLabel("Withdrawal Amount ($)"), amountField,
                withdrawBtn
        );
        setView(card);
    }

    private void showTransferView() {
        VBox card = createCard("Transfer Money", "Sender authentication required. Prevents self-transfers and missing recipients.");

        TextField senderField = new TextField();
        senderField.setPromptText("Sender account number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Sender PIN");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Sender Password");

        TextField recipientField = new TextField();
        recipientField.setPromptText("Recipient account number");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount to transfer");

        Button transferBtn = new Button("Transfer Money");
        transferBtn.getStyleClass().add("primary-btn");
        transferBtn.setOnAction(e -> {
            BankAccount sender = authenticateAccount(senderField.getText(), pinField.getText(), passField.getText());
            if (sender == null) {
                return;
            }
            String recipientAccNum = recipientField.getText().trim();
            if (recipientAccNum.equals(sender.getAccountNumber())) {
                setStatus("Error: Cannot transfer money to your own account.", false);
                return;
            }
            BankAccount recipient = accounts.get(recipientAccNum);
            if (recipient == null) {
                setStatus("Error: Recipient account not found.", false);
                return;
            }
            Double amount = parseFiniteDouble(amountField.getText());
            if (amount == null || amount <= 0) {
                setStatus("Error: Transfer amount must be a valid number greater than 0.", false);
                return;
            }
            if (amount > sender.getBalance()) {
                setStatus("Error: Insufficient funds for transfer.", false);
                return;
            }

            sender.transfer(recipient, amount);
            BankStorage.saveAccounts(accounts);
            setStatus(String.format("Transferred $%.2f from %s to %s.",
                    amount, sender.getAccountNumber(), recipient.getAccountNumber()), true);
            amountField.clear();
        });

        card.getChildren().addAll(
                fieldLabel("Sender Account Number"), senderField,
                fieldLabel("Sender PIN"), pinField,
                fieldLabel("Sender Password"), passField,
                fieldLabel("Recipient Account Number"), recipientField,
                fieldLabel("Transfer Amount ($)"), amountField,
                transferBtn
        );
        setView(card);
    }

    private void showHistoryView() {
        VBox card = createCard("View Transaction History", "Authentication required to view chronological account logs.");

        TextField accNumField = new TextField();
        accNumField.setPromptText("Account number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        ListView<String> historyList = new ListView<>();
        historyList.setPrefHeight(200);
        VBox.setVgrow(historyList, Priority.ALWAYS);

        Button viewBtn = new Button("Load Transaction History");
        viewBtn.getStyleClass().add("primary-btn");
        viewBtn.setOnAction(e -> {
            historyList.getItems().clear();
            BankAccount account = authenticateAccount(accNumField.getText(), pinField.getText(), passField.getText());
            if (account == null) {
                return;
            }
            ArrayList<String> entries = account.getTransactionHistory();
            if (entries.isEmpty()) {
                historyList.getItems().add("No transactions recorded.");
            } else {
                for (int i = 0; i < entries.size(); i++) {
                    historyList.getItems().add((i + 1) + ". " + entries.get(i));
                }
            }
            setStatus("Loaded " + entries.size() + " transaction(s) for " + account.getAccountNumber() + ".", true);
        });

        card.getChildren().addAll(
                fieldLabel("Account Number"), accNumField,
                fieldLabel("PIN"), pinField,
                fieldLabel("Password"), passField,
                viewBtn,
                historyList
        );
        setView(card);
    }

    private void showSummaryView() {
        VBox card = createCard("All Accounts (Public Summary)", "Public list displaying account numbers and holder names only.");

        accountsSummaryList = new ListView<>();
        accountsSummaryList.setPrefHeight(280);
        VBox.setVgrow(accountsSummaryList, Priority.ALWAYS);
        refreshSummaryList();

        Button refreshBtn = new Button("Refresh Summary");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setOnAction(e -> {
            refreshSummaryList();
            setStatus("Account summary refreshed (" + accounts.size() + " account(s)).", true);
        });

        HBox actions = new HBox(refreshBtn);
        actions.setPadding(new Insets(4, 0, 0, 0));

        card.getChildren().addAll(accountsSummaryList, actions);
        setView(card);
    }

    private void refreshSummaryList() {
        accountsSummaryList.getItems().clear();
        if (accounts.isEmpty()) {
            accountsSummaryList.getItems().add("No accounts registered yet.");
        } else {
            for (BankAccount acc : accounts.values()) {
                accountsSummaryList.getItems().add(
                        "Account Number: " + acc.getAccountNumber() + "  |  Account Holder: " + acc.getAccountHolder()
                );
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
