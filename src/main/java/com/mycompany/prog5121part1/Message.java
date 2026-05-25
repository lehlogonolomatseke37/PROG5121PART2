package com.mycompany.prog5121part1;

import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

/**
 * Message class for QuickChat application.
 * Stores messages in parallel arrays and persists them to a JSON file.
 */
public class Message {

    // ── Instance fields ──────────────────────────────────────────────────────────
    private String messageID;
    private String recipient;
    private String message;
    private String messageHash;

    // ── Parallel arrays (up to 100 messages) ────────────────────────────────────
    private static String[] messageIDs    = new String[100];
    private static String[] recipients    = new String[100];
    private static String[] messages      = new String[100];
    private static String[] messageHashes = new String[100];
    private static int messageCount       = 0;
    private static int totalMessagesSent  = 0;

    private static final String JSON_FILE = "messages.json";

    // ── Constructor ──────────────────────────────────────────────────────────────
    public Message(String recipient, String message) {
        this.recipient   = recipient;
        this.message     = message;
        this.messageID   = generateMessageID();
        this.messageHash = createMessageHash();
    }

    // ── 1. checkMessageID ────────────────────────────────────────────────────────
    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    // ── 2. checkRecipientCell ────────────────────────────────────────────────────
    public String checkRecipientCell() {
        if (recipient != null && recipient.length() <= 10 && recipient.startsWith("+")) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international code. " +
               "Please correct the number and try again.";
    }

    // ── 3. createMessageHash ─────────────────────────────────────────────────────
    public String createMessageHash() {
        String idPrefix  = (messageID != null && messageID.length() >= 2) ? messageID.substring(0, 2) : messageID;
        String[] words   = message.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord  = words.length > 1 ? words[words.length - 1] : firstWord;
        String hash      = idPrefix + ":" + totalMessagesSent + ":" + firstWord + lastWord;
        return hash.toUpperCase();
    }

    // ── 4. sentMessage ───────────────────────────────────────────────────────────
    public String sentMessage(Scanner scanner) {
        System.out.println("\nWhat would you like to do with this message?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Select option: ");
        String input = scanner.nextLine().trim();

        switch (input) {
            case "1":
                messageIDs[messageCount]    = this.messageID;
                recipients[messageCount]    = this.recipient;
                messages[messageCount]      = this.message;
                messageHashes[messageCount] = this.messageHash;
                messageCount++;
                totalMessagesSent++;
                saveMessagesToJSON();
                return "Message successfully sent.";
            case "2":
                return "Press 0 to delete the message.";
            case "3":
                storeMessage();
                return "Message successfully stored.";
            default:
                return "Invalid selection.";
        }
    }

    // ── 5. printMessages — Display Message Report ─────────────────────────────────
    public static String printMessages() {
        if (messageCount == 0) {
            return "No messages have been sent.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== MESSAGE REPORT ===\n");
        for (int i = 0; i < messageCount; i++) {
            sb.append("Message ID : ").append(messageIDs[i]).append("\n");
            sb.append("Recipient  : ").append(recipients[i]).append("\n");
            sb.append("Message    : ").append(messages[i]).append("\n");
            sb.append("Hash       : ").append(messageHashes[i]).append("\n");
            sb.append("----------------------\n");
        }
        return sb.toString().trim();
    }

    // ── 6. returnTotalMessages ────────────────────────────────────────────────────
    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    // ── 7. getLongestMessage — Display details for the longest message ────────────
    public static String getLongestMessage() {
        if (messageCount == 0) {
            return "No messages sent yet.";
        }
        int longestIndex = 0;
        for (int i = 1; i < messageCount; i++) {
            if (messages[i].length() > messages[longestIndex].length()) {
                longestIndex = i;
            }
        }
        return "Longest Message:\n" +
               "ID       : " + messageIDs[longestIndex] + "\n" +
               "Recipient: " + recipients[longestIndex] + "\n" +
               "Message  : " + messages[longestIndex]   + "\n" +
               "Hash     : " + messageHashes[longestIndex];
    }

