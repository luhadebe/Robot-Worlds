package za.co.wethinkcode.robots.protocol;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.robot.Robot;

public class StateJson {

    public static JsonObject stateResponse(Robot currentRobot) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();

        if (currentRobot == null) {
            return ServerResponse.error("\"Robot does not exist\"").build();
        }
        // Success case - build complete response
        response.addProperty("result", "OK");
        data.addProperty("visibility", currentRobot.getVisibility()); // or world.getVisibility()
        JsonArray dataPosition = new JsonArray();
        dataPosition.add(currentRobot.getPosition().getX());
        dataPosition.add(currentRobot.getPosition().getY());
        data.add("position", dataPosition);
        JsonArray objects = new JsonArray();
        data.add("objects", objects);
        response.add("data", data);

        response.add("state", state(currentRobot));
        return response;
    }

    public static JsonObject state(Robot currentRobot) {
        JsonObject state = new JsonObject();
        JsonArray statePosition = new JsonArray();

        statePosition.add(currentRobot.getPosition().getX());
        statePosition.add(currentRobot.getPosition().getY());
        state.add("position", statePosition);
        state.addProperty("direction", currentRobot.getCurrentDirection().toString());
        state.addProperty("shields", currentRobot.getShields());
        state.addProperty("shots", currentRobot.getShots());
        state.addProperty("status", currentRobot.getStatus().toString()); // e.g., "NORMAL", "DEAD", etc.

        return state;
    }
}
