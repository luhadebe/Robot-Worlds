package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.ServerResponse;

public class OrientationCommand extends Command {
    private static OrientationCommand instance;

    /**
     * Private constructor for ReloadCommand.
     * Sets the command name to "reload".
     */
    private OrientationCommand() {
        super("orientation");
    }

    /**
     * Gets the singleton instance of ReloadCommand.
     *
     * @return The singleton instance of ReloadCommand
     */
    public static synchronized OrientationCommand getInstance() {
        if (instance == null) {
            instance = new OrientationCommand();
        }
        return instance;
    }

    /**
     * Executes the reload command in the given world.
     * It reloads the shots and returns the result.
     *
     * @param world the world in which the command is executed
     * @return a JsonObject containing the result of the fire command
     */
    @Override
    public JsonObject execute(World world) {
        return ServerResponse.ok()
                .withDataProperty("message", "Done")
                .withDataProperty("orientation", world.getCurrentRobot().getCurrentDirection().toString())
                .build();
    }
}
