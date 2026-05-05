package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * As a player,
 * I want to look around the world
 * and see robots and obstacles
 * so that I know where my enemies are and I don't fall into death pits.
 */

public class LookAroundTests2x2 extends TestHelper {
    private final static int DEFAULT_PORT = 5002;
    private final static String DEFAULT_IP = "localhost";
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();

    @BeforeEach
    void connectToServer() throws InterruptedException, IOException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
        assertTrue(serverClient.isConnected());
    }

    @Override
    protected String getDefaultServerArgs() {
        return "-p 5002 -s 2 -o 0,1";
    }

    @AfterEach
    void disconnect() {
        serverClient.disconnect();
    }

    @Test
    void seeAnObstacle() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        // Given a world of size 2x2
        // and the world has an obstacle at coordinate [0,1]
        // and I have successfully launched a robot to the world
        String launchRobot = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(launchRobot);

        //When I ask the robot to look
        String request = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"look\"," +
                "  \"arguments\": []" +
                "}";
        JsonNode actual = serverClient.sendRequest(request);
        System.out.println(actual);

        //Then I should get an response back with an object of type OBSTACLE at a distance of 1 step.
        assertNotNull(actual.get("result"));
        assertEquals("OK", actual.get("result").asText());
        assertNotNull(actual.get("data"));
        assertNotNull(actual.get("data").get("objects"));

        JsonNode objects = actual.get("data").get("objects");
        Set<String> expDirections = Set.of("NORTH", "EAST", "SOUTH", "WEST");
        Set<String> expType = Set.of("OBSTACLE", "EDGE");
        Set<String> actDirection = new HashSet<>();
        Set<String> actType = new HashSet<>();

        for (JsonNode obj : objects) {
            assertEquals(1, obj.get("distance").asInt());
            actDirection.add(obj.get("direction").asText());
            actType.add(obj.get("type").asText());
        }
        assertEquals(expDirections, actDirection);
        assertEquals(expType, actType);
    }

    @Test
    void seeRobotsAndObstacles() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        //Given a world size of 2x2
        //And the world has an obstacle at coordinate [0,1]
        //And I successfully launched 8 robots into the world
        ArrayList<RobotWorldClient> clients = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            clients.add(new RobotWorldJsonClient());
            clients.get(i).connect(DEFAULT_IP, DEFAULT_PORT);

            String launchRobot = "{" +
                    "  \"robot\": \"HAL" + i + 1 + "\"," +
                    "  \"command\": \"launch\"," +
                    "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                    "}";

            JsonNode response = clients.get(i).sendRequest(launchRobot);

        }

        //When I ask the first robot to look
        String request = "{" +
                "  \"robot\": \"HAL01\"," +
                "  \"command\": \"look\"," +
                "  \"arguments\": []" +
                "}";

        //Then I should get a response back with
        //one object being an OBSTACLE that is one step away
        //and three objects should be ROBOTs that is one step away
        JsonNode actual = clients.get(0).sendRequest(request);
        System.out.println(actual);

        assertNotNull(actual.get("result"));
        assertEquals("OK", actual.get("result").asText());
        assertNotNull(actual.get("data"));
        assertNotNull(actual.get("data").get("objects"));

        JsonNode objects = actual.get("data").get("objects");
        Set<String> expDirections = Set.of("NORTH", "EAST", "SOUTH", "WEST");
        Set<String> expType = Set.of("OBSTACLE", "EDGE", "ROBOT");
        Set<String> actDirection = new HashSet<>();
        Set<String> actType = new HashSet<>();

        for (JsonNode obj : objects) {
            assertEquals(1, obj.get("distance").asInt());
            actDirection.add(obj.get("direction").asText());
            actType.add(obj.get("type").asText());
        }
        assertEquals(expDirections, actDirection);
        assertEquals(expType, actType);

    }
}