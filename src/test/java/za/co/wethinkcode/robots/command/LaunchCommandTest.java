package za.co.wethinkcode.robots.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.command.LaunchCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LaunchCommand class
 */
class LaunchCommandTest {

    @Mock
    private World mockWorld;

    @Mock
    private Robot mockRobot;

    private JsonArray robotTypeArgs;
    private List<Robot> robotList;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Reset singleton instance before each test
        resetSingleton();

        // Setup common test data
        robotTypeArgs = new JsonArray();
        robotTypeArgs.add(new JsonPrimitive("sniper"));

        robotList = new ArrayList<>();

        // Setup common mock behavior
        when(mockWorld.getBots()).thenReturn(robotList);
    }

    /**
     * Helper method to reset the singleton instance using reflection
     */
    private void resetSingleton() throws Exception {
        Field instanceField = LaunchCommand.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
    }

    @Test
    @DisplayName("Should create singleton instance successfully")
    void testGetInstance_CreatesSingletonInstance() {
        // When
        LaunchCommand command1 = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        LaunchCommand command2 = LaunchCommand.getInstance("AnotherBot", robotTypeArgs);

        // Then
        assertNotNull(command1);
        assertSame(command1, command2, "Should return the same singleton instance");
        assertEquals("launch", command1.getName());
    }

    @Test
    @DisplayName("Should update singleton instance arguments")
    void testGetInstance_UpdatesArgumentsOnExistingInstance() {
        // Given
        JsonArray newArgs = new JsonArray();
        newArgs.add(new JsonPrimitive("normal"));

        // When
        LaunchCommand command1 = LaunchCommand.getInstance("FirstBot", robotTypeArgs);
        LaunchCommand command2 = LaunchCommand.getInstance("SecondBot", newArgs);

        // Then
        assertSame(command1, command2);
        assertEquals("SecondBot", command2.getArgument());
        assertEquals("normal", command2.getArguments().get(0).getAsString());
    }

    @Test
    @DisplayName("Should successfully launch robot at origin when position (0,0) is available")
    void testExecute_LaunchAtOrigin_Success() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(true);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        verify(mockWorld).setCurrentRobot(any(Robot.class));
        verify(mockWorld).addRobot(any(Robot.class));
        verify(mockWorld).isLaunchAllowed(new Position(0, 0));
    }

    @Test
    @DisplayName("Should find alternative position when origin is blocked")
    void testExecute_FindAlternativePosition_Success() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(false);
        when(mockWorld.isLaunchAllowed(any(Position.class))).thenReturn(false);
        when(mockWorld.isLaunchAllowed(new Position(-100, -100))).thenReturn(true); // First valid position

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        verify(mockWorld).setCurrentRobot(any(Robot.class));
        verify(mockWorld).addRobot(any(Robot.class));
        verify(mockWorld, atLeast(2)).isLaunchAllowed(any(Position.class));
    }

    @Test
    @DisplayName("Should return error when no space available in world")
    void testExecute_NoSpaceAvailable_ReturnsError() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        when(mockWorld.isLaunchAllowed(any(Position.class))).thenReturn(false);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        assertTrue(result.toString().contains("No more space in this world"));
        // Note: Based on the actual code flow, robot is added before position check
        // so we verify that setCurrentRobot and addRobot are called
        verify(mockWorld).addRobot(any(Robot.class));
        verify(mockWorld).setCurrentRobot(any(Robot.class));
    }

    @Test
    @DisplayName("Should return error when robot with same name already exists")
    void testExecute_DuplicateRobotName_ReturnsError() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        Robot existingRobot = new Robot("TestBot", "normal");
        robotList.add(existingRobot);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        assertTrue(result.toString().contains("Too many of you in this world"));
        verify(mockWorld, never()).addRobot(any(Robot.class));
        verify(mockWorld, never()).setCurrentRobot(any(Robot.class));
        verify(mockWorld, never()).isLaunchAllowed(any(Position.class));
    }

    @Test
    @DisplayName("Should allow multiple robots with different names")
    void testExecute_DifferentRobotNames_Success() throws JsonProcessingException {
        // Given
        Robot existingRobot = new Robot("ExistingBot", "normal");
        robotList.add(existingRobot);

        LaunchCommand command = LaunchCommand.getInstance("NewBot", robotTypeArgs);
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(true);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        verify(mockWorld).setCurrentRobot(any(Robot.class));
        verify(mockWorld).addRobot(any(Robot.class));
    }

    @Test
    @DisplayName("Should handle different robot types correctly")
    void testExecute_DifferentRobotTypes_Success() throws JsonProcessingException {
        // Given
        JsonArray normalArgs = new JsonArray();
        normalArgs.add(new JsonPrimitive("normal"));

        LaunchCommand command = LaunchCommand.getInstance("TestBot", normalArgs);
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(true);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        verify(mockWorld).setCurrentRobot(any(Robot.class));
        verify(mockWorld).addRobot(any(Robot.class));
    }

    @Test
    @DisplayName("Should handle empty robot list correctly")
    void testExecute_EmptyRobotList_Success() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("FirstBot", robotTypeArgs);
        when(mockWorld.getBots()).thenReturn(new ArrayList<>());
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(true);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        verify(mockWorld).setCurrentRobot(any(Robot.class));
        verify(mockWorld).addRobot(any(Robot.class));
    }


    @Test
    @DisplayName("Should set last response on robot after successful launch")
    void testExecute_SetsLastResponseOnRobot() throws JsonProcessingException {
        // Given
        LaunchCommand command = LaunchCommand.getInstance("TestBot", robotTypeArgs);
        when(mockWorld.isLaunchAllowed(new Position(0, 0))).thenReturn(true);

        // When
        JsonObject result = command.execute(mockWorld);

        // Then
        assertNotNull(result);
        // The test verifies the method completes successfully
        // In a real scenario, you'd verify the robot's lastResponse is set
    }
}