package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.config.Config;
import za.co.wethinkcode.robots.protocol.ServerResponse;

/**
 * The MineCommand class represents a command to place a mine in the game.
 * It extends the Command class and implements the execute method to perform the mine placement action.
 */
public class MineCommand extends Command {

    // Singleton instance
    private static MineCommand instance;

    /**
     * Private constructor for MineCommand.
     * Sets the command name to "mine".
     */
    private MineCommand() {
        super("mine");
    }

    /**
     * Gets the singleton instance of MineCommand.
     *
     * @return The singleton instance of MineCommand
     */
    public static synchronized MineCommand getInstance() {
        if (instance == null) {
            instance = new MineCommand();
        }
        return instance;
    }

    /**
     * Executes the mine command in the given world.
     * Only bomber robots can place mines.
     *
     * @param world the world in which the command is executed
     * @return a JsonObject containing the result of the mine command
     */
    @Override
    public JsonObject execute(World world) {
        Robot current = world.getCurrentRobot();

        // Check if there's an active robot context
        if (current == null) {
            return ServerResponse.error("Cannot perform 'mine': No robot context active.").build();
        }

        // Check if robot is a bomber
        if (!current.getType().equals("bomber")) {
            return ServerResponse.error("You are not a bomber so you can not place a mine.").build();
        }

        Position pos = current.getPosition();
        Position newPos = pos.newPos(current.getCurrentDirection(), 1);
        System.out.println("new poss --->   "+newPos+"  allowed? "+world.isNewPositionAllowed(newPos));

        try {
            System.out.println(current.getName() + " is placing a mine at " + pos + " and can't move temporarily");
            Thread.sleep(Config.MINE_SET_TIME);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Check if the position ahead is blocked
        if (!world.isNewPositionAllowed(newPos)) {
            return ServerResponse.error("Cannot Place mine, The fly-to position "+newPos+" is not available.").build();
        } else if (current.setMine()) {

            // Successfully place mine and move forward
            world.updatePosition(1);
            world.getObstacles().add(new Obstacle(pos.getX(), pos.getY(), pos.getX(), pos.getY(), ObstacleType.MINE));
            return ServerResponse.ok("Mine Successfully placed at " + pos).build();
        }
        else {
            return ServerResponse.error("Failed to place mine.").build();
        }
    }
}