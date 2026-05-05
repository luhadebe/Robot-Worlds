package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.UpdateResponse;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.ServerResponse;

import static za.co.wethinkcode.robots.Domain.UpdateResponse.*;

/**
 * The Move class represents a command to move the robot in a specified direction.
 * It extends the Command class and implements the execute method to perform the move action.
 * This class provides a factory method to create instances for forward and back commands.
 */
public class MoveCommand extends Command {


    private static MoveCommand instance;

    /**
     * Private constructor to create a Move command with a name and an argument.
     *
     * @param name     the name of the command
     * @param argument the argument for the command
     */
    private MoveCommand(String name, String argument) {
        super(name, argument);
    }

    /**
     * Factory method that creates a new instance of MoveCommand for the specified direction with the given steps.
     *
     * @param name  the direction ("forward", "back", or "backward")
     * @param steps the number of steps to move
     * @return A new instance of MoveCommand configured for the specified direction and steps
     * @throws IllegalArgumentException if the direction is not "forward", "back", or "backward"
     */
    public static synchronized MoveCommand getInstance(String name, String steps) {
        if (instance == null) {
            if ("forward".equalsIgnoreCase(name) || "back".equalsIgnoreCase(name) || "backward".equalsIgnoreCase(name)) {
                setInstance(new MoveCommand(name.toLowerCase(), steps));
            } else {
                throw new IllegalArgumentException("Invalid move direction: " + name);
            }
        }
        instance.setName(name.toLowerCase());
        instance.setArgument(steps);
        return instance;
    }

    public static void setInstance(MoveCommand instance) {
        MoveCommand.instance = instance;
    }

    /**
     * Executes the move command, which changes the position of the robot in the world.
     * The direction and number of steps are determined by the command's name and argument.
     *
     * @param world the world in which the robot is located
     * @return a JsonObject containing the result of the command execution
     */
    @Override
    public JsonObject execute(World world) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        if (getArgument().isEmpty()) setArgument("0");
        int nrSteps = Integer.parseInt(getArgument());


        if (nrSteps <= 0) {
            return ServerResponse.error("Please enter '<forward/back> x' where x is a positive integer.").build();
        }
        int directionMultiplier = 1;
        if (getName().equals("back") || getName().equals("backward")) {
            directionMultiplier = -1;
        }
        UpdateResponse result = world.updatePosition(nrSteps * directionMultiplier);
        String message = "";
        if (result == SUCCESS) {
            message = "Done";
        } else if (result == FAILURE_OBSTRUCTED) {
            message = "Obstructed";
        } else if (result == FAILURE_OUT_OF_BOUNDS) {
            message = "At the " + world.getCurrentRobot().getCurrentDirection().toString() + " edge";
//            message = "DIED: fell out of bounds";
        } else if (result == DIED_FELL_IN_PIT) {
            message = "DIED : fell in a bottomless pit";
        } else if (result == DIED_HIT_MINE) {
            message = "DIED :Stepped on a mine";

        } else {
            return ServerResponse.error("Invalid command, please enter '<forward/back> x' where x is the number of steps to take.").build();
        }
        return ServerResponse.ok(message).build();
    }
}
