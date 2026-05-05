package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class MoveForwardTestWorld2x2 extends TestHelper {

    private final static int DEFAULT_PORT = 5001;
    private final static String DEFAULT_IP = "localhost";
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();

    @Override
    protected String getDefaultServerArgs() {
        return "-s 2 -p 5001";
    }

    @AfterEach
    void disconnectFromServer() throws IOException, InterruptedException {
        serverClient.disconnect();
    }

    @Test
    void robotMovesIn2x2World() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
        assertTrue(serverClient.isConnected());
        // Launch robot "HAL" in a 2x2 world, type "sniper"
        String launchRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"sniper\", \"2\", \"2\"]" +
                "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        System.out.println("Launch response: " + launchResponse.toPrettyString());

        assertEquals("OK", launchResponse.get("result").asText(), "Expected successful launch.");

        // Attempt to move forward by 3 steps
        String forwardRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"forward\"," +
                "  \"arguments\": [\"3\"]" +
                "}";

        JsonNode forwardResponse = serverClient.sendRequest(forwardRequest);
        System.out.println("Forward response: " + forwardResponse.toPrettyString());

        assertEquals("OK", forwardResponse.get("result").asText(), "Expected move command to return OK.");

        JsonNode data = forwardResponse.get("data");
        assertNotNull(data, "Response must contain 'data' field.");
        assertTrue(data.get("message").asText().contains("edge") || data.get("message").asText().contains("moved"),
                "Message should indicate movement or edge stop.");

        JsonNode state = forwardResponse.get("state");
        assertNotNull(state, "Response must contain 'state' field.");

        int x = state.get("position").get(0).asInt();
        int y = state.get("position").get(1).asInt();


        // For a 2x2 world, valid x and y positions are from -1 to +1
        assertTrue(x >= -1 && x <= 1, "X should stay within world bounds.");
        assertTrue(y >= -1 && y <= 1, "Y should stay within world bounds.");
        assertEquals("NORTH", state.get("direction").asText(), "Robot should still be facing NORTH.");
    }
}
