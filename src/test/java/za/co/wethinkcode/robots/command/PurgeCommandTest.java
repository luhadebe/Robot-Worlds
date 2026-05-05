package za.co.wethinkcode.robots.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.command.PurgeCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class PurgeCommandTest {

    private PurgeCommand purgeCommand;
    private World mockWorld;
    private Robot mockRobot;

    @BeforeEach
    void setUp() {
        purgeCommand = PurgeCommand.getInstance();
        mockWorld = mock(World.class);
        mockRobot = mock(Robot.class);
    }

    @Test
    void testPurgeRobotSuccessfully() {
        // Arrange
        when(mockRobot.getName()).thenReturn("TestBot");
        when(mockWorld.getRobots()).thenReturn(Collections.singletonList(mockRobot));
        doNothing().when(mockWorld).deleteDeadBots();

        JsonArray args = new JsonArray();
        args.add("TestBot");
        purgeCommand.setArguments(args);

        // Act
        JsonObject result = purgeCommand.execute(mockWorld);

        // Assert
        assertEquals("OK", result.get("result").getAsString());
        assertTrue(result.get("data").getAsJsonObject().get("message").getAsString()
                .contains("has been purged"));
        verify(mockRobot).setStatus(OperationalStatus.DEAD);
        verify(mockWorld).deleteDeadBots();
    }

    @Test
    void testRobotNotFound() {
        when(mockWorld.getRobots()).thenReturn(Collections.emptyList());
        doNothing().when(mockWorld).deleteDeadBots();

        JsonArray args = new JsonArray();
        args.add("UnknownBot");
        purgeCommand.setArguments(args);

        JsonObject result = purgeCommand.execute(mockWorld);

        assertEquals("ERROR", result.get("result").getAsString());
        assertTrue(result.get("data").getAsJsonObject().get("message").getAsString()
                .contains("not found"));
    }

    @Test
    void testMissingRobotName() {
        purgeCommand.setArguments(new JsonArray()); // Empty args

        JsonObject result = purgeCommand.execute(mockWorld);

        assertEquals("ERROR", result.get("result").getAsString());
        assertTrue(result.get("data").getAsJsonObject().get("message").getAsString()
                .contains("Did not get robot name"));
    }

    @Test
    void testExceptionHandling() {
        purgeCommand.setArguments(null); // Force NullPointerException

        JsonObject result = purgeCommand.execute(mockWorld);

        assertEquals("ERROR", result.get("result").getAsString());
        assertTrue(result.get("data").getAsJsonObject().get("message").getAsString()
                .startsWith("Error purging robot"));
    }
}
