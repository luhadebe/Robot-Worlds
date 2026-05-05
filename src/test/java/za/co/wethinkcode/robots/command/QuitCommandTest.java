package za.co.wethinkcode.robots.command;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.command.QuitCommand;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.Infrastructure.server.MultiServerEngine;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuitCommandTest {

    private QuitCommand quitCommand;
    private MultiServerEngine mockServer;
    private World mockWorld;

    @BeforeEach
    void setUp() {
        quitCommand = QuitCommand.getInstance();
        mockServer = mock(MultiServerEngine.class);
        mockWorld = mock(World.class);
    }

    @Test
    void testSingletonInstance() {
        QuitCommand instance1 = QuitCommand.getInstance();
        QuitCommand instance2 = QuitCommand.getInstance();
        assertSame(instance1, instance2, "QuitCommand should be a singleton");
    }

    @Test
    void testExecuteReturnsJsonObject() {
        JsonObject result = quitCommand.execute(mockWorld);
        assertNotNull(result, "execute() should return a JsonObject");
        assertTrue(result.entrySet().isEmpty(), "Returned JsonObject should be empty");
    }

    @Test
    void testQuitCallsBroadcastAndShutdown() throws IOException {
        quitCommand.quit(mockServer);

        verify(mockServer, times(1)).broadcastMessage("quit");
        verify(mockServer, times(1)).shutdown();
    }

    @Test
    void testQuitHandlesIOException() throws IOException {
        doThrow(new IOException("Server failure")).when(mockServer).shutdown();

        // This should not throw, exception is caught inside quit()
        assertDoesNotThrow(() -> quitCommand.quit(mockServer));

        verify(mockServer, times(1)).broadcastMessage("quit");
        verify(mockServer, times(1)).shutdown();
    }
}

