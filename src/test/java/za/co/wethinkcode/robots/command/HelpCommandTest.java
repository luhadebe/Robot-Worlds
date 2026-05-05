package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import za.co.wethinkcode.robots.Domain.command.HelpCommand;
import za.co.wethinkcode.robots.Domain.world.World;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the HelpCommand class.
 * Tests singleton behavior, command execution, and response format.
 */
public class HelpCommandTest {

    @Mock
    private World mockWorld;

    private HelpCommand helpCommand;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        helpCommand = HelpCommand.getInstance();
    }

    @Test
    void testSingletonPattern() {
        // Test that getInstance returns the same instance
        HelpCommand instance1 = HelpCommand.getInstance();
        HelpCommand instance2 = HelpCommand.getInstance();

        assertSame(instance1, instance2, "getInstance should return the same instance");
    }

    @Test
    void testCommandName() {
        // Test that the command name is correctly set
        assertEquals("help", helpCommand.getName(), "Command name should be 'help'");
    }

    @Test
    void testExecuteReturnsValidJsonResponse() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);

        // Verify response is not null
        assertNotNull(response, "Response should not be null");

        // Verify response has required fields
        assertTrue(response.has("result"), "Response should have 'result' field");
        assertTrue(response.has("data"), "Response should have 'data' field");
    }

    @Test
    void testExecuteResponseResult() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);

        // Verify result is "OK"
        assertEquals("OK", response.get("result").getAsString(),
                "Result should be 'OK'");
    }

    @Test
    void testExecuteResponseDataStructure() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);
        JsonObject data = response.getAsJsonObject("data");

        // Verify data object exists and has message field
        assertNotNull(data, "Data object should not be null");
        assertTrue(data.has("message"), "Data should have 'message' field");
    }

    @Test
    void testHelpMessageContent() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);
        JsonObject data = response.getAsJsonObject("data");
        String message = data.get("message").getAsString();

        // Verify help message contains expected commands
        assertNotNull(message, "Help message should not be null");
        assertFalse(message.isEmpty(), "Help message should not be empty");

        // Check for key commands in the help message
        assertTrue(message.contains("HELP"), "Help message should contain HELP command");
        assertTrue(message.contains("STATE"), "Help message should contain STATE command");
        assertTrue(message.contains("LAUNCH"), "Help message should contain LAUNCH command");
        assertTrue(message.contains("FORWARD"), "Help message should contain FORWARD command");
        assertTrue(message.contains("BACK"), "Help message should contain BACK command");
        assertTrue(message.contains("TURN"), "Help message should contain TURN command");
        assertTrue(message.contains("LOOK"), "Help message should contain LOOK command");
        assertTrue(message.contains("REPAIR"), "Help message should contain REPAIR command");
        assertTrue(message.contains("RELOAD"), "Help message should contain RELOAD command");
        assertTrue(message.contains("FIRE"), "Help message should contain FIRE command");
    }

    @Test
    void testHelpMessageFormat() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);
        JsonObject data = response.getAsJsonObject("data");
        String message = data.get("message").getAsString();

        // Verify the introductory line is present
        assertTrue(message.contains("I can understand these commands:"),
                "Help message should start with introductory line");

        // Verify command descriptions contain proper formatting
        assertTrue(message.contains("<steps>"), "Help message should contain parameter placeholders");
        assertTrue(message.contains("<type>"), "Help message should contain type parameter");
        assertTrue(message.contains("<name>"), "Help message should contain name parameter");
        assertTrue(message.contains("<left|right>"), "Help message should contain direction options");
    }

    @Test
    void testExecuteWithNullWorld() {
        // Test that execute works even with null world (since help doesn't use world)
        JsonObject response = helpCommand.execute(null);

        assertNotNull(response, "Response should not be null even with null world");
        assertEquals("OK", response.get("result").getAsString(),
                "Result should be 'OK' even with null world");
    }

    @Test
    void testMultipleExecuteCalls() {
        // Test that multiple execute calls return consistent results
        JsonObject response1 = helpCommand.execute(mockWorld);
        JsonObject response2 = helpCommand.execute(mockWorld);

        assertEquals(response1.get("result").getAsString(),
                response2.get("result").getAsString(),
                "Multiple execute calls should return consistent results");

        JsonObject data1 = response1.getAsJsonObject("data");
        JsonObject data2 = response2.getAsJsonObject("data");

        assertEquals(data1.get("message").getAsString(),
                data2.get("message").getAsString(),
                "Multiple execute calls should return identical help messages");
    }

    @Test
    void testJsonResponseStructureIntegrity() {
        // Execute the help command
        JsonObject response = helpCommand.execute(mockWorld);

        // Verify the complete JSON structure
        assertEquals(2, response.size(), "Response should have exactly 2 top-level fields");

        JsonObject data = response.getAsJsonObject("data");
        assertEquals(1, data.size(), "Data object should have exactly 1 field");

        // Verify no unexpected null values
        assertFalse(response.get("result").isJsonNull(), "Result should not be null");
        assertFalse(response.get("data").isJsonNull(), "Data should not be null");
        assertFalse(data.get("message").isJsonNull(), "Message should not be null");
    }
}