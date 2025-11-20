/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.messagingsystemp3;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class Login {
    String userName;
    String password;
    String cellNumber;
    String name;
    String surname;

    List<Message> allMessages = new ArrayList<>();
    List<Message> sentMessages = new ArrayList<>();
    List<Message> storedMessages = new ArrayList<>();
    List<Message> disregardedMessages = new ArrayList<>();

    public boolean checkUserName() {
        return userName != null && userName.contains("_") && userName.length() <= 5;
    }

    public boolean checkPasswordComplexity() {
        return password != null &&
               password.length() >= 8 &&
               password.matches(".*[A-Z].*") &&
               password.matches(".*\\d.*") &&
               password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
    }

    public boolean checkCellNumber() {
        return cellNumber != null && cellNumber.startsWith("+27") && cellNumber.length() == 12;
    }

    public boolean registerUser() {
        return checkUserName() && checkPasswordComplexity() && checkCellNumber();
    }

    public boolean loginUser(String inputUsername, String inputPassword) {
        return inputUsername != null && inputPassword != null &&
               inputUsername.equals(userName) && inputPassword.equals(password);
    }

    public String returnLoginStatus(String inputUsername, String inputPassword) {
        return loginUser(inputUsername, inputPassword)
            ? "Login successful"
            : "Username or password incorrect, please try again.";
    }

    public void sendMessage() {
        int messageCounter = 0;
        boolean sendMore = true;

        while (sendMore) {
            String recipient = JOptionPane.showInputDialog("Enter recipient cell number (e.g. +27...):");
            if (recipient == null || recipient.isEmpty() || !recipient.startsWith("+27") || recipient.length() > 13) {
                JOptionPane.showMessageDialog(null, "Cell phone number is incorrectly formatted.");
                return;
            }

            String messageText = JOptionPane.showInputDialog("Enter your message (max 250 characters):");
            if (messageText == null || messageText.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Message input cancelled or empty.");
                return;
            }

            if (messageText.length() > 250) {
                JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
                return;
            }

            Message msg = new Message();
            msg.messageID = msg.generateMessageID();
            msg.recipient = recipient;
            msg.messageText = messageText;
            msg.messageHash = msg.createMessageHash(msg.messageID, messageCounter, messageText);
            String flag = msg.chooseMessageAction();
            msg.flag = flag;
            msg.totalMessages++;

            switch (flag) {
                case "Sent" -> sentMessages.add(msg);
                case "Stored" -> storedMessages.add(msg);
                case "Disregard" -> disregardedMessages.add(msg);
            }

            allMessages.add(msg);
            JOptionPane.showMessageDialog(null, "Message ID: " + msg.messageID);
            JOptionPane.showMessageDialog(null, "Message Hash: " + msg.messageHash);
            JOptionPane.showMessageDialog(null, "Recipient: " + recipient);
            JOptionPane.showMessageDialog(null, "Message: " + messageText);

            messageCounter++;

            int confirm = JOptionPane.showConfirmDialog(null, "Would you like to send another message?", "Continue?", JOptionPane.YES_NO_OPTION);
            sendMore = (confirm == JOptionPane.YES_OPTION);
        }
    }

    public void displayMessagesByFlag(String flag) {
        List<Message> targetList = switch (flag) {
            case "Sent" -> sentMessages;
            case "Stored" -> storedMessages;
            case "Disregard" -> disregardedMessages;
            default -> null;
        };

        if (targetList == null || targetList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found for flag: " + flag);
            return;
        }

        StringBuilder sb = new StringBuilder(flag + " Messages:\n");
        for (int i = 0; i < targetList.size(); i++) {
            Message msg = targetList.get(i);
            sb.append("Message ").append(i + 1).append(": ").append(msg.messageText).append("\n")
              .append("Recipient: ").append(msg.recipient).append("\n")
              .append("ID: ").append(msg.messageID).append("\n")
              .append("Hash: ").append(msg.messageHash).append("\n\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    public void displayLongestMessage() {
        if (allMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages available.");
            return;
        }

        Message longest = allMessages.get(0);
        for (Message msg : allMessages) {
            if (msg.messageText.length() > longest.messageText.length()) {
                longest = msg;
            }
        }

        JOptionPane.showMessageDialog(null, "Longest Message:\n" + longest.messageText);
    }

    public void searchMessageIDByRecipient(String recipient) {
        for (Message msg : allMessages) {
            if (msg.recipient.equals(recipient)) {
                JOptionPane.showMessageDialog(null, "Message ID for recipient " + recipient + ":\n" + msg.messageID);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "No message found for recipient: " + recipient);
    }

    public void searchMessagesByRecipient(String recipient) {
        List<String> foundMessages = new ArrayList<>();
        for (Message msg : allMessages) {
            if (msg.recipient.equals(recipient) && (msg.flag.equals("Sent") || msg.flag.equals("Stored"))) {
                foundMessages.add(msg.messageText);
            }
        }

        if (foundMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No sent or stored messages found for: " + recipient);
        } else {
            StringBuilder sb = new StringBuilder("Messages for " + recipient + ":\n");
            for (String m : foundMessages) {
                sb.append("- ").append(m).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        }
    }

    public void deleteMessageByHash(String hash) {
        for (Message msg : new ArrayList<>(allMessages)) {
            if (msg.messageHash.equals(hash)) {
                allMessages.remove(msg);
                sentMessages.remove(msg);
                storedMessages.remove(msg);
                disregardedMessages.remove(msg);
                JOptionPane.showMessageDialog(null, "Message \"" + msg.messageText + "\" successfully deleted.");
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "No message found with hash: " + hash);
    }

    public void displaySentMessageReport() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No sent messages to report.");
            return;
        }

        StringBuilder sb = new StringBuilder("Sent Message Report:\n");
        for (Message msg : sentMessages) {
            sb.append("Recipient: ").append(msg.recipient).append("\n")
              .append("Message: ").append(msg.messageText).append("\n")
              .append("Hash: ").append(msg.messageHash).append("\n\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    public String returnTotalMessages() {
        return String.valueOf(sentMessages.size());
    }

    public void runQuickChatMenu() {
        boolean running = true;
        boolean[] usedOptions = new boolean[9]; // Tracks usage of options 0–8

        while (running) {
            Object[] options = {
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

            int choice = JOptionPane.showOptionDialog(null, "Choose an option:", "QuickChat Menu",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

            switch (choice) {
                case 0 -> { sendMessage(); usedOptions[0] = true; }
                case 1 -> { displayMessagesByFlag("Sent"); usedOptions[1] = true; }
                case 2 -> { displayMessagesByFlag("Stored"); usedOptions[2] = true; }
                case 3 -> { displayMessagesByFlag("Disregard"); usedOptions[3] = true; }
                case 4 -> { displayLongestMessage(); usedOptions[4] = true; }
                case 5 -> {
                    String recipient = JOptionPane.showInputDialog("Enter recipient number:");
                    if (recipient != null && !recipient.trim().isEmpty()) {
                        searchMessageIDByRecipient(recipient.trim());
                        usedOptions[5] = true;
                    }
                }
                                case 6 -> {
                    String recipient = JOptionPane.showInputDialog("Enter recipient number:");
                    if (recipient != null && !recipient.trim().isEmpty()) {
                        searchMessagesByRecipient(recipient.trim());
                        usedOptions[6] = true;
                    }
                }
                case 7 -> {
                    String hash = JOptionPane.showInputDialog("Enter message hash:");
                    if (hash != null && !hash.trim().isEmpty()) {
                        int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this message?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            deleteMessageByHash(hash.trim());
                            usedOptions[7] = true;
                        }
                    }
                }
                case 8 -> {
                    displaySentMessageReport();
                    usedOptions[8] = true;
                }
                case 9 -> {
                    JOptionPane.showMessageDialog(null, "Goodbye");
                    running = false;
                }
                default -> JOptionPane.showMessageDialog(null, "Invalid option.");
            }

            // Auto-exit if all options 0–8 have been used
            boolean allUsed = true;
            for (boolean used : usedOptions) {
                if (!used) {
                    allUsed = false;
                    break;
                }
            }
            if (allUsed) {
                JOptionPane.showMessageDialog(null, "You've completed all menu options. Exiting QuickChat.");
                running = false;
            }
        }

        // Final summary
        JOptionPane.showMessageDialog(null, "Total messages sent: " + returnTotalMessages());
    }
}
