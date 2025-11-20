/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.messagingsystemp3;

import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.Random;

public class Message {
    String messageID;
    String recipient;
    String messageText;
    String messageHash;
    String flag;
    int totalMessages = 0;

    ArrayList<String> storedMessages = new ArrayList<>();

    // Default constructor
    public Message() {}

    // Validate message ID: must be exactly 10 digits
    public boolean checkMessageID(String id) {
        return id != null && id.matches("\\d{10}");
    }

    // Validate recipient format: must start with 0 and be ≤ 10 characters
    public boolean checkRecipientFormat(String recipientNumber) {
        return recipientNumber != null && recipientNumber.length() <= 10 && recipientNumber.startsWith("0");
    }

    // Create message hash in format: 00:0:HITHANKS
    public String createMessageHash(String id, int index, String messageText) {
        String firstTwoID = id.length() >= 2 ? id.substring(0, 2) : id;
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 1 ? words[words.length - 1] : firstWord;
        return (firstTwoID + ":" + index + ":" + firstWord + lastWord).toUpperCase();
    }

    // Prompt user to choose message action
    public String chooseMessageAction() {
        Object[] options = {"Send Message", "Disregard Message", "Store Message"};
        int choice = JOptionPane.showOptionDialog(
            null,
            "Choose what to do with the message:",
            "Message Action",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        switch (choice) {
            case 0 -> {
                totalMessages++;
                JOptionPane.showMessageDialog(null, "Message successfully sent.");
                return "Sent";
            }
            case 1 -> {
                JOptionPane.showMessageDialog(null, "Message successfully disregarded.");
                return "Disregard";
            }
            case 2 -> {
                JOptionPane.showMessageDialog(null, "Message successfully stored.");
                return "Stored";
            }
            default -> {
                JOptionPane.showMessageDialog(null, "No valid option selected.");
                return "None";
            }
        }
    }

    // Store message in memory
    public void storeMessage(String id, String hash, String recipient, String messageText) {
        String fullMessage = "Message ID: " + id + "\nMessage Hash: " + hash +
                             "\nRecipient: " + recipient + "\nMessage: " + messageText;
        storedMessages.add(fullMessage);
    }

    // Return total messages sent
    public int returnTotalMessages() {
        return totalMessages;
    }

    // Generate a random 10-digit message ID
    public String generateMessageID() {
        Random rand = new Random();
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            id.append(rand.nextInt(10));
        }
        return id.toString();
    }

    // Store message in JSON format
    public void storeMessageToJSON(String id, String hash, String recipient, String messageText) {
        String jsonMessage = "{"
            + "\"MessageID\":\"" + id + "\","
            + "\"MessageHash\":\"" + hash + "\","
            + "\"Recipient\":\"" + recipient + "\","
            + "\"MessageText\":\"" + messageText + "\""
            + "}";

        try (FileWriter file = new FileWriter("messages.json", true)) {
            file.write(jsonMessage + "\n\n");
            JOptionPane.showMessageDialog(null, "Message saved to messages.json successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving message: " + e.getMessage());
        }
    }
}
