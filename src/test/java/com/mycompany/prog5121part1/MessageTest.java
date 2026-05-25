package com.mycompany.prog5121part1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Message class.
 * Test data from the assignment brief:
 *   TC1: recipient +27718693002, message "Hi Mike, can you join us for dinner tonight?"
 *   TC2: recipient 08575975889,  message "Hi Keegan, did you receive the payment?"
 */
public class MessageTest {

    @BeforeEach
    public void setUp() {
        Message.resetTotalMessages();
    }

    // ── 1. Message Length ─────────────────────────────────────────────────────────

    @Test
    public void testMessageLengthSuccess() {
        String result = Message.checkMessageLength("Hi Mike, can you join us for dinner tonight?");
        assertEquals("Message ready to send.", result);
    }

    @Test
    public void testMessageLengthFailure() {
        String longMsg = "A".repeat(260);
        String result = Message.checkMessageLength(longMsg);
        assertTrue(result.startsWith("Message exceeds 250 characters by"),
                "Should report excess characters");
    }

    // ── 2. Recipient Cell Validation ──────────────────────────────────────────────

    @Test
    public void testCheckRecipientCellSuccess() {
        // Valid: starts with + and <= 10 chars
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        assertEquals("Cell phone number successfully captured.", msg.checkRecipientCell());
    }

    @Test
    public void testCheckRecipientCellFailure() {
        // TC2: no international code
        Message msg = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain an international code. " +
            "Please correct the number and try again.",
            msg.checkRecipientCell()
        );
    }

    // ── 3. Message ID ─────────────────────────────────────────────────────────────

    @Test
    public void testCheckMessageID() {
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        assertTrue(msg.checkMessageID(), "Message ID should be <= 10 characters");
        assertEquals(10, msg.getMessageID().length(), "Message ID should be exactly 10 digits");
    }

    @Test
    public void testMessageIDNotNull() {
        Message msg = new Message("+278693002", "Test message here");
        assertNotNull(msg.getMessageID(), "Message ID must not be null");
        assertFalse(msg.getMessageID().isEmpty(), "Message ID must not be empty");
    }

    // ── 4. Message Hash ───────────────────────────────────────────────────────────

    @Test
    public void testCreateMessageHashFormat() {
        Message msg = new Message("+278693002", "Hi Thanks");
        String hash = msg.getMessageHash();
        assertEquals(hash, hash.toUpperCase(), "Hash must be all uppercase");
        assertTrue(hash.contains(":"), "Hash must contain colons as separators");
    }

    @Test
    public void testCreateMessageHashEndsWithFirstAndLastWord() {
        // TC1: first word = "Hi", last word = "tonight?" → hash ends with "HITONIGHT?"
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        String hash = msg.getMessageHash();
        assertTrue(
            hash.endsWith(":HITONIGHT?") || hash.endsWith(":HITONIGHT"),
            "Hash should end with first+last word. Got: " + hash
        );
        assertEquals(hash, hash.toUpperCase(), "Hash must be all uppercase");
    }

    // ── 5. Total Messages ─────────────────────────────────────────────────────────

    @Test
    public void testReturnTotalMessagesStartsAtZero() {
        assertEquals(0, Message.returnTotalMessages(), "Total messages should start at 0");
    }

    // ── 6. sentMessage options ────────────────────────────────────────────────────

    @Test
    public void testSentMessageSendOption() {
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("1\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        String result = msg.sentMessage(sc);
        assertEquals("Message successfully sent.", result);
        assertEquals(1, Message.returnTotalMessages(), "Total should increment to 1 after sending");
    }

    @Test
    public void testSentMessageDisregardOption() {
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("2\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        String result = msg.sentMessage(sc);
        assertEquals("Press 0 to delete the message.", result);
        assertEquals(0, Message.returnTotalMessages(), "Total should not increment on disregard");
    }

    @Test
    public void testSentMessageStoreOption() {
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("3\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("+278693002", "Hi Keegan, did you receive the payment?");
        String result = msg.sentMessage(sc);
        assertEquals("Message successfully stored.", result);
    }

    // ── 7. Array population ───────────────────────────────────────────────────────

    @Test
    public void testArraysPopulatedAfterSend() {
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("1\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        msg.sentMessage(sc);
        assertEquals(1, Message.getMessageCount(), "Array count should be 1 after sending");
        assertEquals("+278693002", Message.getRecipientAt(0), "Recipient should be stored in array");
    }

    // ── 8. Delete by Hash ─────────────────────────────────────────────────────────

    @Test
    public void testDeleteByHashSuccess() {
        // Send a message, then delete it by its hash
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("1\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        msg.sentMessage(sc);
        String hash = Message.getHashAt(0);
        String result = Message.deleteByHash(hash);
        assertEquals("Message successfully deleted.", result);
        assertEquals(0, Message.getMessageCount(), "Array should be empty after delete");
    }

    @Test
    public void testDeleteByHashNotFound() {
        String result = Message.deleteByHash("FAKEHASH123");
        assertEquals("Message not found.", result);
    }

    // ── 9. Search by Recipient ────────────────────────────────────────────────────

    @Test
    public void testSearchByRecipientFound() {
        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream("1\n".getBytes());
        java.util.Scanner sc = new java.util.Scanner(in);
        Message msg = new Message("+278693002", "Hi Mike, can you join us for dinner tonight?");
        msg.sentMessage(sc);
        String result = Message.searchByRecipient("+278693002");
        assertTrue(result.contains("Hi Mike"), "Should find the sent message by recipient");
    }

    @Test
    public void testSearchByRecipientNotFound() {
        String result = Message.searchByRecipient("+2799999999");
        assertTrue(result.contains("No messages found"), "Should report no messages for unknown recipient");
    }

    // ── 10. Longest Message ───────────────────────────────────────────────────────

    @Test
    public void testGetLongestMessage() {
        // Send two messages — TC1 is longer
        java.io.ByteArrayInputStream in1 = new java.io.ByteArrayInputStream("1\n".getBytes());
        new Message("+278693002", "Hi").sentMessage(new java.util.Scanner(in1));

        java.io.ByteArrayInputStream in2 = new java.io.ByteArrayInputStream("1\n".getBytes());
        new Message("+278693002", "Hi Mike, can you join us for dinner tonight?")
                .sentMessage(new java.util.Scanner(in2));

        String result = Message.getLongestMessage();
        assertTrue(result.contains("Hi Mike, can you join us for dinner tonight?"),
                "Should identify the longest message correctly");
    }
}
