package za.co.wethinkcode.robots.ApiTests.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.ClientRequest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ClientTest.java
 * This class contains unit tests for the ClientTestHelper class.
 * It tests the getJsonObject method to ensure it creates the correct JSON object
 * for different robot commands.
 */
class ClientTest {
    private static final Logger logger = Logger.getLogger(ClientTest.class.getName());

    /**
     * Sets up the logger configuration before running the tests.
     */
    @Test
    @DisplayName("getJsonObject should return a forward JSON request")
    void testGetJsonObjectForwardCommand() {
        String command = "forward 10";
        String robotName = "TestBot";

        JsonObject request = ClientTestHelper.getJsonObject(command, robotName);

        assertEquals(robotName, request.get("robot").getAsString());
        assertEquals("forward", request.get("command").getAsString());
        assertEquals(10, request.getAsJsonArray("arguments").get(0).getAsInt());

        logger.info("Created forward JSON request successfully.");
    }

    /**
     * Tests the getJsonObject method for a "turn" command.
     */
    @Test
    void testGetJsonObjectTurnCommand() {
        String command = "turn right";
        String robotName = "TestBot";

        JsonObject request = ClientTestHelper.getJsonObject(command, robotName);

        assertEquals("turn", request.get("command").getAsString());
        assertEquals("right", request.getAsJsonArray("arguments").get(0).getAsString());

        logger.info("Created turn JSON request successfully.");
    }

    @Test
    void testGetJsonObjectBackCommand() {
        String command = "back 5";
        String robotName = "TestBot";
        JsonObject request = ClientTestHelper.getJsonObject(command, robotName);
        assertEquals("back", request.get("command").getAsString());
        assertEquals(5, request.getAsJsonArray("arguments").get(0).getAsInt());
    }

    @Test
    void testGetJsonObjectFireCommand() {
        String command = "fire";
        String robotName = "TestBot";
        JsonObject request = ClientTestHelper.getJsonObject(command, robotName);
        assertEquals("fire", request.get("command").getAsString());
        assertEquals(0, request.getAsJsonArray("arguments").size());
    }

    @Test
    void testGetJsonObjectInvalidCommand() {
        String command = "invalidcommand";
        String robotName = "TestBot";
        JsonObject request = ClientTestHelper.getJsonObject(command, robotName);
        assertEquals("invalidcommand", request.get("command").getAsString());
        assertEquals(0, request.getAsJsonArray("arguments").size());
    }

    @Test
    void testLaunchSniperRequest() {
        JsonObject request = ClientRequest.request("Eagle", "launch", new String[]{"sniper", "1", "5"});

        assertEquals("Eagle", request.get("robot").getAsString());
        assertEquals("launch", request.get("command").getAsString());

        JsonArray args = request.getAsJsonArray("arguments");
        assertEquals(3, args.size());
        assertEquals("sniper", args.get(0).getAsString());
        assertEquals("1", args.get(1).getAsString());
        assertEquals("5", args.get(2).getAsString());
    }

    @Test
    void testLaunchSoldierRequest() {
        JsonObject request = ClientRequest.request("Bravo", "launch", new String[]{"soldier", "3", "3"});

        assertEquals("Bravo", request.get("robot").getAsString());
        assertEquals("launch", request.get("command").getAsString());

        JsonArray args = request.getAsJsonArray("arguments");
        assertEquals(3, args.size());
        assertEquals("soldier", args.get(0).getAsString());
        assertEquals("3", args.get(1).getAsString());
        assertEquals("3", args.get(2).getAsString());
    }

    @Test
    void testDefaultLaunchRequest() {
        JsonObject request = ClientRequest.request("Zeta", "launch", new String[]{"hitbot", "5", "1"});

        assertEquals("Zeta", request.get("robot").getAsString());
        assertEquals("launch", request.get("command").getAsString());

        JsonArray args = request.getAsJsonArray("arguments");
        assertEquals("hitbot", args.get(0).getAsString());
        assertEquals("5", args.get(1).getAsString());
        assertEquals("1", args.get(2).getAsString());
    }

    @Test
    void testMoveForwardRequest() {
        JsonObject request = ClientRequest.request("Alpha", "forward", new String[]{"10"});

        assertEquals("Alpha", request.get("robot").getAsString());
        assertEquals("forward", request.get("command").getAsString());

        JsonArray args = request.getAsJsonArray("arguments");
        assertEquals(1, args.size());
        assertEquals("10", args.get(0).getAsString());
    }

    @Test
    void testQuitRequest() {
        JsonObject request = ClientRequest.request("Alpha", "quit", new String[]{});

        assertEquals("Alpha", request.get("robot").getAsString());
        assertEquals("quit", request.get("command").getAsString());

        JsonArray args = request.getAsJsonArray("arguments");
        assertEquals(0, args.size());
    }

    @Test
    void testListenToServerReadsLine() throws IOException {
        String simulatedResponse = "{\"result\":\"OK\",\"message\":\"Success\"}\n";
        BufferedReader reader = new BufferedReader(new StringReader(simulatedResponse));

        String line = reader.readLine();

        assertNotNull(line);
        assertTrue(line.contains("OK"));
        assertTrue(line.contains("Success"));
    }

}
