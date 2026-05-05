package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.Direction;
import za.co.wethinkcode.robots.Domain.command.OrientationCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrientationCommandTest {

    private World mockWorld;
    private Robot mockRobot;

    @BeforeEach
    void setUp() {
        mockWorld = mock(World.class);
        mockRobot = mock(Robot.class);

        when(mockWorld.getCurrentRobot()).thenReturn(mockRobot);
    }

    @Test
    void testSingletonReturnsSameInstance() {
        OrientationCommand cmd1 = OrientationCommand.getInstance();
        OrientationCommand cmd2 = OrientationCommand.getInstance();

        assertSame(cmd1, cmd2, "Expected singleton instances to be the same");
    }

    @Test
    void testExecuteReturnsCorrectMessageAndOrientation() {
        // Arrange: mock the robot’s direction
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.NORTH);

        // Act
        JsonObject response = OrientationCommand.getInstance().execute(mockWorld);

        // Assert
        assertTrue(response.has("result"));
        assertEquals("OK", response.get("result").getAsString());

        JsonObject data = response.getAsJsonObject("data");
        assertEquals("Done", data.get("message").getAsString());
        assertEquals("NORTH", data.get("orientation").getAsString());
    }

    @Test
    void testExecuteWorksForDifferentOrientations() {
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.EAST);
        JsonObject eastResponse = OrientationCommand.getInstance().execute(mockWorld);
        assertEquals("EAST", eastResponse.getAsJsonObject("data").get("orientation").getAsString());

        when(mockRobot.getCurrentDirection()).thenReturn(Direction.SOUTH);
        JsonObject southResponse = OrientationCommand.getInstance().execute(mockWorld);
        assertEquals("SOUTH", southResponse.getAsJsonObject("data").get("orientation").getAsString());
    }

    @Test
    void testExecuteWorksForAllDirections() {
        // Test WEST as well
        when(mockRobot.getCurrentDirection()).thenReturn(Direction.WEST);
        JsonObject westResponse = OrientationCommand.getInstance().execute(mockWorld);
        assertEquals("WEST", westResponse.getAsJsonObject("data").get("orientation").getAsString());
    }

    @Test
    void testExecuteWithNullRobot() {
        when(mockWorld.getCurrentRobot()).thenReturn(null);
        assertThrows(NullPointerException.class, () ->
                OrientationCommand.getInstance().execute(mockWorld));
    }
}
