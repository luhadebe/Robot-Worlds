package za.co.wethinkcode.robots.Domain.world;


import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.UpdateResponse;
import za.co.wethinkcode.robots.Domain.maze.Maze;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.Domain.robot.Robot;

import java.util.ArrayList;
import java.util.List;

import static za.co.wethinkcode.robots.Domain.Direction.*;
import static za.co.wethinkcode.robots.Domain.UpdateResponse.*;


/**
 * The World class represents the game world where robots and obstacles exist.
 * It contains methods to manage robots, check positions, and update their states.
 */
public class World {


    public static Object Direction;
    //private final Position TOP_LEFT;
    //private final Position BOTTOM_RIGHT;
    private final Maze maze;
    private final List<Robot> robots;
    private final boolean GUI;
    private Robot currentRobot;
    private List<Obstacle> obstacleList;
    private WorldGUI gui;
    private int WIDTH;
    private int HEIGHT;

//    public Position getWIDTH() {
//        return TOP_LEFT;
//    }
//
//    public Position getHEIGHT() {
//        return BOTTOM_RIGHT;
//    }

    /**
     * Constructor for the World class.
     * Initializes the maze and sets the boundaries of the world.
     */
    public World(boolean GUI, int width, int height) {
        this.maze = new Maze("");
        this.WIDTH = width;
        this.HEIGHT = height;
        obstacleList = maze.getObstacles();
        this.GUI = GUI;
        robots = new ArrayList<>();
        //if (GUI) gui = new WorldGUI(this);
    }

    public boolean isWithinBounds(Position position) {
        return position.getX() >= -WIDTH / 2 && position.getX() <= WIDTH / 2 &&
                position.getY() >= -HEIGHT / 2 && position.getY() <= HEIGHT / 2;
    }

