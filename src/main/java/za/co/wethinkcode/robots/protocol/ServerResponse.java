package za.co.wethinkcode.robots.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.command.Command;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.robot.Robot;

/**
 * Utility class for building standard server responses in JSON format.
 */
public class ServerResponse {
    private final JsonObject response;

    private ServerResponse(String result) {
        this.response = new JsonObject();
        this.response.addProperty("result", result);
        this.response.add("data", new JsonObject());
    }

    public static ServerResponse ok() {
        return new ServerResponse("OK");
    }

    public static ServerResponse ok(String message) {
        ServerResponse res = new ServerResponse("OK");
        res.withDataProperty("message", message);
        return res;
    }

    public static ServerResponse error(String message) {
        ServerResponse res = new ServerResponse("ERROR");
        res.withDataProperty("message", message);
        return res;
    }

    public static JsonObject LaunchResponse(Command cmd, Robot newRobot) throws JsonProcessingException {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        JsonArray position = new JsonArray();

        position.add(newRobot.getPosition().getX());
        position.add(newRobot.getPosition().getY());
        System.out.println("Robot " + newRobot.getName() + " launched into random Position: \n" + FormatJson.formatted(newRobot.state().toString()));

        response.addProperty("result", "OK");
        data.addProperty("message", "Launched new robot: " + newRobot.getName() + " the " + newRobot.getType());

        data.add("position", position);
        response.add("data", data);
        return response;
    }

    public static JsonObject RobotSimpleMessage(String message, Robot robot) {
        return ok()
                .withDataProperty("message", message)
                .withState(robot.state())
                .build();
    }

    public static JsonObject simpleMessage(String message) {
        return ok()
                .withDataProperty("message", message)
                .build();
    }

    public static JsonObject ShootResponse(Robot hitRobot, Robot currentRobot, Obstacle hitObstacle, String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        JsonObject data = new JsonObject();
        if (hitObstacle != null) {
            message = "Missed, you hit " + hitObstacle.getType();
        }
        if (hitRobot != null) {
            message = "Hit";
            data.addProperty("distance", currentRobot.getPosition()
                    .distanceFrom(hitRobot.getPosition(), currentRobot.getCurrentDirection()));
            data.addProperty("robot", hitRobot.getName());
            data.add("state", hitRobot.state());

        }
        response.addProperty("message", message);
        response.add("data", data);
        return response;
    }

    public ServerResponse withData(String key, JsonArray value) {
        this.response.getAsJsonObject("data").add(key, value);
        return this;
    }

    public ServerResponse withDataProperty(String key, String value) {
        this.response.getAsJsonObject("data").addProperty(key, value);
        return this;
    }

    public ServerResponse withState(JsonObject state) {
        this.response.add("state", state);
        return this;
    }

    public JsonObject build() {
        return this.response;
    }
}

