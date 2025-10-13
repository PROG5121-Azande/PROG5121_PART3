package com.mycompany.poe_part2;

import javax.swing.JOptionPane;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class POE_Part2 {
    private static boolean exit;
    private static int totalMessages = 0;
    private static int messageCounter = 0;
    private static int maxMessages = 0;
    private static boolean loggedIn = false;

    static final JSONArray messageStorage = new JSONArray(); 

    public static void main(String[] args) {

        JOptionPane.showMessageDialog(null, "Welcome to CrypTalk.");

        // User login
        loggedIn = login();
        if (!loggedIn) {
            JOptionPane.showMessageDialog(null, "Exiting application. Login required.");
            return;
        }

        // Ask how many messages user wants to send
        try {
            maxMessages = Integer.parseInt(JOptionPane.showInputDialog("How many messages would you like to send?"));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number. Exiting program.");
            return;
        }

        while (!exit) {
            String[] options = {"Send Message", "Show Recently Sent Messages", "Quit"};
            int choice = JOptionPane.showOptionDialog(null, "Choose an option:", "QuickChat Menu",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

            switch (choice) {
                case 0 -> {
                    if (totalMessages >= maxMessages) {
                        JOptionPane.showMessageDialog(null, "You have reached your message limit (" + maxMessages + ").");
                    } else {
                        sendMessage(); 
                        JOptionPane.showMessageDialog(null, "Total Messages Sent: " + totalMessages);
                    }
                }
                case 1 -> showRecentlySentMessages();  // "Coming Soon."
                case 2 -> exit = true;
                default -> JOptionPane.showMessageDialog(null, "Invalid Option.");
            }

           
            saveMessagesToJSON();
        }
    }

    // LOGIN METHOD
    static boolean login() {
        String username = JOptionPane.showInputDialog("Enter Username:");
        String password = JOptionPane.showInputDialog("Enter Password:");

        if ("az".equalsIgnoreCase(username) && "az".equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!");
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Login failed.");
            return false;
        }
    }

    // SEND MESSAGE METHOD
    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000);
        messageCounter++;

        String recipient = JOptionPane.showInputDialog("Enter recipient number (+CCXXXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog("Enter your message (max 250 chars):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
            return;
        }

        String[] words = message.trim().split("\\s+");
        String hash = String.format("%02d:%s%s",
                Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCounter,
                words[0].toUpperCase());

        if (words.length > 1) {
            hash += words[words.length - 1].toUpperCase();
        }

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(null,
                "Choose what to do with this message:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null, actions, actions[0]);

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            return;
        }

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        if (action == 2) {
            messageStorage.add(jsonMessage);
            JOptionPane.showMessageDialog(null, "Message stored.");
            return;
        }

        totalMessages++;

        JOptionPane.showMessageDialog(null,
                """
                Message Sent!
                Message ID: """ + messageId + "\n" +
                        "Message Hash: " + hash + "\n" +
                        "Recipient: " + recipient + "\n" +
                        "Message: " + message);
    }

    // SAVE TO JSON
    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // VALIDATE RECIPIENT
    private static String checkRecipient(String recipient) {
        if (recipient == null) return null;
        if (!recipient.matches("\\+\\d{9,12}")) {
            JOptionPane.showMessageDialog(null, "Cellphone number is incorrectly formatted or does not contain an international code.Please correct the number and try again.");
            return null;
        }
        JOptionPane.showMessageDialog(null, "Cellphone number successfully captured");
        return recipient;
    }

    // PLACEHOLDER FEATURE
    static void showRecentlySentMessages() {
        JOptionPane.showMessageDialog(null, "Coming Soon.");
    }
}
