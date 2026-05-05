package za.co.wethinkcode.robots.acceptancetests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Infrastructure.server.MultiServerEngine;
import za.co.wethinkcode.robots.Infrastructure.server.MultiServers;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * As a huge fan of certain talented RobotWorld creators,
 * I wish to be able to load a RobotWorld from a database created using the server’s SAVE command,
 * by entering a RESTORE command to my server console, thus restoring a live, playable world to my server,
 * So that I can run robots in the world stored in my vast RobotWorld database.
 */

public class RestoreWorldInDatabase {

    private static final int TEST_PORT = 5000;
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();
    private Thread serverThread;

    void setupServer(String[] args) {
        serverThread = new Thread(() -> {
            try {
                MultiServers.main(args);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.start();

        waitForServerToBeReady();
    }

    private void waitForServerToBeReady() {
        int retries = 10;
        int delay = 500; // milliseconds
        while (retries > 0) {
            try (Socket socket = new Socket("localhost", TEST_PORT)) {
                return;
            } catch (UnknownHostException | SocketException e) {
                retries--;
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ignored) {
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        throw new IllegalStateException("Server did not start within the expected time.");
    }

    /**
     * This method tears down the server after each test.
     * It properly shuts down the server and interrupts the server thread.
     */
    @AfterEach
    void tearDownServer() throws IOException, SQLException {
        MultiServerEngine server = MultiServers.getServer();
        if (server != null) {
            server.shutdown();
        }

        if (serverThread != null) {
            serverThread.interrupt();
        }

        WorldDb db = new WorldDb("robotworlds.db");
        db.connect();

        try {
            db.deleteWorldByName("Jozi");
        } catch (Exception e) {
            // Log and ignore — it's okay if the world wasn't found
            System.out.println("Teardown skipped for 'Jozi': " + e.getMessage());
        }

        db.disconnect();
    }


    @Test
    void successfullyRestoringSavedWorld() {
        // Given a previously saved world called "Jozi" exists in the database
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        System.setOut(printStream);

        setupServer(new String[]{"-p", "5000", "-s", "6", "-o", "1,1", "-o", "0,0", "-o", "-1,1"});
        MultiServers.processCommand("save Jozi", MultiServers.getServer().getWorld());

        // When I enter RESTORE Jozi into the server console
        MultiServers.processCommand("restore Tana", MultiServers.getServer().getWorld());
        // Then the server should load all the world data (size, obstacles) from the database
        // And set the loaded world as the current active world
        // And confirm with a message like World "Restored world: Jozi".
        String output = outputStream.toString();
        assertTrue(output.contains("Restored world: Tana"));
    }

    @Test
    void restoringANonExistingWorld() {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        System.setOut(printStream);

        // Given I try to restore a world named "Jozi" which was never saved
        setupServer(new String[]{"-p", "5000", "-s", "2"});
        MultiServers.processCommand("save Capetown", MultiServers.getServer().getWorld());

        // When I type RESTORE Jozi
        MultiServers.processCommand("restore Jozi", MultiServers.getServer().getWorld());
        // Then I should receive an error message: World with name Jozi not found.".
        // And the current world remains unchanged.
        String output = outputStream.toString();
        //assertEquals("this", output);
        assertTrue(output.contains("World with name 'Jozi' not found."));


    }

}
