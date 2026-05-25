package com.mycompany.prog5121part1;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main class for QuickChat application.
 * Part 1: User registration and login.
 * Part 2: Messaging features with array storage and JSON persistence.
 */
public class PROG5121PART1 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Login> users = new ArrayList<>();
        boolean loggedIn = false;

        System.out.println("\nWelcome to QuickChat 2026! Please register or login.");

        // ── Registration / Login loop ─────────────────────────────────────────────
        while (!loggedIn) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choiceStr = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid option. Please enter 1, 2 or 3.");
                continue;
            }

            switch (choice) {
                case 1:
                    // Username validation
                    System.out.print("Enter Username (must contain _ and be max 5 chars): ");
                    String username = scanner.nextLine();
                    if (!username.contains("_") || username.length() > 5) {
                        System.out.println("Username is not correctly formatted, please ensure that your username contains an underscore and is no more than five characters in length.");
                        break;
                    }
                    // Password validation
                    System.out.print("Enter Password: ");
                    String password = scanner.nextLine();
                    boolean validPassword = password.length() >= 8
                            && password.matches(".*[A-Z].*")
                            && password.matches(".*\\d.*")
                            && password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
                    if (!validPassword) {
                        System.out.println("Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.");
                        break;
                    }
                    // Phone validation
                    System.out.print("Enter SA cell number (e.g. +27845732771): ");
                    String phone = scanner.nextLine();
                    if (!phone.matches("\\+27[6-8][0-9]{8}")) {
                        System.out.println("Invalid phone number. Use format +27xxxxxxxxx (SA numbers only).");
                        break;
                    }
                    // Check duplicate username
                    boolean exists = users.stream().anyMatch(u -> u.getUsername().equals(username));
                    if (exists) {
                        System.out.println("Username already exists. Please choose another.");
                        break;
                    }
                    users.add(new Login(username, password, phone));
                    System.out.println("Username successfully captured.");
                    System.out.println("Password successfully captured.");
                    System.out.println("Cell phone number successfully added.");
                    System.out.println("\nRegistration successful! Please login.");
                    loggedIn = promptLogin(scanner, users);
                    break;

                case 2:
                    if (users.isEmpty()) {
                        System.out.println("No users registered yet. Please register first.");
                        break;
                    }
                    loggedIn = promptLogin(scanner, users);
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option. Please enter 1, 2 or 3.");
            }
        }

        // ── QuickChat Messaging (Part 2) ──────────────────────────────────────────
        Message.resetTotalMessages();

        System.out.println("\nWelcome to QuickChat.");
        System.out.print("How many messages do you want to send? ");
        int numMessages;
        try {
            numMessages = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            numMessages = 1;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n=== QuickChat Menu ===");
            System.out.println("1) Send Messages");
            System.out.println("2) Show Message Report");
            System.out.println("3) Show Longest Message");
            System.out.println("4) Search Messages by Recipient");
            System.out.println("5) Delete Message by Hash");
            System.out.println("6) Load Messages from JSON File");
            System.out.println("7) Quit");
            System.out.print("Choose: ");
            String menuChoice = scanner.nextLine().trim();

            switch (menuChoice) {
                case "1":
                    // For loop to enter the specified number of messages
                    for (int i = 0; i < numMessages; i++) {
                        System.out.println("\n--- Message " + (i + 1) + " of " + numMessages + " ---");

                        // Recipient input
                        System.out.print("Enter recipient cell number (e.g. +27...): ");
                        String recipient = scanner.nextLine();

                        // Message input with length validation
                        String messageText;
                        while (true) {
                            System.out.print("Enter message (max 250 chars): ");
                            messageText = scanner.nextLine();
                            String lengthCheck = Message.checkMessageLength(messageText);
                            System.out.println(lengthCheck);
                            if (lengthCheck.equals("Message ready to send.")) break;
                        }

                        // Create Message object
                        Message msg = new Message(recipient, messageText);

                        // Validate recipient
                        System.out.println(msg.checkRecipientCell());

                        // Show ID and Hash
                        System.out.println("Message ID  : " + msg.getMessageID());
                        System.out.println("Message Hash: " + msg.getMessageHash());

                        // Send / Disregard / Store
                        String result = msg.sentMessage(scanner);
                        System.out.println(result);
                    }
                    System.out.println("\nTotal messages sent: " + Message.returnTotalMessages());
                    break;

                case "2":
                    System.out.println(Message.printMessages());
                    break;

                case "3":
                    System.out.println(Message.getLongestMessage());
                    break;

                case "4":
                    System.out.print("Enter recipient number to search: ");
                    String searchRecipient = scanner.nextLine().trim();
                    System.out.println(Message.searchByRecipient(searchRecipient));
                    break;

                case "5":
                    System.out.print("Enter message hash to delete: ");
                    String hashToDelete = scanner.nextLine().trim();
                    System.out.println(Message.deleteByHash(hashToDelete));
                    break;

                case "6":
                    System.out.println("Loading messages from JSON file...");
                    System.out.println(Message.loadMessagesFromJSON());
                    break;

                case "7":
                    running = false;
                    System.out.println("\nTotal messages sent: " + Message.returnTotalMessages());
                    System.out.println(Message.printMessages());
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1-7.");
            }
        }
        scanner.close();
    }

    // ── Login helper ──────────────────────────────────────────────────────────────
    private static boolean promptLogin(Scanner scanner, ArrayList<Login> users) {
        System.out.print("Enter Username: ");
        String u = scanner.nextLine();
        System.out.print("Enter Password: ");
        String p = scanner.nextLine();
        Login user = users.stream()
                          .filter(x -> x.getUsername().equals(u))
                          .findFirst()
                          .orElse(null);
        boolean status = user != null && user.LoginUser(p);
        System.out.println(user != null ? user.returnLoginStatus(status) : "User not found.");
        return status;
    }
}
