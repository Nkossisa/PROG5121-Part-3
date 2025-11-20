/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.messagingsystemp3;

import javax.swing.*;
import java.awt.*;

public class MessagingSystemP3 {

    public static void main(String[] args) {
        JOptionPane.showMessageDialog(null, "Hello, User Messaging System is running!");
        Login objLogin = new Login();

        // Registration form
        JTextField userField = new JTextField();
        JTextField passField = new JTextField();
        JTextField cellField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField surnameField = new JTextField();

        Object[] fields = {
                "Username (must contain '_' and ≤ 5 chars):", userField,
                "Password (≥8 chars, uppercase, number, special char):", passField,
                "Cell Number (SA format +27... or 0...):", cellField,
                "Name:", nameField,
                "Surname:", surnameField
        };

        int result = JOptionPane.showConfirmDialog(null, fields, "Register User", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(null, "Registration cancelled.");
            return;
        }

        objLogin.userName = userField.getText().trim();
        objLogin.password = passField.getText().trim();
        objLogin.cellNumber = normalizeCellNumber(cellField.getText().trim());
        objLogin.name = nameField.getText().trim();
        objLogin.surname = surnameField.getText().trim();

        // Validate inputs
        if (!objLogin.checkUserName()) {
            JOptionPane.showMessageDialog(null, "Invalid username format.");
            return;
        }
        if (!objLogin.checkPasswordComplexity()) {
            JOptionPane.showMessageDialog(null, "Invalid password format.");
            return;
        }
        if (!objLogin.checkCellNumber()) {
            JOptionPane.showMessageDialog(null, "Invalid cell number format. Must be 0XXXXXXXXX or +27XXXXXXXXX.");
            return;
        }

        if (objLogin.registerUser()) {
            JOptionPane.showMessageDialog(null, "User has been registered successfully.");
        } else {
            JOptionPane.showMessageDialog(null, "Registration failed.");
            return;
        }

        // Login loop
        while (true) {
            JTextField loginUser = new JTextField();
            JPasswordField loginPass = new JPasswordField();
            Object[] loginFields = {
                    "Login Username:", loginUser,
                    "Login Password:", loginPass
            };
            int loginResult = JOptionPane.showConfirmDialog(null, loginFields, "Login", JOptionPane.OK_CANCEL_OPTION);
            if (loginResult != JOptionPane.OK_OPTION) return;

            String loginMessage = objLogin.returnLoginStatus(loginUser.getText().trim(), new String(loginPass.getPassword()));
            JOptionPane.showMessageDialog(null, objLogin.name + " " + objLogin.surname + ": " + loginMessage);

            if (loginMessage.equals("Login successful")) break;
            int retry = JOptionPane.showConfirmDialog(null, "Login failed. Try again?", "Retry?", JOptionPane.YES_NO_OPTION);
            if (retry == JOptionPane.NO_OPTION) return;
        }

        JOptionPane.showMessageDialog(null, "Welcome to QuickChat");

        // Persistent menu
        String[] options = {
                "Send messages",
                "Show sent messages",
                "Show stored messages",
                "Show disregarded messages",
                "Display longest message",
                "Search for Message ID by recipient",
                "Search messages by recipient",
                "Delete message by hash",
                "Display sent message report",
                "Exit"
        };

        boolean[] usedOptions = new boolean[9]; // Track usage of options 0–8

        JFrame frame = new JFrame("QuickChat Menu");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(2, 5, 10, 10));

        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            final int index = i;
            btn.addActionListener(e -> {
                if (index == 9) { // Exit
                    String confirmExit = JOptionPane.showInputDialog("Are you sure you want to exit? Enter YES to exit or NO to stay:");
                    if (confirmExit != null && confirmExit.equalsIgnoreCase("YES")) {
                        JOptionPane.showMessageDialog(frame, "Goodbye");
                        frame.dispose();
                        JOptionPane.showMessageDialog(null, "Total messages sent: " + objLogin.returnTotalMessages());
                        System.exit(0);
                    } else {
                        JOptionPane.showMessageDialog(frame, "Returning to menu...");
                    }
                } else {
                    handleMenuChoice(index, objLogin, usedOptions);
                    // Auto-exit if all options used
                    boolean allUsed = true;
                    for (boolean used : usedOptions) {
                        if (!used) { allUsed = false; break; }
                    }
                    if (allUsed) {
                        JOptionPane.showMessageDialog(frame, "You've completed all menu options. Exiting QuickChat.");
                        frame.dispose();
                        JOptionPane.showMessageDialog(null, "Total messages sent: " + objLogin.returnTotalMessages());
                        System.exit(0);
                    }
                }
            });
            frame.add(btn);
        }

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void handleMenuChoice(int choice, Login objLogin, boolean[] usedOptions) {
        switch (choice) {
            case 0 -> { objLogin.sendMessage(); usedOptions[0] = true; }
            case 1 -> { objLogin.displayMessagesByFlag("Sent"); usedOptions[1] = true; }
            case 2 -> { objLogin.displayMessagesByFlag("Stored"); usedOptions[2] = true; }
            case 3 -> { objLogin.displayMessagesByFlag("Disregard"); usedOptions[3] = true; }
            case 4 -> { objLogin.displayLongestMessage(); usedOptions[4] = true; }
            case 5 -> {
                String recipient = JOptionPane.showInputDialog("Enter recipient number:");
                if (recipient != null && !recipient.trim().isEmpty()) {
                    objLogin.searchMessageIDByRecipient(recipient.trim());
                    usedOptions[5] = true;
                }
            }
            case 6 -> {
                String recipient = JOptionPane.showInputDialog("Enter recipient number:");
                if (recipient != null && !recipient.trim().isEmpty()) {
                    objLogin.searchMessagesByRecipient(recipient.trim());
                    usedOptions[6] = true;
                }
            }
            case 7 -> {
                String hash = JOptionPane.showInputDialog("Enter message hash:");
                if (hash != null && !hash.trim().isEmpty()) {
                    int confirm = JOptionPane.showConfirmDialog(null, "Delete this message?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        objLogin.deleteMessageByHash(hash.trim());
                        usedOptions[7] = true;
                    }
                }
            }
            case 8 -> { objLogin.displaySentMessageReport(); usedOptions[8] = true; }
            default -> JOptionPane.showMessageDialog(null, "Invalid option.");
        }
    }

    public static String normalizeCellNumber(String input) {
        if (input.startsWith("0") && input.length() == 10 && input.matches("0\\d{9}")) {
            return "+27" + input.substring(1);
        }
        if (input.startsWith("+27") && input.length() == 12 && input.matches("\\+27\\d{9}")) {
            return input;
        }
        return input; // fallback, validation will reject if incorrect
    }
}
