package com.atmsystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ATM {

    static Connection con;
    static JFrame frame;
    static JButton startBtn;
    static String currentCard;
    static String currentName;
    static int currentId;
    static String currentAccType;
    static double currentBalance;

    public static void main(String[] args) {
        // --- Main Window Setup ---
        frame = new JFrame("Bank of NDUB ATM System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setResizable(false);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(Color.LIGHT_GRAY);
        frame.setLocationRelativeTo(null);

        // --- Header ---
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        header.setBackground(Color.LIGHT_GRAY);
        JLabel title = new JLabel("Bank of NDUB ATM");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.DARK_GRAY);
        header.add(title);
        frame.add(header, BorderLayout.NORTH);

        // --- Center panel---
        JPanel center = new JPanel();
        center.setBackground(Color.LIGHT_GRAY);
        center.setLayout(new BorderLayout());

        // --- Placeholder panel---
        JPanel gapPanel = new JPanel();
        gapPanel.setPreferredSize(new Dimension(600, 200));
        gapPanel.setBackground(Color.LIGHT_GRAY);
        center.add(gapPanel, BorderLayout.CENTER);

        // --- Start button---
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.LIGHT_GRAY);

        startBtn = new JButton("Start Your Transaction");
        startBtn.setFont(new Font("Arial", Font.BOLD, 20));
        startBtn.setBackground(Color.DARK_GRAY);
        startBtn.setForeground(Color.WHITE);
        startBtn.setFocusPainted(false);
        startBtn.setPreferredSize(new Dimension(300, 60));

        // Action: start login when clicked
        startBtn.addActionListener(e -> startATM());

        btnPanel.add(startBtn);
        center.add(btnPanel, BorderLayout.SOUTH);

        frame.add(center, BorderLayout.CENTER);
        frame.setVisible(true);

        // --- Try DB connection early ---
        try {
            con = DB.getConnection();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
    }

    // --- When Start button pressed ---
    static void startATM() {
        startBtn.setEnabled(false);
        login();
        startBtn.setEnabled(true);
    }

    // --- Login ---
    static void login() {
        while (true) {
            String card = JOptionPane.showInputDialog(frame,
                    "Enter Card No:",
                    "ATM Login",
                    JOptionPane.PLAIN_MESSAGE);
            if (card == null) {
                return;
            }
            String pin = JOptionPane.showInputDialog(frame,
                    "Enter 4-Digit Pin No:",
                    "ATM Login",
                    JOptionPane.PLAIN_MESSAGE);
            if (pin == null) {
                return;
            }

            try {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE card_no=?");
                ps.setString(1, card);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    if (rs.getString("pin").equals(pin)) {
                        currentCard = rs.getString("card_no");
                        currentName = rs.getString("name");
                        currentId = rs.getInt("id");
                        currentAccType = rs.getString("acc_type");
                        currentBalance = rs.getDouble("balance");
                        home();
                        break;
                    } else {
                        JOptionPane.showMessageDialog(frame, "Invalid PIN");
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid Card Number");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
                return;
            }
        }
    }

    // --- Home Menu ---
    static void home() {
        boolean running = true;
        while (running) {
            String[] options = {"Deposit", "Withdraw", "Balance", "History", "Change PIN", "Logout"};
            int choice = JOptionPane.showOptionDialog(
                    frame,
                    "Welcome Mr/Mrs. " + currentName + "\nCard: " + currentCard + "\nAccount Type: " + currentAccType,
                    "Account No: " + currentCard,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            switch (choice) {
                case 0:
                    deposit();
                    break;
                case 1:
                    withdraw();
                    break;
                case 2:
                    checkBalance();
                    break;
                case 3:
                    showHistory();
                    break;
                case 4:
                    changePin();
                    break;
                default:
                    running = false;
                    logout();
                    break;
            }
        }
    }

    // --- Deposit ---
    static void deposit() {
        try {
            String amtStr = JOptionPane.showInputDialog(frame, "Enter amount to deposit:", "Cash Deposit", JOptionPane.PLAIN_MESSAGE);
            if (amtStr == null) {
                return;
            }
            double amt = Double.parseDouble(amtStr);
            if (amt <= 0) {
                JOptionPane.showMessageDialog(frame, "Invalid amount");
                return;
            }

            String pin = JOptionPane.showInputDialog(frame, "Enter PIN to confirm:", "Cash Deposit", JOptionPane.PLAIN_MESSAGE);
            if (pin == null) {
                return;
            }
            if (!pin.equals(getPinSafe())) {
                JOptionPane.showMessageDialog(frame, "Wrong PIN");
                return;
            }

            currentBalance += amt;
            updateBalanceSafe();
            addTransactionSafe("DEPOSIT", amt, "Cash deposit");

            JOptionPane.showMessageDialog(frame, "Deposited: " + amt + "\nNew Balance: " + currentBalance);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Invalid input");
        }
    }

    // --- Withdraw ---
    static void withdraw() {
        try {
            String amtStr = JOptionPane.showInputDialog(frame, "Enter amount to withdraw:", "Cash Withdrawal", JOptionPane.PLAIN_MESSAGE);
            if (amtStr == null) {
                return;
            }
            double amt = Double.parseDouble(amtStr);
            if (amt <= 0 || amt > currentBalance) {
                JOptionPane.showMessageDialog(frame, "Invalid amount");
                return;
            }

            String pin = JOptionPane.showInputDialog(frame, "Enter PIN to confirm:", "Cash Withdrawal", JOptionPane.PLAIN_MESSAGE);
            if (pin == null) {
                return;
            }
            if (!pin.equals(getPinSafe())) {
                JOptionPane.showMessageDialog(frame, "Wrong PIN");
                return;
            }

            currentBalance -= amt;
            updateBalanceSafe();
            addTransactionSafe("WITHDRAW", amt, "Cash withdraw");

            JOptionPane.showMessageDialog(frame, "Withdrawn: " + amt + "\nNew Balance: " + currentBalance);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Invalid input");
        }
    }

    // --- Balance ---
    static void checkBalance() {
        String pin = JOptionPane.showInputDialog(frame, "Enter PIN to confirm:", "Balance", JOptionPane.PLAIN_MESSAGE);
        if (pin == null) {
            return;
        }
        if (!pin.equals(getPinSafe())) {
            JOptionPane.showMessageDialog(frame, "Wrong PIN");
            return;
        }
        JOptionPane.showMessageDialog(frame, "Current Balance: " + currentBalance);
    }

    // --- History ---
    static void showHistory() {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM transactions WHERE user_id=? ORDER BY tx_time DESC");
            ps.setInt(1, currentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-20s %-10s %-10s %-30s%n",
                    "Time", "Type", "Amount", "Note"));
            sb.append("---------------------------------------------------------------\n");

            while (rs.next()) {
                sb.append(String.format("%-20s %-10s %-10.2f %-30s%n",
                        rs.getTimestamp("tx_time"),
                        rs.getString("tx_type"),
                        rs.getDouble("amount"),
                        rs.getString("note")));
            }

            JTextArea area = new JTextArea(sb.toString());
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(600, 350));
            JOptionPane.showMessageDialog(frame, sp, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
    }

    // --- Change PIN ---
    static void changePin() {
        try {
            String oldPin = JOptionPane.showInputDialog(frame, "Enter old PIN:", "PIN Change", JOptionPane.PLAIN_MESSAGE);
            if (oldPin == null) {
                return;
            }
            if (!oldPin.equals(getPinSafe())) {
                JOptionPane.showMessageDialog(frame, "Wrong PIN");
                return;
            }

            String newPin = JOptionPane.showInputDialog(frame, "Enter new PIN:", "PIN Change", JOptionPane.PLAIN_MESSAGE);
            if (newPin == null) {
                return;
            }
            String confirmPin = JOptionPane.showInputDialog(frame, "Confirm new PIN:", "PIN Change", JOptionPane.PLAIN_MESSAGE);
            if (confirmPin == null) {
                return;
            }
            if (!newPin.equals(confirmPin)) {
                JOptionPane.showMessageDialog(frame, "PINs do not match");
                return;
            }

            PreparedStatement ps = con.prepareStatement("UPDATE users SET pin=? WHERE id=?");
            ps.setString(1, newPin);
            ps.setInt(2, currentId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(frame, "PIN changed successfully");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
    }

    // --- Logout ---
    static void logout() {
        currentCard = null;
        currentName = null;
        currentId = 0;
        currentAccType = null;
        currentBalance = 0;
        JOptionPane.showMessageDialog(frame, "Logged out");
    }

    // --- DB Helpers ---
    static void updateBalanceSafe() {
        try {
            PreparedStatement ps = con.prepareStatement("UPDATE users SET balance=? WHERE id=?");
            ps.setDouble(1, currentBalance);
            ps.setInt(2, currentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
    }

    static void addTransactionSafe(String type, double amt, String note) {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO transactions(user_id,tx_type,amount,note) VALUES(?,?,?,?)");
            ps.setInt(1, currentId);
            ps.setString(2, type);
            ps.setDouble(3, amt);
            ps.setString(4, note);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
    }

    static String getPinSafe() {
        try {
            PreparedStatement ps = con.prepareStatement("SELECT pin FROM users WHERE id=?");
            ps.setInt(1, currentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("pin");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "DB Error: " + e.getMessage());
        }
        return "";
    }
}
