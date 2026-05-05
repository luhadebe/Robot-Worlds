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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * As a RobotWorld creator,
 * I wish to save my carefully constructed RobotWorld to a database
 * by entering a SAVE command on the server console,
 * So that I can use the same world with different collections of robots and on more than one occasion.
 */

public class SaveTheWorldInADatabase {

    private static final int TEST_PORT = 5000;
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(outputStream);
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
        try {
            WorldDb db = new WorldDb("robotworlds.db");
            db.connect();
            db.deleteWorldByName("TestWorldTest");
            db.disconnect();
        } catch (Exception e) {
        }
    }

    @Test
    void SuccessfulSaveOfRobotWorld() throws IOException, InterruptedException {
        // Redirect System.out to capture output

        System.setOut(printStream);

        //Given: A RobotWorld admin has created a world with obstacles, pits(but no robots).
        // When: The admin enters the SAVE command on the server console.
        setupServer(new String[]{"-p", "5000", "-s", "4", "-o", "1,1", "-o", "0,0", "-o", "-1,1"});
        MultiServers.processCommand("save TestWorldTest", MultiServers.getServer().getWorld());

        String output = outputStream.toString();

        // The system confirms with a message: "Successfully saved world: "
        assertTrue(output.contains("Successfully saved world: TestWorldTest..."));


    }

    @Test
    void SaveCommandSavesCorrectWorld() {
        System.setOut(printStream);
        setupServer(new String[]{"-p", "5000", "-s", "4", "-o", "1,1", "-o", "0,0", "-o", "-1,1"});
        MultiServers.processCommand("save TestWorldTest", MultiServers.getServer().getWorld());
        MultiServers.processCommand("worlds", MultiServers.getServer().getWorld());
        String output = outputStream.toString();
        String[] outputLines = output.split("\n");
        String line = outputLines[outputLines.length - 1];
        assertTrue(line.contains("TestWorldTest")); //world name
        assertTrue(line.contains("4")); //world size
        assertTrue(line.contains("3")); //number of obstackes

    }

    @Test
    void SaveWithSameWorldNameShouldFail() {
        System.setOut(printStream);
        setupServer(new String[]{"-p", "5000", "-s", "4", "-o", "1,1"});
        MultiServers.processCommand("save TestWorldTest", MultiServers.getServer().getWorld());
        String output = outputStream.toString();
        MultiServers.processCommand("save TestWorldTest", MultiServers.getServer().getWorld());
        output = outputStream.toString();
        String[] outputLines = output.split("\n");

        String line = outputLines[outputLines.length - 1];
        assertEquals("Could Not Save World... : 'TestWorldTest' already Exists!", line);

    }

    @Test
    void SaveWithoutSpecifyingNameShouldFail() {
        System.setOut(printStream);
        setupServer(new String[]{"-p", "5000", "-s", "4", "-o", "1,1"});
        MultiServers.processCommand("save", MultiServers.getServer().getWorld());
        String output = outputStream.toString();
        String[] outputLines = output.split("\n");
        assertTrue(outputLines[outputLines.length - 1].contains("Error: Did not get World name; 'save <world name>'"));
    }

}
