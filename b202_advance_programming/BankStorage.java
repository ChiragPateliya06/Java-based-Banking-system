package com.example.b202_advance_programming;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Handles loading and saving BankAccount data to bank_data.txt.
 */
class BankStorage {

    static final String DATA_FILE = "bank_data.txt";
    private static final String ACCOUNT_PREFIX = "2600";
    private static final long STARTING_SEQUENCE = 1000L;

    static String generateNextAccountNumber(HashMap<String, BankAccount> accounts) {
        long maxSuffix = STARTING_SEQUENCE;
        for (String key : accounts.keySet()) {
            if (key != null && key.startsWith(ACCOUNT_PREFIX)) {
                String suffixStr = key.substring(ACCOUNT_PREFIX.length());
                try {
                    long suffix = Long.parseLong(suffixStr);
                    if (suffix > maxSuffix) {
                        maxSuffix = suffix;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        long nextSuffix = maxSuffix + 1;
        String candidate = ACCOUNT_PREFIX + nextSuffix;
        while (accounts.containsKey(candidate)) {
            nextSuffix++;
            candidate = ACCOUNT_PREFIX + nextSuffix;
        }
        return candidate;
    }

    static HashMap<String, BankAccount> loadAccounts() {
        HashMap<String, BankAccount> accounts = new HashMap<>();
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return accounts;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean inBlock = false;
            String accNum = null;
            String holder = null;
            String pin = null;
            String password = null;
            double balance = 0;
            ArrayList<String> history = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                if (line.equals("[ACCOUNT]")) {
                    inBlock = true;
                    accNum = null;
                    holder = null;
                    pin = null;
                    password = null;
                    balance = 0;
                    history = new ArrayList<>();
                } else if (line.equals("[END]") && inBlock) {
                    if (accNum != null && !accNum.isEmpty()
                            && holder != null && pin != null && password != null) {
                        BankAccount acc = BankAccount.fromSavedData(
                                holder, accNum, pin, password, balance, history);
                        accounts.putIfAbsent(accNum, acc);
                    }
                    inBlock = false;
                } else if (inBlock) {
                    int eqIndex = line.indexOf('=');
                    if (eqIndex <= 0) {
                        continue;
                    }
                    String key = line.substring(0, eqIndex);
                    String val = line.substring(eqIndex + 1);
                    switch (key) {
                        case "accountNumber":
                            accNum = unescape(val);
                            break;
                        case "accountHolder":
                            holder = unescape(val);
                            break;
                        case "pin":
                            pin = unescape(val);
                            break;
                        case "password":
                            password = unescape(val);
                            break;
                        case "balance":
                            try {
                                double parsed = Double.parseDouble(val.trim());
                                balance = Double.isFinite(parsed) ? Math.max(parsed, 0) : 0;
                            } catch (NumberFormatException ignored) {
                                balance = 0;
                            }
                            break;
                        case "history":
                            history.add(unescape(val));
                            break;
                        default:
                            break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not read " + DATA_FILE + ": " + e.getMessage());
        }

        return accounts;
    }

    static void saveAccounts(HashMap<String, BankAccount> accounts) {
        Path path = Paths.get(DATA_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (BankAccount account : accounts.values()) {
                for (String line : account.toStorageLines()) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save to " + DATA_FILE + ": " + e.getMessage());
        }
    }

    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    static String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (next == 'n') {
                    sb.append('\n');
                    i++;
                    continue;
                } else if (next == '\\') {
                    sb.append('\\');
                    i++;
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }
}
