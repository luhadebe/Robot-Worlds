package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.Direction;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.ServerResponse;

import java.util.List;

/**
 * The FireCommand class represents a command to fire at another robot in the game.
 * It extends the Command class and implements the execute method to perform the fire action.
 */
public class FireCommand extends Command {

    // Singleton instance
    private static FireCommand instance;

    /**
     * Private constructor for FireCommand.
     * Sets the command name to "fire".
     */
    private FireCommand() {
        super("fire");
    }

    /**
     * Gets the singleton instance of FireCommand.
     *
     * @return The singleton instance of FireCommand
     */
    public static synchronized FireCommand getInstance() {
        if (instance == null) instance = new FireCommand();
        return instance;
    }

    /**
     * Executes the fire command in the given world.
     * It checks if the current robot can hit another robot and returns the result.
     *
     * @param world the world in which the command is executed
     * @return a JsonObject containing the result of the fire command
     */

    @Override
    public JsonObject execute(World world) {

        Robot currentRobot = world.getCurrentRobot();
        Obstacle hitObstacle = null;
        Robot hitRobot = null;
        if (currentRobot == null) {
            return ServerResponse.error("Cannot perform 'fire': No robot context active.").build();
        }
        String message = "Miss";
        if (currentRobot.getShots() <= 0) {
            message = "Out of ammo.";
        }
        else if (currentRobot.getType().equalsIgnoreCase("bomber")){
            message = "robot type 'Bomber' cannot fire, they can only place mines.";
        }
        else {
            currentRobot.decrementShot();
            int x = currentRobot.getPosition().getX();
            int y = currentRobot.getPosition().getY();
            int deltaX = changeOfXYLookUp(currentRobot.getCurrentDirection())[0];
            int deltaY = changeOfXYLookUp(currentRobot.getCurrentDirection())[1];


            for (int i = 0; i < currentRobot.getBulletDistance(); i++) {
                x += deltaX;
                y += deltaY;
                //check obstacle
                hitObstacle = getHitObstacle(new Position(x, y), world.getObstacles());
                //chek robot
                hitRobot = getHitRobot(new Position(x, y), world.getBots(), new int[]{deltaX, deltaY});
                if (hitObstacle != null || hitRobot != null) {
                    break;
                }
            }

        }

        return ServerResponse.ShootResponse(hitRobot, currentRobot, hitObstacle, message);
    }

    /**
     * @param hitPosition position that the bullet is currently at
     * @return 's  obstacle that got it by a bullet at @hitPosition
     */
    public Obstacle getHitObstacle(Position hitPosition, List<Obstacle> worldObstacles) {
        Obstacle obstacle = null;
        for (Obstacle o : worldObstacles) {
            if (o.blocksPosition(hitPosition)) {
                return o;
            }
        }
        return obstacle;
    }

    public Robot getHitRobot(Position hitPosition, List<Robot> robots, int[] delta) {
        Robot robot = null;
        int dX = delta[0];
        int dY = delta[1];
        for (Robot r : robots) {
            boolean shareY = (dX == 0 && (hitPosition.getY() == r.getPosition().getY()));
            boolean shareX = (dY == 0 && (hitPosition.getX() == r.getPosition().getX()));
            if (shareX || shareY) {
                robot = r;
                r.hitThisBot();
                break;
            }


        }
        return robot;
    }

    public int[] changeOfXYLookUp(Direction direction) {
        return switch (direction) {
            case NORTH -> new int[]{0, 1};
            case SOUTH -> new int[]{0, -1};
            case EAST -> new int[]{1, 0};
            case WEST -> new int[]{-1, 0};
        };
    }


}

