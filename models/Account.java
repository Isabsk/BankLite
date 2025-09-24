package models;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.InputMismatchException;
import java.util.Scanner;
import models.dataObj.UserObj;

public class Account {
    private Connection conn;
    private Scanner sc;

    public Account(Connection conn, Scanner sc) {
        this.conn = conn;
        this.sc = sc;
    }

    public boolean noAccount(UserObj userData) {
        String query = "SELECT * FROM account WHERE user_id = ?";
        try {
            PreparedStatement preparedStatement = conn.prepareStatement(query);
            preparedStatement.setInt(1, userData.getId());
            ResultSet resultSet = preparedStatement.executeQuery();
            return !resultSet.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }

    public void createAccount(UserObj userData) {
        try {
            System.out.print("Enter the initial amount: ");
            double initialAmount = sc.nextDouble();
            String query = "INSERT INTO account(user_id, balance) VALUES(?, ?)";
            PreparedStatement preparedStatement = conn.prepareStatement(query);
            preparedStatement.setInt(1, userData.getId());
            preparedStatement.setDouble(2, initialAmount);
            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Account Created Successfully!");
            } else {
                System.out.println("Account Creation Failed!");
            }
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid input type. Please enter a number.");
            sc.nextLine();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void showAccount(UserObj userData) {
        String query = "SELECT * FROM account WHERE user_id = ?";
        try {
            PreparedStatement preparedStatement = conn.prepareStatement(query);
            preparedStatement.setInt(1, userData.getId());
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Accounts:");
            while (resultSet.next()) {
                System.out.println("  + Account Number: " + resultSet.getInt("account_id") + " | Status: " + resultSet.getString("status") + " | Balance: ₹" + resultSet.getDouble("balance"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void makeDeposit(UserObj userData) {
        try {
            System.out.print("Enter the account number: ");
            int accountId = sc.nextInt();
            System.out.print("Enter the deposit amount: ");
            BigDecimal amount = sc.nextBigDecimal();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Error: Please deposit an amount greater than '0'!");
                return;
            }

            String checkAccountQuery = "SELECT * FROM account WHERE account_id = ? AND user_id = ?";
            PreparedStatement checkStatement = conn.prepareStatement(checkAccountQuery);
            checkStatement.setInt(1, accountId);
            checkStatement.setInt(2, userData.getId());
            ResultSet rs = checkStatement.executeQuery();

            if (rs.next()) {
                conn.setAutoCommit(false);
                BigDecimal currentBalance = rs.getBigDecimal("balance");
                BigDecimal newBalance = currentBalance.add(amount);

                String updateQuery = "UPDATE account SET balance = ? WHERE account_id = ?";
                PreparedStatement updateStatement = conn.prepareStatement(updateQuery);
                updateStatement.setBigDecimal(1, newBalance);
                updateStatement.setInt(2, accountId);
                updateStatement.executeUpdate();

                String transactionQuery = "INSERT INTO transaction(account_id, transaction_type, amount, total_amount) VALUES(?, ?, ?, ?)";
                PreparedStatement transactionStatement = conn.prepareStatement(transactionQuery);
                transactionStatement.setInt(1, accountId);
                transactionStatement.setString(2, "DEBIT");
                transactionStatement.setBigDecimal(3, amount);
                transactionStatement.setBigDecimal(4, newBalance);
                transactionStatement.executeUpdate();

                conn.commit();
                System.out.println("₹" + amount + " - Amount Debited Successfully into - " + accountId + " account");
                System.out.println("[ Total Balance : ₹" + newBalance + " ]");

            } else {
                System.out.println("Error: Please enter a valid account number!");
            }
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid input type.");
            sc.nextLine();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void makeWithdrawl(UserObj userData) {
        try {
            System.out.print("Enter the account number: ");
            int accountId = sc.nextInt();
            System.out.print("Enter the withdrawal amount: ");
            BigDecimal amount = sc.nextBigDecimal();

            String checkAccountQuery = "SELECT * FROM account WHERE account_id = ? AND user_id = ?";
            PreparedStatement checkStatement = conn.prepareStatement(checkAccountQuery);
            checkStatement.setInt(1, accountId);
            checkStatement.setInt(2, userData.getId());
            ResultSet rs = checkStatement.executeQuery();

            if (rs.next()) {
                BigDecimal currentBalance = rs.getBigDecimal("balance");
                if (amount.compareTo(currentBalance) > 0) {
                    System.out.println("Error: Insufficient balance!");
                    return;
                }

                conn.setAutoCommit(false);
                BigDecimal newBalance = currentBalance.subtract(amount);

                String updateQuery = "UPDATE account SET balance = ? WHERE account_id = ?";
                PreparedStatement updateStatement = conn.prepareStatement(updateQuery);
                updateStatement.setBigDecimal(1, newBalance);
                updateStatement.setInt(2, accountId);
                updateStatement.executeUpdate();

                String transactionQuery = "INSERT INTO transaction(account_id, transaction_type, amount, total_amount) VALUES(?, ?, ?, ?)";
                PreparedStatement transactionStatement = conn.prepareStatement(transactionQuery);
                transactionStatement.setInt(1, accountId);
                transactionStatement.setString(2, "CREDIT");
                transactionStatement.setBigDecimal(3, amount);
                transactionStatement.setBigDecimal(4, newBalance);
                transactionStatement.executeUpdate();

                conn.commit();
                System.out.println("₹" + amount + " - Amount Withdrawal Successful from - " + accountId + " account");
                System.out.println("[ Total Balance : ₹" + newBalance + " ]");

            } else {
                System.out.println("Error: Please enter a valid account number!");
            }
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid input type.");
            sc.nextLine();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void makeTransfer(UserObj userData) {
        try {
            System.out.print("Enter your account number: ");
            int senderAccountId = sc.nextInt();
            System.out.print("Enter receiver's account number: ");
            int receiverAccountId = sc.nextInt();
            System.out.print("Enter the transfer amount: ");
            BigDecimal amount = sc.nextBigDecimal();

            if (senderAccountId == receiverAccountId) {
                System.out.println("You can't transfer money to the same account.");
                return;
            }

            String checkSenderQuery = "SELECT * FROM account WHERE account_id = ? AND user_id = ?";
            PreparedStatement checkSenderStatement = conn.prepareStatement(checkSenderQuery);
            checkSenderStatement.setInt(1, senderAccountId);
            checkSenderStatement.setInt(2, userData.getId());
            ResultSet senderRs = checkSenderStatement.executeQuery();

            String checkReceiverQuery = "SELECT * FROM account WHERE account_id = ?";
            PreparedStatement checkReceiverStatement = conn.prepareStatement(checkReceiverQuery);
            checkReceiverStatement.setInt(1, receiverAccountId);
            ResultSet receiverRs = checkReceiverStatement.executeQuery();

            if (senderRs.next() && receiverRs.next()) {
                BigDecimal senderBalance = senderRs.getBigDecimal("balance");
                if (amount.compareTo(senderBalance) > 0) {
                    System.out.println("Error: Insufficient balance!");
                    return;
                }
                
                BigDecimal receiverBalance = receiverRs.getBigDecimal("balance");
                
                conn.setAutoCommit(false);

                // Debit from sender
                BigDecimal newSenderBalance = senderBalance.subtract(amount);
                String updateSenderQuery = "UPDATE account SET balance = ? WHERE account_id = ?";
                PreparedStatement updateSenderStatement = conn.prepareStatement(updateSenderQuery);
                updateSenderStatement.setBigDecimal(1, newSenderBalance);
                updateSenderStatement.setInt(2, senderAccountId);
                updateSenderStatement.executeUpdate();
                
                // Credit to receiver
                BigDecimal newReceiverBalance = receiverBalance.add(amount);
                String updateReceiverQuery = "UPDATE account SET balance = ? WHERE account_id = ?";
                PreparedStatement updateReceiverStatement = conn.prepareStatement(updateReceiverQuery);
                updateReceiverStatement.setBigDecimal(1, newReceiverBalance);
                updateReceiverStatement.setInt(2, receiverAccountId);
                updateReceiverStatement.executeUpdate();

                // Record transactions
                String senderTransactionQuery = "INSERT INTO transaction(account_id, related_account_id, transaction_type, amount, total_amount) VALUES(?, ?, ?, ?, ?)";
                PreparedStatement senderTransactionStatement = conn.prepareStatement(senderTransactionQuery);
                senderTransactionStatement.setInt(1, senderAccountId);
                senderTransactionStatement.setInt(2, receiverAccountId);
                senderTransactionStatement.setString(3, "TRANSFER_OUT");
                senderTransactionStatement.setBigDecimal(4, amount);
                senderTransactionStatement.setBigDecimal(5, newSenderBalance);
                senderTransactionStatement.executeUpdate();
                
                String receiverTransactionQuery = "INSERT INTO transaction(account_id, related_account_id, transaction_type, amount, total_amount) VALUES(?, ?, ?, ?, ?)";
                PreparedStatement receiverTransactionStatement = conn.prepareStatement(receiverTransactionQuery);
                receiverTransactionStatement.setInt(1, receiverAccountId);
                receiverTransactionStatement.setInt(2, senderAccountId);
                receiverTransactionStatement.setString(3, "TRANSFER_IN");
                receiverTransactionStatement.setBigDecimal(4, amount);
                receiverTransactionStatement.setBigDecimal(5, newReceiverBalance);
                receiverTransactionStatement.executeUpdate();

                conn.commit();

                System.out.println("₹" + amount + " - Amount Transfer Successful from - " + senderAccountId + " account to - " + receiverAccountId);
                System.out.println("[ Total Balance in " + senderAccountId + " account : ₹" + newSenderBalance + " ]");

            } else {
                System.out.println("Error: Invalid account number(s).");
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid input type.");
            sc.nextLine();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void showTransactions(UserObj userData) {
        String query = "SELECT t.* FROM transaction t JOIN account a ON t.account_id = a.account_id WHERE a.user_id = ? ORDER BY t.created_at DESC";
        try {
            PreparedStatement preparedStatement = conn.prepareStatement(query);
            preparedStatement.setInt(1, userData.getId());
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Transaction History:");
            while (resultSet.next()) {
                int accountId = resultSet.getInt("account_id");
                String type = resultSet.getString("transaction_type");
                BigDecimal amount = resultSet.getBigDecimal("amount");
                BigDecimal finalAmount = resultSet.getBigDecimal("total_amount");
                Timestamp timestamp = resultSet.getTimestamp("created_at");

                System.out.print("+ Account Number: " + accountId + " | Type: " + type + " | Amount: ₹" + amount + " | Final Amount: ₹" + finalAmount + " | At: " + timestamp);
                
                if (type.equals("TRANSFER_OUT") || type.equals("TRANSFER_IN")) {
                    System.out.println(" | Related Account: " + resultSet.getInt("related_account_id"));
                } else {
                    System.out.println();
                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}