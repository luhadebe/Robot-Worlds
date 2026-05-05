package za.co.wethinkcode.robots.ApiTests;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.robots.Api.RobotWorldServer;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.world.World;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RobotWorldApiTests {

    private final int PORT = 7003;
    private RobotWorldServer server;
    private World world;
    private WorldDb db;

    @BeforeAll
    void startServer() {
        world = new World(false, 10, 10);
        db = new WorldDb("test.db");
        db.connect();

        server = new RobotWorldServer(world, db);
        server.start(PORT);
    }

    @BeforeEach
    void resetWorld() {
        world.clear();   // remove all robots + obstacles
    }

    @AfterAll
    void stopServer() {
        server.stop();
    }

    // --- SUCCESS CASES ---

    @Test
    void testGetCurrentWorld() {
        HttpResponse<JsonNode> response = Unirest.get("http://localhost:" + PORT + "/world").asJson();

        assertEquals(200, response.getStatus());
        assertTrue(response.getBody().toString().contains("width"));
        assertTrue(response.getBody().toString().contains("height"));
        assertTrue(response.getBody().toString().contains("obstacles"));
    }

    @Test
    void testLaunchRobot_Success() {
        String json = "{ \"command\":\"launch\", \"arguments\":[\"sniper\",\"5\",\"5\"] }";

        HttpResponse<JsonNode> response = Unirest.post("http://localhost:" + PORT + "/robot/testbot")
                .header("Content-Type", "application/json")
                .body(json)
                .asJson();

        assertEquals(200, response.getStatus());
        assertTrue(response.getBody().toString().contains("Launched new robot"));
        assertTrue(response.getBody().toString().contains("position"));
    }

    @Test
    void testGetRobotByName_Success() {
        String json = "{ \"command\":\"launch\", \"arguments\":[\"sniper\",\"5\",\"5\"] }";

        HttpResponse<JsonNode> outcome = Unirest.post("http://localhost:" + PORT + "/robot/luyanda")
                .header("Content-Type", "application/json")
                .body(json)
                .asJson();

        HttpResponse<JsonNode> response = Unirest.get("http://localhost:" + PORT + "/robot/luyanda").asJson();

        assertEquals(200, response.getStatus());
        assertTrue(response.getBody().toString().contains("position"));
        assertTrue(response.getBody().toString().contains("direction"));
    }

    // --- ERROR CASES ---

    @Test
    void testLaunchRobot_InvalidCommand() {
        String json = "{ \"command\":\"move\", \"arguments\":[\"sniper\",\"5\",\"5\"] }";

        HttpResponse<JsonNode> response = Unirest.post("http://localhost:" + PORT + "/robot/luyanda")
                .header("Content-Type", "application/json")
                .body(json)
                .asJson();

        assertEquals(400, response.getStatus());
        assertTrue(response.getBody().toString().contains("Only 'launch' command is supported"));
    }

    @Test
    void testLaunchRobot_TooManyOfYou() {
        // Launch first robot
        String json1 = "{ \"command\":\"launch\", \"arguments\":[\"sniper\",\"5\",\"5\"] }";
        HttpResponse<JsonNode> response1 = Unirest.post("http://localhost:" + PORT + "/robot/luyanda")
                .header("Content-Type", "application/json")
                .body(json1)
                .asJson();

        assertEquals(200, response1.getStatus());
        assertTrue(response1.getBody().toString().contains("Launched new robot"));

        // Launch second robot with same name
        String json2 = "{ \"command\":\"launch\", \"arguments\":[\"sniper\",\"5\",\"5\"] }";
        HttpResponse<JsonNode> response2 = Unirest.post("http://localhost:" + PORT + "/robot/luyanda")
                .header("Content-Type", "application/json")
                .body(json2)
                .asJson();

        assertEquals(200, response2.getStatus());
        assertTrue(response2.getBody().toString().contains("Too many of you in this world"));
    }


    @Test
    void testGetRobotByName_NotFound() {
        HttpResponse<JsonNode> response = Unirest.get("http://localhost:" + PORT + "/robot/noBot")
                .asJson();

        assertEquals(404, response.getStatus());
        assertTrue(response.getBody().toString().contains("Robot not found"));
    }

    @Test
    void testLaunchRobot_NoArguments() {
        String json = "{ \"command\":\"launch\", \"arguments\":[] }";

        HttpResponse<JsonNode> response = Unirest.post("http://localhost:" + PORT + "/robot/newbot")
                .header("Content-Type", "application/json")
                .body(json)
                .asJson();

        assertEquals(500, response.getStatus());
        assertTrue(response.getBody().toString().contains("Failed to process launch command"));
    }
}
