package za.co.wethinkcode.robots.Api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.Infrastructure.server.CommandHandler;
import za.co.wethinkcode.robots.protocol.ServerResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles API requests related to the Robot World.
 * <p>
 * Provides endpoints for retrieving the current world, restoring
 * worlds by name from the database, and launching robots.
 */
public class RobotWorldApiHandler {

    /**
     * Handles GET /world
     * <p>
     * Returns the current world configuration including dimensions
     * and obstacles as JSON.
     *
     * @param ctx   the HTTP request/response context
     * @param world the current {@link World} instance
     */
    public static void getCurrentWorld(Context ctx, World world) {
        Map<String, Object> response = new HashMap<>();
        response.put("width", world.getWIDTH());
        response.put("height", world.getHEIGHT());
        response.put("obstacles", world.getObstacles());

        ctx.json(response);
    }

    /**
     * Handles GET /world/{name}
     * <p>
     * Restores a saved world from the database by its name and returns it
     * as JSON. Throws a {@link NotFoundResponse} if no matching world is found.
     *
     * @param ctx   the HTTP request/response context
     * @param world the {@link World} object to restore into
     * @param db    the {@link WorldDb} database layer
     */
    public static void getNamedWorld(Context ctx, World world, WorldDb db) {
        String name = ctx.pathParam("name");
        try {
            db.restoreWorldByName(name, world);
            Map<String, Object> response = new HashMap<>();
            response.put("width", world.getWIDTH());
            response.put("height", world.getHEIGHT());
            response.put("obstacles", world.getObstacles());

            ctx.json(response);
        } catch (Exception e) {
            throw new NotFoundResponse("World not found: " + name);
        }
    }

    /**
     * Handles POST /robot/{name}
     * <p>
     * Launches a new robot into the world. The request body must contain
     * a JSON object with the command ("launch") and arguments (e.g., position, direction).
     * <p>
     * Example request:
     * <pre>
     * {
     *   "command": "launch",
     *   "arguments": ["5", "north"]
     * }
     * </pre>
     *
     * @param ctx   the HTTP request/response context
     * @param world the {@link World} in which to launch the robot
     */
    public static void launchRobot(Context ctx, World world) {
        String robotName = ctx.pathParam("name");

        try {
            // Read JSON as Map
            Map<String, Object> request = ctx.bodyAsClass(Map.class);
            String command = ((String) request.get("command")).toLowerCase();
            List<String> argsList = (List<String>) request.get("arguments");

            // Convert arguments to JsonArray for CommandHandler
            JsonArray arguments = new JsonArray();
            for (String arg : argsList) {
                arguments.add(arg);
            }

            if (!"launch".equals(command)) {
                ctx.status(400).json(ServerResponse.error("Only 'launch' command is supported").build());
                return;
            }

            JsonObject response = CommandHandler.handleCommand(command, arguments, robotName, world);
            ctx.status(200).json(response);

        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(ServerResponse.error("Failed to process launch command: " + e.getMessage()).build());
        }
    }
}