    /**
     * Returns the robot with the specified name, or null if not found.
     *
     * @param name The name of the robot.
     * @return The Robot object, or null if no robot with that name exists.
     */
    public Robot getRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                return robot;
            }
        }
        return null;
    }

    /**
     * Sets the current robot by its name.
     * If no robot with the given name is found, currentRobot is set to null.
     *
     * @param name The name of the robot to set as current.
     */
    public void setCurrentRobotByName(String name) {
        currentRobot = null; // Reset to null first
        for (Robot robot : robots) {
            if (robot.getName().equals(name)) {
                currentRobot = robot;
                break;
            }
        }
    }

    /**
     * Returns the list of obstacles in the maze.
     *
     * @return A list of obstacles.
     */
    public List<Obstacle> getObstacles() {
        return maze.getObstacles();
    }

    public void setObstacles(List<Obstacle> newObstacles) {
        maze.getObstacles().clear();
        maze.getObstacles().addAll(newObstacles);
        obstacleList = newObstacles;
    }

    public void setSize(int size) {
        HEIGHT = size;
        WIDTH = size;
    }

    /**
     * Returns the current robot.
     *
     * @return The current robot.
     */
    public Robot getCurrentRobot() {
        return currentRobot;
    }

    /**
     * Sets the current robot directly.
     *
     * @param robot The robot to set as current.
     */
    public void setCurrentRobot(Robot robot) {
        currentRobot = robot;
    }

    /**
     * Returns the list of robots in the world.
     *
     * @return A list of robots.
     */
    public List<Robot> getBots() {
        return robots;
    }

    /**
     * Adds a robot to the world.
     *
     * @param robot The robot to add.
     */
    public void addRobot(Robot robot) {
        robots.add(robot);
    }

    public void removeRobotByName(String name) {
        robots.removeIf(r -> r.getName().equals(name));
    }

    public void clear() {
        // remove all robots
        robots.clear();
        currentRobot = null;

        // remove all obstacles
        if (obstacleList != null) {
            obstacleList.clear();
        }
        if (maze.getObstacles() != null) {
            maze.getObstacles().clear();
        }
    }

    /**
     * Checks if a new position is allowed based on the current robot's position and obstacles.
     *
     * @param newPosition The new position to check.
     * @return true if the new position is allowed, false otherwise.
     */
    public boolean isNewPositionAllowed(Position newPosition) {
        return isPositionFreeFromRobots(newPosition) &&
                isPositionFreeFromObstacles(newPosition) &&
                isWithinBounds(newPosition);
    }

    private boolean isPositionFreeFromRobots(Position newPosition) {
        for (Robot robot : robots) {
            if (robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return false;
            if (isRobotBlockingPath(robot, newPosition)) return false;
        }
        return true;
    }

    private boolean isRobotBlockingPath(Robot robot, Position newPosition) {
        Position currentPos = currentRobot.getPosition();
        Position otherPos = robot.getPosition();

        // Same row
        if (otherPos.getY() == currentPos.getY()) {
            if (currentPos.getX() > otherPos.getX() && currentRobot.getCurrentDirection() == WEST) {
                return newPosition.getX() <= otherPos.getX();
            }
            if (currentPos.getX() < otherPos.getX() && currentRobot.getCurrentDirection() == EAST) {
                return newPosition.getX() >= otherPos.getX();
            }
        }

        // Same column
        if (otherPos.getX() == currentPos.getX()) {
            if (currentPos.getY() > otherPos.getY() && currentRobot.getCurrentDirection() == SOUTH) {
                return newPosition.getY() <= otherPos.getY();
            }
            if (currentPos.getY() < otherPos.getY() && currentRobot.getCurrentDirection() == NORTH) {
                return newPosition.getY() >= otherPos.getY();
            }
        }

        return false;
    }

    private boolean isPositionFreeFromObstacles(Position newPosition) {
        for (Obstacle obstacle : obstacleList) {
            boolean hitsObstacle = newPosition.isIn(obstacle.getTopLeft(), obstacle.getBottomRight())
                    || obstacle.blocksPath(currentRobot.getPosition(), newPosition);

            // Keep blocking for normal obstacles, but NOT for pits/mines
            if (hitsObstacle
                    && obstacle.getType() != ObstacleType.BOTTOMLESS_PIT
                    && obstacle.getType() != ObstacleType.MINE) {
                return false;
            }
        }
        return true;
    }


    /**
     * Checks if a new position is allowed for launching based on the current robot's positions and obstacles.
     *
     * @param newPosition The new position to check.
     * @return true if the new position is allowed, false otherwise.
     */
    public boolean isLaunchAllowed(Position newPosition) {
        for (Robot robot : robots) {
            if (robot.getName().equals(currentRobot.getName())) continue;
            if (robot.getPosition().equals(newPosition)) return false;
        }
        for (Obstacle obstacle : obstacleList) {
            if (newPosition.isIn(obstacle.getTopLeft(), obstacle.getBottomRight())) return false;
        }
        return true;
    }


    /**
     * checks if robot can move from current position to the new without being obstructed
     *
     * @param newPos - new position that the bot is attempting to move to
     * @return boolean that states if bot can move or not.
     */
    public boolean isMovementObstructed(Position newPos) {
        for (Obstacle o : obstacleList) {
            if (o.getType() == ObstacleType.MOUNTAIN) {
                return newPos.isIn(o.getTopLeft(), o.getBottomRight());
            }
        }
        return true;
    }

    /**
     * Updates the position of the current robot based on the number of steps.
     *
     * @param nrSteps The number of steps to move.
     * @return An UpdateResponse indicating the result of the update.
     */
    public UpdateResponse updatePosition(int nrSteps) {
        Position oldPos = getCurrentRobot().getPosition();
        Position pos = oldPos.newPos(currentRobot.getCurrentDirection(), nrSteps);

        if (isWithinBounds(pos) && isNewPositionAllowed(pos)) {
            getCurrentRobot().setPosition(pos);

            // Check for special obstacles (use a copy to avoid concurrent modification)
            for (Obstacle o : new ArrayList<>(getObstacles())) {
                if (o.getType() == ObstacleType.BOTTOMLESS_PIT &&
                        (o.blocksPosition(pos) || o.blocksPath(oldPos, pos))) {
                    getCurrentRobot().setStatus(OperationalStatus.DEAD);
                    return DIED_FELL_IN_PIT;
                }

                if (o.getType() == ObstacleType.MINE &&
                        (o.blocksPosition(pos) || o.blocksPath(oldPos, pos))) {
                    // Step on / cross a mine -> die and remove the mine
                    getCurrentRobot().setStatus(OperationalStatus.DEAD);
                    obstacleList.remove(o);
                    return DIED_HIT_MINE;
                }
            }
            return SUCCESS;

        } else if (!isWithinBounds(pos)) {
            getCurrentRobot().setStatus(OperationalStatus.NORMAL);
            return FAILURE_OUT_OF_BOUNDS;
        }
        return FAILURE_OBSTRUCTED;
    }

    /**
     * deletes robots with a DEAD status
     */
    public void deleteDeadBots() {
        robots.removeIf(r -> r.getStatus() == OperationalStatus.DEAD);
        //if (GUI) gui.update();
    }

    public void deleteAllBots() {
        robots.clear();
        //if (GUI) gui.update();
    }

    public int getWIDTH() {
        return WIDTH;
    }

    public int getHEIGHT() {
        return HEIGHT;
    }

    /**
     * Returns the maze object.
     *
     * @return The maze object.
     */
    public List<Robot> getRobots() {
        return robots;
    }
}
