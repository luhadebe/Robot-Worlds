package za.co.wethinkcode.robots.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.command.RobotsCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class RobotsCommandTest {

    private RobotsCommand robotsCommand;
    private World mockWorld;
    private Robot mockRobot;

    @BeforeEach
    void setUp() {
        robotsCommand = RobotsCommand.getInstance();
        mockWorld = mock(World.class);
        mockRobot = mock(Robot.class);
    }

    @Test
    void testSingletonInstance() {
        RobotsCommand instance1 = RobotsCommand.getInstance();
        RobotsCommand instance2 = RobotsCommand.getInstance();
        assertSame(instance1, instance2, "RobotsCommand should return the same singleton instance");
    }

    @Test
    void testExecuteReturnsNull() {
        assertNull(robotsCommand.execute(mockWorld), "execute() should return null");
    }

    @Test
    void testPrintRobotsWithNoRobots() throws JsonProcessingException {
        when(mockWorld.getRobots()).thenReturn(new ArrayList<>());

        // This just calls the method to ensure no exceptions
        robotsCommand.printRobots(mockWorld);

        verify(mockWorld, times(1)).getRobots();
    }

    @Test
    void testPrintRobotsWithRobots() throws JsonProcessingException {
        List<Robot> robots = new ArrayList<>();
        robots.add(mockRobot);

        when(mockWorld.getRobots()).thenReturn(robots);
        when(mockRobot.getName()).thenReturn("TestRobot");

        JsonObject mockState = new JsonObject();
        mockState.addProperty("status", "ok");
        when(mockRobot.state()).thenReturn(mockState);

        robotsCommand.printRobots(mockWorld);

        verify(mockWorld, atLeastOnce()).getRobots();
        verify(mockRobot, times(1)).getName();
        verify(mockRobot, times(1)).state();
    }
}
