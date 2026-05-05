package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * As a player
 * I want to launch my robot in the online robot world
 * So that I can break the record for the most robot kills
 */
public class LaunchRobotTestsWorld2x2 extends TestHelper {
    private final static int DEFAULT_PORT = 5001;
    private final static String DEFAULT_IP = "localhost";
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();

    @Override
    protected String getDefaultServerArgs() {
        return "-s 2 -p 5001";
    }

    /**
     * Given a world of size 2x2
     * and robot "HAL" has already been launched into the world
     * When I launch robot "R2D2" into the world
     * Then the launch should be successful
     * and a randomly allocated position of R2D2 should be returned.
     */
    @AfterEach
    void disconnect() {
        serverClient.disconnect();
    }

    @Test
    void playerIsAbleToLaunchAnotherRobot() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();

        //connect first robot
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
        assertTrue(serverClient.isConnected());
        //connect 2nd robot
        RobotWorldClient serverClient2 = new RobotWorldJsonClient();
        serverClient2.connect(DEFAULT_IP, DEFAULT_PORT);

        String request = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);
        assertNotNull(response.get("result"));
        System.out.println(response);
        assertTrue(response.get("result").asText().contains("OK"));

        request = "{" +
                "  \"robot\": \"R2D2\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"sniper\",\"0\",\"0\"]" +
                "}";
        response = serverClient2.sendRequest(request);
        assertNotNull(response.get("result"));
        System.out.println(response);
        assertTrue(response.get("result").asText().contains("OK"));
        serverClient.disconnect();
        serverClient2.disconnect();


    }

    @Test
    void TheWorldIsFullyOccupiedByOtherRobots() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        // list of 10 clients
        String request;
        JsonNode response;
        ArrayList<RobotWorldClient> clients = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            clients.add(new RobotWorldJsonClient());
            clients.getLast().connect(DEFAULT_IP, DEFAULT_PORT);

            request = "{" +
                    "  \"robot\": \"HAL" + i + 1 + "\"," +
                    "  \"command\": \"launch\"," +
                    "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                    "}";
            response = clients.get(i).sendRequest(request);
            if (i == 9) {
                assertTrue(response.get("result").asText().contains("ERROR"));
                assertTrue(response.get("data").get("message").asText().contains("No more space in this world"));
            }
        }


    }

    @Test
    void launchWithAnObstacle() throws IOException, InterruptedException {

        String request;
        JsonNode response;
        boolean condition1;
        boolean condition2;

        //Given that I am connected to a robot worlds server
        setTestServerArgs("-s 2 -p 5002 -o 1,1");  // obstacle at 1,1
        startServer();
        RobotWorldClient client;
        for (int i = 0; i < 8; i++) {
            client = new RobotWorldJsonClient();
            client.connect(DEFAULT_IP, 5002);
            assertTrue(client.isConnected());

            request = "{" +
                    "  \"robot\": \"HAL" + i + 1 + "\"," +
                    "  \"command\": \"launch\"," +
                    "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                    "}";
            response = client.sendRequest(request);

            System.out.println(response);
            // Then I should get a valid response from the server
            assertNotNull(response.get("result"));
            assertEquals("OK", response.get("result").asText());

            condition1 = (response.get("data").get("position").get(0).asInt() == 1);
            condition2 = (response.get("data").get("position").get(1).asInt() == 1);
            assertFalse(condition1 && condition2);


        }


        // When I send a valid launch request to the serve

        // And the position should be (x:0, y:0)


        //And the world is a size of 2x2
        // world cli configuration

        //And the world has an obstacle at [1,1]
        // isEmpty, space,

        //When I send a launch request to the server
        //

        //And I launch multiple robots into the world
        //

        //Then each robot cannot be in position [1,1]
        // "occupied by an obstacle" Position equals
    }

    @Test
    void worldWithAnObstacleIsFull() throws IOException, InterruptedException {

        String request;
        JsonNode response;
        boolean condition1;
        boolean condition2;

        //Given that I am connected to a robot worlds server
        setTestServerArgs("-s 2 -p 5002 -o 1,1");  // obstacle at 1,1
        startServer();
        RobotWorldClient client;
        for (int i = 0; i < 9; i++) {
            client = new RobotWorldJsonClient();
            client.connect(DEFAULT_IP, 5002);
            assertTrue(client.isConnected());

            request = "{" +
                    "  \"robot\": \"HAL" + i + 1 + "\"," +
                    "  \"command\": \"launch\"," +
                    "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                    "}";
            response = client.sendRequest(request);

            System.out.println(response);
            // Then I should get a valid response from the server
            if (i != 8) {
                assertNotNull(response.get("result"));
                assertEquals("OK", response.get("result").asText());
            } else {
                assertNotNull(response.get("result"));
                assertEquals("ERROR", response.get("result").asText());
                assertEquals("No more space in this world", response.get("data").get("message").asText());
            }


        }
    }

}