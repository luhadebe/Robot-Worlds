package za.co.wethinkcode.robots.DataBaseTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.command.SaveCommand;
import za.co.wethinkcode.robots.Domain.world.World;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SaveCommandTest {

    private SaveCommand saveCommand;
    private WorldDb mockDb;
    private World mockWorld;

    @BeforeEach
    void setUp() {
        mockWorld = mock(World.class);
        mockDb = mock(WorldDb.class);

        // Inject mockDb via anonymous subclass
        saveCommand = new SaveCommand("jdbc:test") {
            {
                this.myWorldDb = mockDb;
            }
        };
    }

    @Test
    void testSingletonInstance() {
        SaveCommand instance1 = SaveCommand.getInstance("jdbc:test");
        SaveCommand instance2 = SaveCommand.getInstance("jdbc:test");
        assertSame(instance1, instance2, "SaveCommand should be a singleton");
    }

    @Test
    void testExecuteReturnsNull() throws Exception {
        assertNull(saveCommand.execute(mockWorld), "execute() should return null");
    }

    @Test
    void testSaveCallsDbMethods() throws SQLException {
        String worldName = "TestWorld";
        saveCommand.save(mockWorld, worldName);

        verify(mockDb, times(1)).connect();
        verify(mockDb, times(1)).saveWorldByName(mockWorld, worldName);
        verify(mockDb, times(1)).disconnect();
    }

    @Test
    void testSaveThrowsRuntimeAndSQLExceptionFromSaveWorldByName() throws SQLException {
        SQLException sqlException = new SQLException("DB error on save");
        doThrow(new RuntimeException(sqlException))
                .when(mockDb)
                .saveWorldByName(any(), anyString());

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> saveCommand.save(mockWorld, "FailWorld"));

        assertInstanceOf(SQLException.class, thrown.getCause());
        assertEquals("DB error on save", thrown.getCause().getMessage());

        verify(mockDb, times(1)).connect();
        verify(mockDb, times(1)).saveWorldByName(any(), anyString());
        verify(mockDb, never()).disconnect();
    }
}