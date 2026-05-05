package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import za.co.wethinkcode.robots.Domain.command.MineCommand;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.Direction;

public class MineCommandTest {

    private MineCommand mineCommand;
    private World mockWorld;
    private Robot mockRobot;

    @BeforeEach
    public void setUp() {
        mineCommand = MineCommand.getInstance();
        mockWorld = mock(World.class);
        mockRobot = mock(Robot.class);
    }

    @Test
    public void testSingletonInstance() {
        MineCommand instance1 = MineCommand.getInstance();
        MineCommand instance2 = MineCommand.getInstance();
        assertSame(instance1, instance2);
    }

    @Test
    public void testNoRobotReturnsError() {
        when(mockWorld.getCurrentRobot()).thenReturn(null);

        JsonObject result = mineCommand.execute(mockWorld);

        assertEquals("ERROR", result.get("result").getAsString());
    }

    @Test
    public void testNonBomberReturnsError() {
        when(mockWorld.getCurrentRobot()).thenReturn(mockRobot);
        when(mockRobot.getType()).thenReturn("sniper");

        JsonObject result = mineCommand.execute(mockWorld);

        assertEquals("ERROR", result.get("result").getAsString());
    }

}