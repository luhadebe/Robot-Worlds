package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * As a player
 * I want to be able to send a look command to the robot
 * So that it can tell me what it sees in the world
 */

public class LookAroundTests1x1 extends TestHelper {
    private final static int DEFAULT_PORT = 5001;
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
        return "-s 1 -p 5001";
    }

    @AfterEach
    void disconnect() {
        serverClient.disconnect();
    }


    @Test
    void lookAroundEmptyWorld() throws IOException, InterruptedException {

        //Given that I am connected to a running robot worlds sever
        assertTrue(serverClient.isConnected());

        //And have launched a robot to the world
        String launchRobot = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(launchRobot);

        //Given that my robot can ONLY see ahead in any of the four directions which it is facing,
        //and the directions are either North, East, South, West
        //When I send a valid look command
        String request = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"look\"," +
                "  \"arguments\": []" +
                "}";
        JsonNode actual = serverClient.sendRequest(request);

        //Then I should get a valid response from the sever showing all the worlds edges and their distance.
        assertNotNull(actual.get("result"));
        assertEquals("OK", actual.get("result").asText());
        assertNotNull(actual.get("data"));
        assertNotNull(actual.get("data").get("objects"));

        JsonNode objects = actual.get("data").get("objects");
//        Set<String> expected = Set.of("NORTH", "EAST");
//        Set<String> actualDirection = new HashSet<>();
        assertEquals(4, objects.size());
        for (JsonNode obj : objects) {
            assertEquals("EDGE", obj.get("type").asText());
            //assertEquals(1,obj.get("distance").asInt());
        }
        //assertEquals(expected, actualDirection);

    }

    @Test
    void invalidLookShouldFail() throws IOException, InterruptedException {

        //Given that I am connected to a running robot worlds sever
        assertTrue(serverClient.isConnected());

        //And have launched a robot to the world
        String launchRobot = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(launchRobot);

        //When I send an invalid look command e.g "lok"
        String request = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"lok\"," +
                "  \"arguments\": []" +
                "}";
        JsonNode actual = serverClient.sendRequest(request);

        //Then I should get an error response
        assertNotNull(actual.get("result"));
        assertEquals("ERROR", actual.get("result").asText());

        //And the message "Unsupported command"
        assertNotNull(actual.get("data"));
        assertNotNull(actual.get("data").get("message"));
        assertTrue(actual.get("data").get("message").asText().contains("Unsupported command"));
    }
}
