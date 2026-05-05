package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.ServerResponse;

public class PurgeCommand extends Command {

    private static PurgeCommand instance;

    private PurgeCommand() {
        super("purge");
    }

    public static synchronized PurgeCommand getInstance() {
        if (instance == null) instance = new PurgeCommand();
        return instance;
    }

    @Override
    public JsonObject execute(World world) {
        try {
            JsonArray args = getArguments();

            if (args.size() < 1) {
                return ServerResponse.error("Did not get robot name; usage: purge <robot name>").build();
            }

            String robotName = args.get(0).getAsString();
            boolean removed = false;

            // Find and kill robot
            for (Robot robot : world.getRobots()) {
                if (robot.getName().equalsIgnoreCase(robotName)) {
                    robot.setStatus(OperationalStatus.DEAD);
                    removed = true;
                    break;
                }
            }

            // Remove from the world
            world.deleteDeadBots();

            if (removed) {
                return ServerResponse.ok("Robot '" + robotName + "' has been purged.").build();
            } else {
                return ServerResponse.error("Robot '" + robotName + "' not found.").build();
            }

        } catch (Exception e) {
            return ServerResponse.error("Error purging robot: " + e.getMessage()).build();
        }
    }

}
