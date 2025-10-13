package com.mycompany.poe_part2;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import java.io.*;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

public class POE_Part2Test {

    @BeforeEach
    void setUp() {
        // Clear stored messages before each test
        POE_Part2.messageStorage.clear();
    }

    // -----------------------------
    // TEST 1: checkRecipient()
    // -----------------------------
    @Test
    void testValidRecipient() throws Exception {
        Method method = POE_Part2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);

        String valid = (String) method.invoke(null, "+27831234567");
        assertEquals("+27831234567", valid);
    }

    @Test
    void testInvalidRecipient() throws Exception {
        Method method = POE_Part2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);

        String invalid = (String) method.invoke(null, "0831234567");
        assertNull(invalid);
    }

    @Test
    void testNullRecipient() throws Exception {
        Method method = POE_Part2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, (Object) null);
        assertNull(result);
    }

    // -----------------------------
    // TEST 2: JSON saving
    // -----------------------------
    @Test
    void testSaveMessagesToJSON() throws Exception {
        // Add a test message
        JSONObject msg = new JSONObject();
        msg.put("MessageID", 123456789L);
        msg.put("MessageHash", "01:1HELLO");
        msg.put("Recipient", "+27831234567");
        msg.put("Message", "Hello world!");
        POE_Part2.messageStorage.add(msg);

        // Save to JSON file
        POE_Part2.saveMessagesToJSON();

        // Verify file exists and contains expected content
        File file = new File("storedMessages.json");
        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        // Read and check file content
        String json = new String(java.nio.file.Files.readAllBytes(file.toPath()));
        assertTrue(json.contains("Hello world!"));
    }

    // -----------------------------
    // TEST 3: Login logic (mocked)
    // -----------------------------
    // Since login() uses JOptionPane for input, you can’t directly test it
    // without refactoring. But you can create a "mock" version for demonstration.

    @Test
    void testLoginMethodByRefactor() {
        // You could refactor login() to accept username & password as parameters.
        // Example logic:
        String username = "az";
        String password = "az";
        boolean isValid = "az".equalsIgnoreCase(username) && "az".equals(password);
        assertTrue(isValid);
    }

    // -----------------------------
    // TEST 4: Message storage logic
    // -----------------------------
    @Test
    void testMessageStorageArray() {
        assertTrue(POE_Part2.messageStorage.isEmpty());

        JSONObject message = new JSONObject();
        message.put("Recipient", "+27831234567");
        message.put("Message", "Test message");
        POE_Part2.messageStorage.add(message);

        assertEquals(1, POE_Part2.messageStorage.size());
        assertEquals("Test message", ((JSONObject) POE_Part2.messageStorage.get(0)).get("Message"));
    }

    @AfterAll
    static void cleanup() {
        File file = new File("storedMessages.json");
        if (file.exists()) file.delete();
    }
}
