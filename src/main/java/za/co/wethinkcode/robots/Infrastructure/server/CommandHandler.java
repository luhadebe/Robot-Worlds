package za.co.wethinkcode.robots.Infrastructure.server;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.command.*;
import za.co.wethinkcode.robots.Domain.command.look.LookCommand;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.ServerResponse;

/**
 * The {@code CommandHandler} class is responsible for interpreting and executing
 * commands received from clients. It maps incoming command names to their respective
 * command implementations and executes them against the current {@link World}.
 *
 * <p>This class also ensures that the response sent back to the client contains
 * the updated robot state (when appropriate), and handles operational status changes
 * such as resetting a robot’s status after certain commands.</p>
 */
public class CommandHandler {

    /**
     * Handles the execution of a client command by mapping the given
     * {@code commandName} to the appropriate {@link Command} implementation.
     *
     * <p>The following commands are supported:</p>
     * <ul>
     *     <li><b>launch</b> – launches a new robot into the world</li>
     *     <li><b>forward</b>, <b>back</b> – moves the robot</li>
     *     <li><b>turn</b> – changes robot orientation</li>
     *     <li><b>state</b> – retrieves the current robot state</li>
     *     <li><b>look</b> – scans the environment for nearby obstacles/robots</li>
     *     <li><b>help</b> – displays available commands</li>
     *     <li><b>fire</b> – fires the robot’s weapon</li>
     *     <li><b>reload</b> – reloads the robot’s weapon</li>
     *     <li><b>repair</b> – repairs the robot</li>
     *     <li><b>orientation</b> – retrieves robot orientation</li>
     *     <li><b>mine</b> – deploys a mine</li>
     * </ul>
     *
     * <p>If the command is not recognized, an error response is returned.</p>
     *
     * @param commandName The name of the command (e.g., "forward", "fire").
     * @param args        The arguments for the command (e.g., number of steps).
     * @param robotName   The name of the robot executing the command.
     * @param world       The {@link World} instance in which the command is executed.
     * @return A {@link JsonObject} containing the result of execution,
     *         including the robot’s updated state if applicable.
     * @throws JsonProcessingException if JSON serialization of command results fails
     */
    public static JsonObject handleCommand(String commandName, JsonArray args,
                                           String robotName, World world) throws JsonProcessingException {
        System.out.println("\nName: " + robotName + " , Command: " + commandName + " , Arguments: " + args);
        Command command;

        // Map command name to corresponding command implementation
        try {
            switch (commandName) {
                case "launch" -> command = LaunchCommand.getInstance(robotName, args);
                case "forward" -> command = MoveCommand.getInstance("forward", String.valueOf(args.get(0).getAsInt()));
                case "back" -> command = MoveCommand.getInstance("back", String.valueOf(args.get(0).getAsInt()));
                case "turn" -> command = TurnCommand.getInstance(String.valueOf(args.get(0)));
                case "state" -> command = StateCommand.getInstance();
                case "look" -> command = LookCommand.getInstance();
                case "help" -> command = HelpCommand.getInstance();
                case "fire" -> command = FireCommand.getInstance();
                case "reload" -> command = ReloadCommand.getInstance();
                case "repair" -> command = RepairCommand.getInstance();
                case "orientation" -> command = OrientationCommand.getInstance();
                case "mine" -> command = MineCommand.getInstance();
                default -> throw new IllegalArgumentException("Unsupported command");
            }
        } catch (Exception e) {
            // If the command is not recognized, return error response
            return ServerResponse.error("Unsupported command").build();
        }

        // Execute the command on the world
        JsonObject response = command.execute(world);
        Robot currentRobot = world.getCurrentRobot();

        // Attach robot state for successful commands (except "state" command itself)
        boolean isOkResponse = response.has("result") && "OK".equals(response.get("result").getAsString());
        if (isOkResponse && !commandName.equals("state")) {
            response.add("state", currentRobot.state());
            if (world.getCurrentRobot().getStatus() != OperationalStatus.DEAD) {
                currentRobot.setStatus(OperationalStatus.NORMAL);
            }
        }

        // Reset robot status if not reloading, repairing, or dead
        boolean isNotReloadingOrRepairing = !commandName.equals("reload") && !commandName.equals("repair");
        boolean isNotDead = currentRobot.getStatus() != OperationalStatus.DEAD;
        if (isNotReloadingOrRepairing && isNotDead) {
            currentRobot.setStatus(OperationalStatus.NORMAL);
        }

        return response;
    }
}