    // ── 8. searchByRecipient — Search array for messages to a recipient ───────────
    public static String searchByRecipient(String targetRecipient) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < messageCount; i++) {
            if (recipients[i].equals(targetRecipient)) {
                sb.append("ID: ").append(messageIDs[i])
                  .append(" | Message: ").append(messages[i]).append("\n");
            }
        }
        if (sb.length() == 0) {
            return "No messages found for recipient: " + targetRecipient;
        }
        return sb.toString().trim();
    }

    // ── 9. deleteByHash — Delete message using message Hash ──────────────────────
    public static String deleteByHash(String hash) {
        for (int i = 0; i < messageCount; i++) {
            if (messageHashes[i].equalsIgnoreCase(hash)) {
                // Shift elements left to fill the gap
                for (int j = i; j < messageCount - 1; j++) {
                    messageIDs[j]    = messageIDs[j + 1];
                    recipients[j]    = recipients[j + 1];
                    messages[j]      = messages[j + 1];
                    messageHashes[j] = messageHashes[j + 1];
                }
                // Clear the last slot
                messageIDs[messageCount - 1]    = null;
                recipients[messageCount - 1]    = null;
                messages[messageCount - 1]      = null;
                messageHashes[messageCount - 1] = null;
                messageCount--;
                totalMessagesSent--;
                saveMessagesToJSON();
                return "Message successfully deleted.";
            }
        }
        return "Message not found.";
    }

    // ── 10. saveMessagesToJSON — persist sent messages to JSON file ───────────────
    public static void saveMessagesToJSON() {
        try (FileWriter fw = new FileWriter(JSON_FILE)) {
            fw.write("[\n");
            for (int i = 0; i < messageCount; i++) {
                fw.write("  {\n");
                fw.write("    \"messageID\": \"" + messageIDs[i] + "\",\n");
                fw.write("    \"recipient\": \"" + recipients[i] + "\",\n");
                fw.write("    \"message\": \""   + escapeJson(messages[i]) + "\",\n");
                fw.write("    \"hash\": \""       + messageHashes[i] + "\"\n");
                fw.write("  }");
                if (i < messageCount - 1) fw.write(",");
                fw.write("\n");
            }
            fw.write("]\n");
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    // ── 11. loadMessagesFromJSON — read JSON file into arrays and display ─────────
    public static String loadMessagesFromJSON() {
        StringBuilder display = new StringBuilder();
        messageCount     = 0;
        totalMessagesSent = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(JSON_FILE))) {
            StringBuilder jsonContent = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                jsonContent.append(line.trim());
            }
            String json = jsonContent.toString();
            // Simple manual parser — splits on "},{" to get each object
            json = json.replaceAll("^\\[", "").replaceAll("\\]$", "").trim();
            if (json.isEmpty()) {
                return "No stored messages found in file.";
            }
            String[] objects = json.split("\\},\\s*\\{");
            for (String obj : objects) {
                obj = obj.replaceAll("[{}]", "").trim();
                String id        = extractJsonValue(obj, "messageID");
                String recipient = extractJsonValue(obj, "recipient");
                String message   = extractJsonValue(obj, "message");
                String hash      = extractJsonValue(obj, "hash");
                if (id != null && messageCount < 100) {
                    messageIDs[messageCount]    = id;
                    recipients[messageCount]    = recipient;
                    messages[messageCount]      = message;
                    messageHashes[messageCount] = hash;
                    messageCount++;
                    totalMessagesSent++;
                    display.append("ID: ").append(id)
                           .append(" | To: ").append(recipient)
                           .append(" | Message: ").append(message).append("\n");
                }
            }
        } catch (IOException e) {
            return "Could not read messages file: " + e.getMessage();
        }
        return display.length() > 0 ? display.toString().trim() : "No stored messages found in file.";
    }

    // ── 12. checkMessageLength (static) ──────────────────────────────────────────
    public static String checkMessageLength(String message) {
        if (message == null || message.length() > 250) {
            int excess = (message == null ? 0 : message.length()) - 250;
            return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
        }
        return "Message ready to send.";
    }

    // ── 13. storeMessage ─────────────────────────────────────────────────────────
    public void storeMessage() {
        System.out.println("Message stored: { ID: " + messageID +
                           ", To: " + recipient +
                           ", Message: " + message + " }");
    }

    // ── Reset (used in unit tests) ────────────────────────────────────────────────
    public static void resetTotalMessages() {
        totalMessagesSent = 0;
        messageCount      = 0;
        for (int i = 0; i < 100; i++) {
            messageIDs[i]    = null;
            recipients[i]    = null;
            messages[i]      = null;
            messageHashes[i] = null;
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────────
    private String generateMessageID() {
        Random rand = new Random();
        long id = (long) (rand.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id).substring(0, 10);
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String extractJsonValue(String obj, String key) {
        String search = "\"" + key + "\"";
        int idx = obj.indexOf(search);
        if (idx < 0) return null;
        int colon = obj.indexOf(":", idx + search.length());
        int quote1 = obj.indexOf("\"", colon + 1);
        int quote2 = obj.indexOf("\"", quote1 + 1);
        if (quote1 < 0 || quote2 < 0) return null;
        return obj.substring(quote1 + 1, quote2);
    }

    // ── Getters ──────────────────────────────────────────────────────────────────
    public String getMessageID()   { return messageID; }
    public String getRecipient()   { return recipient; }
    public String getMessage()     { return message; }
    public String getMessageHash() { return messageHash; }

    // ── Array getters (for testing) ───────────────────────────────────────────────
    public static int getMessageCount()         { return messageCount; }
    public static String getMessageIDAt(int i)  { return messageIDs[i]; }
    public static String getRecipientAt(int i)  { return recipients[i]; }
    public static String getMessageAt(int i)    { return messages[i]; }
    public static String getHashAt(int i)       { return messageHashes[i]; }
}
