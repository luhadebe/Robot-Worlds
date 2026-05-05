package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.Direction;
import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.command.StateCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StateCommandTest {

    private World mockWorld;
    private Robot mockRobot;
    private StateCommand stateCommand;

    /**
     * Prepares mocks and command instance before each test.
     * Sets up the world and robot mocks.
     */
    @BeforeEach
    void setUp() {
        mockWorld = mock(World.class);

        mockRobot = mock(Robot.class);
        stateCommand = new StateCommand();
    }

    /**
     * Tests the state command execution when the current robot exists.
     * Verifies that the response contains the expected result and data.
     */
    @Test
    @DisplayName("When current robot exists, execute returns OK with full state information")
    void execute_currentRobotExists_returnsOkResponse() {
        when(mockWorld.getCurrentRobot()).thenReturn(mockRobot);
        when(mockRobot.getPosition()).thenReturn(new Position(0, 0));
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.NORTH);
        when(mockRobot.getVisibility()).thenReturn(5);
        when(mockRobot.getShields()).thenReturn(0);
        when(mockRobot.getShots()).thenReturn(0);
        when(mockRobot.getStatus()).thenReturn(OperationalStatus.NORMAL);

        JsonObject response = stateCommand.execute(mockWorld);

        assertNotNull(response);
        assertEquals("OK", response.get("result").getAsString());
        assertTrue(response.has("data"));
        assertTrue(response.has("state"));

        JsonObject data = response.getAsJsonObject("data");
        assertTrue(data.has("visibility"));
        assertTrue(data.has("position"));
        assertTrue(data.has("objects"));

        JsonObject state = response.getAsJsonObject("state");
        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }

    /**
     * Tests the state command execution when no current robot exists.
     * Verifies that the response contains an error result and appropriate message.
     */
    @Test
    @DisplayName("When no current robot exists, execute returns ERROR and no active robot message")
    void execute_noCurrentRobot_returnsErrorResponse() {
        when(mockWorld.getCurrentRobot()).thenReturn(null);

        JsonObject response = stateCommand.execute(mockWorld);

        assertNotNull(response);
        assertEquals("ERROR", response.get("result").getAsString());
        assertTrue(response.has("data"));
        JsonObject data = response.getAsJsonObject("data");
        assertTrue(data.get("message").getAsString().contains("Robot does not exist"));
        assertFalse(response.has("state"));
    }

    /**
     * Tests the state command execution when the current robot is not initialized.
     * Verifies that the response contains an error result and appropriate message.
     */
    @Test
    @DisplayName("Command name should be 'state'")
    void getName_returnsCorrectCommandName() {
        assertEquals("state", stateCommand.getName());
    }

    /**
     * Tests the state command execution when the current robot is not initialized.
     * Verifies that the response contains an error result and appropriate message.
     */
    @Test
    @DisplayName("getArgument should be null for StateCommand")
    void getArgument_returnsNull() {
        assertNull(stateCommand.getArgument());
    }

    /**
     * Tests the state command execution when the current robot is not initialized.
     * Verifies that the response contains an error result and appropriate message.
     */
    @Test
    @DisplayName("getArguments (JsonArray) should be null for StateCommand")
    void getArguments_JsonArray_returnsNull() {
        assertNull(stateCommand.getArguments());
    }

    /**
     * Verifies singleton behavior of getInstance().
     */
    @Test
    @DisplayName("getInstance should return the same instance (Singleton check)")
    void getInstance_returnsSingletonInstance() {
        StateCommand instance1 = StateCommand.getInstance();
        StateCommand instance2 = StateCommand.getInstance();
        assertSame(instance1, instance2);
    }
}
