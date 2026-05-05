package za.co.wethinkcode.robots.DataBaseTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.command.RestoreCommand;
import za.co.wethinkcode.robots.Domain.world.World;

import java.lang.reflect.Field;
import java.sql.SQLException;

import static org.mockito.Mockito.*;

class RestoreCommandTest {

    private World mockWorld;
    private WorldDb mockDb;
    private RestoreCommand restoreCommand;

    @BeforeEach
    void setUp() throws Exception {
        mockWorld = mock(World.class);
        mockDb = mock(WorldDb.class);

        // Create the real RestoreCommand instance
        restoreCommand = new RestoreCommand("test-url");

        // Replace the private final 'db' field with our mock using reflection
        Field dbField = RestoreCommand.class.getDeclaredField("db");
        dbField.setAccessible(true);
        dbField.set(restoreCommand, mockDb);
    }

    @Test
    void testRestoreCallsDbMethodsInOrder() throws Exception {
        restoreCommand.restore(mockWorld, "testWorld");

        verify(mockDb).connect();
        verify(mockDb).restoreWorldByName("testWorld", mockWorld);
        verify(mockDb).disconnect();
    }

    @Test
    void testRestoreHandlesSQLExceptionGracefully() throws Exception {
        // Simulate restore failure by throwing SQLException from restoreWorldByName()
        doThrow(new SQLException("Simulated DB failure"))
                .when(mockDb).restoreWorldByName(anyString(), any(World.class));

        restoreCommand.restore(mockWorld, "testWorld");

        verify(mockDb).connect();
        verify(mockDb).restoreWorldByName("testWorld", mockWorld);
        verify(mockDb).disconnect();
    }

    @Test
    void testSingletonReturnsSameInstance() {
        RestoreCommand instance1 = RestoreCommand.getInstance("db-url-1");
        RestoreCommand instance2 = RestoreCommand.getInstance("db-url-2");

        // Both instances should be exactly the same object in memory
        assert instance1 == instance2 : "Expected singleton instances to be the same";
    }
}
