package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.StateJson;

/**
 * Handles the "state" command.
 * Returns the current state of the robot including position, direction,
 * shields, shots, status, and world data like visibility and objects.
 */
public class StateCommand extends Command {
    private static StateCommand instance;

    /**
     * Private constructor for StateCommand.
     * Sets the command name to "state".
     */
    public StateCommand() {
        super("state");
    }

    /**
     * Gets the singleton instance of StateCommand.
     *
     * @return The singleton instance of StateCommand
     */
    public static synchronized StateCommand getInstance() {
        if (instance == null) {
            instance = new StateCommand();
        }
        return instance;
    }

    /**
     * Executes the state command.
     * Returns detailed robot state information including world data.
     *
     * @param world The World object containing robot and world state.
     * @return A JsonObject with complete state information or error message.
     */
    @Override
    public JsonObject execute(World world) {
        return StateJson.stateResponse(world.getCurrentRobot());
    }
}