package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class MoveForwardTestsWorld1x1 extends TestHelper {

    private final static int DEFAULT_PORT = 5000;
    private final static String DEFAULT_IP = "localhost";
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();

    @Override
    protected String getDefaultServerArgs() {
        return "-s 1 -p 5000";
    }


    @AfterEach
    void disconnectFromServer() {
        serverClient.disconnect();
    }

    @Test
    void robotMoveAtWorldEdge() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
        assertTrue(serverClient.isConnected());
        // Launch robot "HAL" in a 1x1 world, type "sniper"
        String launchRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"sniper\", \"1\", \"1\"]" +
                "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        System.out.println("Launch response: " + launchResponse.toPrettyString());

        assertEquals("OK", launchResponse.get("result").asText(), "Expected successful launch.");

        // Attempt to move forward by 5 steps
        String forwardRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"forward\"," +
                "  \"arguments\": [\"5\"]" +
                "}";

        JsonNode forwardResponse = serverClient.sendRequest(forwardRequest);
        System.out.println("Forward response: " + forwardResponse.toPrettyString());

        assertEquals("OK", forwardResponse.get("result").asText(), "Expected move command to return OK.");

        JsonNode data = forwardResponse.get("data");
        assertNotNull(data, "Response must contain 'data' field.");
        assertEquals("At the NORTH edge", data.get("message").asText());

        JsonNode state = forwardResponse.get("state");
        assertNotNull(state, "Response must contain 'state' field.");

        int x = state.get("position").get(0).asInt();
        int y = state.get("position").get(1).asInt();

        assertEquals(0, x);
        assertEquals(0, y);
        assertEquals("NORTH", state.get("direction").asText());
    }
}
