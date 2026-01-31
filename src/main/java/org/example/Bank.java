package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Bank {

    public void addAccount(Account account) {
        String sql = "INSERT INTO accounts (tckn, iban, owner_name, balance, password) VALUES (? ,?, ?, ?, ?)";
        String randomIban = generateIBAN();
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getTckn());
            stmt.setString(2, randomIban);
            stmt.setString(3, account.getAccountName());
            stmt.setDouble(4, account.getBalance());
            String hashedPassword = SecurityUtils.hashPassword(account.getPassword());
            stmt.setString(5, hashedPassword);

            stmt.executeUpdate();
            Logger.log("Account Created: " + account.getTckn() + " - " + randomIban);
            System.out.println("Account Created: " + account.getAccountName());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Account login(String tckn, String rawPassword) {
        String sql = "SELECT * FROM accounts WHERE tckn = ? AND password = ?";
        String hashedInput = SecurityUtils.hashPassword(rawPassword);

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tckn);
            stmt.setString(2, hashedInput);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String tck = rs.getString("tckn");
                String ibanFromDb = rs.getString("iban");
                String name = rs.getString("owner_name");
                double bal = rs.getDouble("balance");
                String pass = rs.getString("password");

                return new Account(tck, ibanFromDb, name, bal, pass);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateBalance(String iban, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE iban = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, newBalance);
            stmt.setString(2, iban);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addTransactionToDB(String iban, double amount, String type) {
        String sql = "INSERT INTO transactions (iban, amount, type) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, iban);
            stmt.setDouble(2, amount);
            stmt.setString(3, type);

            stmt.executeUpdate();
            Logger.log("Transaction Completed " + iban + " | Amount: " + amount + " | Type: " + type);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<String> getTransactionsFromDB(String iban) {
        List<String> historyList = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE iban = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, iban);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                double amount = rs.getDouble("amount");
                String type = rs.getString("type");
                String date = rs.getString("transaction_date");

                historyList.add(date + " | " + type + " | " + amount + " TL");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return historyList;
    }

    public Account getAccount(String iban) {
        String sql = "SELECT * FROM accounts WHERE iban = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, iban);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String tck = rs.getString("tckn");
                String ibn = rs.getString("iban");
                String name = rs.getString("owner_name");
                double bal = rs.getDouble("balance");
                String pass = rs.getString("password");

                return new Account(tck, ibn, name, bal, pass);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Generate unique IBAN that already doesn't exist in database */
    private String generateIBAN() {
        Random rand = new Random();
        String candidateIBAN = "";
        boolean isUnique = false;

        while (!isUnique) {
            int ibanNum = rand.nextInt(90000) + 10000;
            candidateIBAN = "TR" + ibanNum;

            String sql = "SELECT COUNT(*) FROM accounts WHERE iban = ?";

            try (Connection conn = DatabaseConnection.connect();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, candidateIBAN);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    int count = rs.getInt(1);
                    if (count == 0) {
                        isUnique = true;
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
                break;
            }
        }

        return candidateIBAN;
    }

    /** Handles money transfer with ACID transaction support */
    public boolean transferMoney(String senderIban, String receiverIban, double amount) {

        String checkBalanceSql = "SELECT balance FROM accounts WHERE iban = ?";
        String deductSql = "UPDATE accounts SET balance = balance - ? WHERE iban = ?";
        String addSql = "UPDATE accounts SET balance = balance + ? WHERE iban = ?";
        String logSql = "INSERT INTO transactions (iban, amount, type) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect()) {

            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkBalanceSql);
                 PreparedStatement deductStmt = conn.prepareStatement(deductSql);
                 PreparedStatement addStmt = conn.prepareStatement(addSql);
                 PreparedStatement logStmt = conn.prepareStatement(logSql)) {

                checkStmt.setString(1, senderIban);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    double currentBalance = rs.getDouble("balance");
                    if (currentBalance < amount) {
                        System.out.println("Insufficient Balance");
                        return false;
                    }
                } else {
                    return false;
                }

                deductStmt.setDouble(1, amount);
                deductStmt.setString(2, senderIban);
                deductStmt.executeUpdate();

                addStmt.setDouble(1, amount);
                addStmt.setString(2, receiverIban);
                addStmt.executeUpdate();

                logStmt.setString(1, senderIban);
                logStmt.setDouble(2, amount);
                logStmt.setString(3, "TRANSFER_SENT");
                logStmt.executeUpdate();

                logStmt.setString(1, receiverIban);
                logStmt.setDouble(2, amount);
                logStmt.setString(3, "TRANSFER_RECEIVED");
                logStmt.executeUpdate();

                conn.commit();
                Logger.log("Money Transfer: Sender " + senderIban + " -> Reciever " + receiverIban + " | Amount: " + amount);
                return true;

            } catch (SQLException e) {
                System.out.println("Error has occurred, rolling back...");
                conn.rollback();
                Logger.log("ERROR: Transfer is not successful, rolling back...");
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}