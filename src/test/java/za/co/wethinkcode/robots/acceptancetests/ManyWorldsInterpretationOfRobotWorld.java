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

public class ManyWorldsInterpretationOfRobotWorld {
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

    void deleteWorld(String worldName) {
        try {
            WorldDb db = new WorldDb("robotworlds.db");
            db.connect();
            db.deleteWorldByName(worldName);
            db.disconnect();
        } catch (Exception e) {
        }
    }

    @Test
    void dataBaseHasManyWorlds() {
        System.setOut(printStream);
        setupServer(new String[]{"-p", "5000", "-s", "4", "-o", "1,1", "-o", "0,0", "-o", "-1,1"});
        MultiServers.processCommand("worlds", MultiServers.getServer().getWorld());
        String output = outputStream.toString();
        //inserting two worlds
        MultiServers.processCommand("save TestWorldTest1", MultiServers.getServer().getWorld());
        MultiServers.processCommand("save TestWorldTest2", MultiServers.getServer().getWorld());
        MultiServers.processCommand("worlds", MultiServers.getServer().getWorld());

        String output2 = outputStream.toString();
        String[] lines = output.split("\n");
        // splitting the output to obtain worlds list
        String worlds1 = output.split("---------------- ------- ----------------------")[1];
        String worlds2 = output2.split("---------------- ------- ----------------------")[2];
        //check if two more worlds were added in the database
        assertEquals(worlds2.split("\n").length, worlds1.split("\n").length + 2);

        deleteWorld("TestWorldTest1");
        deleteWorld("TestWorldTest2");


    }
}
