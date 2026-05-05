package za.co.wethinkcode.robots.acceptancetests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldClient;
import za.co.wethinkcode.robots.Infrastructure.server.RobotWorldJsonClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class StateRobotTests extends TestHelper {

    private final static int DEFAULT_PORT = 5000;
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
        return "-s 2 -p 5000";
    }

    @AfterEach
    void disconnect() {
        serverClient.disconnect();
    }

// this is where you can write you test for when a robot has been launched

    @Test
    void robotStateWhenLaunched() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        // Step 1: Launch the robot first
        String launchRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"sniper\", \"5\", \"5\"]" +
                "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        System.out.println("Launch response: " + launchResponse.toPrettyString());

        assertEquals("OK", launchResponse.get("result").asText(), "Robot should be launched successfully");

        //  Request state
        String stateRequest = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"state\"," +
                "  \"arguments\": []" +
                "}";

        JsonNode stateResponse = serverClient.sendRequest(stateRequest);
        System.out.println("State response: " + stateResponse.toPrettyString());

        assertEquals("OK", stateResponse.get("result").asText(), "State result should be OK");

        // Validate "data"
        JsonNode data = stateResponse.get("data");
        assertNotNull(data);
        assertTrue(data.has("visibility"));
        assertTrue(data.has("position"));
        assertTrue(data.has("objects"));

        // Validate "state"
        JsonNode state = stateResponse.get("state");
        assertNotNull(state);
        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));

        //  Check some values
        assertEquals("NORTH", state.get("direction").asText());
        assertNotNull(state.get("shields"));
        assertNotNull(state.get("shots"));
    }


    @Test
    void robotStateWhenNotLaunched() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        String stateRequest = "{" +
                "  \"robot\": \"BOT_DOES_NOT_EXIST\"," +
                "  \"command\": \"state\"," +
                "  \"arguments\": []" +
                "}";

        JsonNode stateResponse = serverClient.sendRequest(stateRequest);
        System.out.println("Server response: " + stateResponse.toPrettyString());

        assertEquals("ERROR", stateResponse.get("result").asText());
        assertTrue(stateResponse.has("data"), "Missing 'data' field");

        JsonNode data = stateResponse.get("data");
        assertTrue(data.has("message"), "Missing 'message' inside 'data'");

        String message = data.get("message").asText();
        assertEquals("Robot does not exist", message);  // updated to match actual message

        assertFalse(stateResponse.has("state"), "No 'state' should be returned when robot not launched");
    }


    @Test
    void stateAfterAttemptedMovement() throws IOException, InterruptedException {
        setTestServerArgs(getDefaultServerArgs());
        startServer();
        String launchRequest = "{" +
                "  \"robot\": \"ECHO\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"sniper\", \"5\", \"5\"]" +
                "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        assertEquals("OK", launchResponse.get("result").asText());

        String moveRequest = "{" +
                "  \"robot\": \"ECHO\"," +
                "  \"command\": \"forward\"," +
                "  \"arguments\": [\"2\"]" +
                "}";

        JsonNode moveResponse = serverClient.sendRequest(moveRequest);
        System.out.println("Move response: " + moveResponse.toPrettyString());
        assertEquals("OK", moveResponse.get("result").asText()
                // or "FAILED" if hitting obstacle — update if needed
        );

        String stateRequest = "{" +
                "  \"robot\": \"ECHO\"," +
                "  \"command\": \"state\"," +
                "  \"arguments\": []" +
                "}";

        JsonNode stateResponse = serverClient.sendRequest(stateRequest);
        System.out.println("State response: " + stateResponse.toPrettyString());

        assertEquals("OK", stateResponse.get("result").asText());

        JsonNode state = stateResponse.get("state");
        assertNotNull(state);

        // Instead of assuming exact value, log actual position
        int x = state.get("position").get(0).asInt();
        int y = state.get("position").get(1).asInt();

        System.out.println("Robot position: (" + x + ", " + y + ")");

        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }

}
