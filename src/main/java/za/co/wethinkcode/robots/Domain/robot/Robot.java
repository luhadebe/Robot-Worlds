package za.co.wethinkcode.robots.Domain.robot;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.Direction;
import za.co.wethinkcode.robots.Domain.OperationalStatus;
import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Infrastructure.server.MultiServers;
import za.co.wethinkcode.robots.Infrastructure.server.Server;
import za.co.wethinkcode.robots.protocol.StateJson;

import java.util.Objects;

import static za.co.wethinkcode.robots.Domain.Direction.*;
import static za.co.wethinkcode.robots.Domain.OperationalStatus.*;
import static za.co.wethinkcode.robots.config.Config.*;

/**
 * The Robot class represents a robot in the world.
 * It contains information about the robot's position, direction, status, and other attributes.
 */
public class Robot {

    private final String type;
    private final int bulletDistance;
    private Position position;
    private Direction currentDirection;
    private OperationalStatus status;
    private String name;
    private int shield;
    private int maxShots = MAX_SHOTS;
    private int maxShields = MAX_SHIELD;
    private int shots;
    private final int visibility; // Added for getVisibility method
    private JsonObject lastResponse;

    /**
     * Constructor for the Robot class.
     * Initializes the robot's name, type, direction, status, shield, and shots.
     *
     * @param name The name of the robot.
     * @param type The type of the robot.
     */
    public Robot(String name, String type) {
        super();
        this.position = new Position(0, 0);
        this.name = name;
        this.currentDirection = NORTH;
        this.status = NORMAL;
        if (type.equals("sniper")) {
            maxShots = 1;
            maxShields = 1;
        } else if (type.equals("soldier")) {
            maxShots = 3;
            maxShields = 3;
        } else if (type.equals("bomber")) {
            maxShots = 3;
            maxShields = 3;
        } else type = "hitbot";
        this.type = type;
        bulletDistance = 6 - maxShots;

        // Start with 0 shields and shots as expected by tests
        shots = maxShots;    // Changed from maxShots
        shield = maxShields;   // Changed from maxShields
        visibility = 5; // Default visibility value
    }

    /**
     * Default constructor for the Robot class.
     * Initializes the robot's name, type, direction, status, shield, and shots.
     */
    public Robot() {
        this("Robot", "bomber");
    }



    /**
     * Gets the distance that the bullet can travel.
     *
     * @return The distance the bullet can travel.
     */
    public int getBulletDistance() {
        return bulletDistance;
    }

    /**
     * Gets the robot's type.
     *
     * @return The type of the robot.
     */

    public String getType() {
        return type;
    }

    /**
     * Gets the robot's current status.
     *
     * @return The operational status of the robot.
     */
    public OperationalStatus getStatus() {
        return this.status;
    }

    /**
     * Sets the robot's position.
     *
     * @param status The new operational status of the robot.
     */
    public void setStatus(OperationalStatus status) {
        this.status = status;

    }

    /**
     * Gets the robot's current shots level.
     *
     * @return The shots level of the robot.
     */
    public int getShots() {
        return shots;
    }

    /**
     * Gets the robot's current shields level.
     *
     * @return The shields level of the robot.
     */
    public int getShields() {
        return shield;
    }

    /**
     * Gets the robot's visibility range.
     *
     * @return The visibility range of the robot.
     */
    public int getVisibility() {
        return visibility;
    }

    /**
     * Decrements robot's shots by 1
     */
    public void decrementShot() {
        if (shots > 0) shots--;
    }

    /**
     * Gets the robot's current direction.
     *
     * @return The current direction of the robot.
     */
    public Direction getCurrentDirection() {
        return this.currentDirection;
    }

    /**
     * Updates the robot's direction based on whether it turns right or left.
     *
     * @param turnRight True if the robot turns right, false if it turns left.
     */
    public void updateDirection(boolean turnRight) {
        this.currentDirection = switch (getCurrentDirection()) {
            case NORTH -> turnRight ? EAST : WEST;
            case EAST -> turnRight ? SOUTH : NORTH;
            case SOUTH -> turnRight ? WEST : EAST;
            case WEST -> turnRight ? NORTH : SOUTH;
        };
    }

    /**
     * Returns a string representation of the robot's current state.
     *
     * @return A string representation of the robot's position, direction, shields, shots, and status.
     */
    @Override
    public String toString() {
        return "{ 'position':[" + this.position.getX() + ", " + this.position.getY() + "]," +
                "'direction': " + this.currentDirection + ", " + "'shields': " + this.shield
                + ", 'shots': " + this.shots + ", 'status': " + this.status + " }";
    }

    /**
     * Gets the robot's current position.
     *
     * @return The current position of the robot.
     */
    public Position getPosition() {
        return this.position;
    }

    /**
     * Sets the robot's position.
     *
     * @param pos The new position of the robot.
     */
    public void setPosition(Position pos) {
        this.position = pos;
    }

    /**
     * Gets the robot's name.
     *
     * @return The name of the robot.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the robot's name.
     *
     * @param name The new name of the robot.
     */
    public void setName(String name) {
        this.name = name;
    }

    public JsonObject getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(JsonObject response) {
        this.lastResponse = response;
    }

    /**
     * Checks if robot hits another robot and updates the state.
     *
     * @param targetRobot Another robot instance.
     * @return Boolean whether robot was hit.
     */
    public boolean hit(Robot targetRobot) {
        boolean result;
        if (shots <= 0) return false;
        result = switch (currentDirection) {
            case NORTH -> targetRobot.gotHit(NORTH, this);
            case EAST -> targetRobot.gotHit(EAST, this);
            case SOUTH -> targetRobot.gotHit(SOUTH, this);
            case WEST -> targetRobot.gotHit(WEST, this);
        };
        return result;
    }

    public void hitThisBot() {
        if (this.shield <= 0) {
            this.status = DEAD;

            Server handler = MultiServers.clientHandlerMap.get(this.name);
            if (handler != null) {
                handler.sendQuit("DEAD: You've been Shot!");
            }

        } else shield--;
    }

    /**
     * updates state robot was hit.
     */
    private boolean gotHit(Direction direction, Robot bullet) {
        System.out.println(bullet.bulletDistance);
        boolean isHit = switch (direction) {
            case NORTH ->
                    (this.position.getY() < bullet.position.getY()) && (this.position.getY() >= bullet.position.getY() - bullet.bulletDistance) && this.position.getX() == bullet.position.getX();
            case SOUTH ->
                    (this.position.getY() > bullet.position.getY()) && (this.position.getY() <= bullet.position.getY() + bullet.bulletDistance) && this.position.getX() == bullet.position.getX();
            case EAST ->
                    (this.position.getX() > bullet.position.getX()) && (this.position.getX() <= bullet.position.getX() + bullet.bulletDistance) && this.position.getY() == bullet.position.getY();
            case WEST ->
                    (this.position.getX() < bullet.position.getX()) && (this.position.getX() >= bullet.position.getX() - bullet.bulletDistance) && this.position.getY() == bullet.position.getY();
        };
        if (isHit) {
            if (this.shield <= 0) {
                this.status = DEAD;

                Server handler = MultiServers.clientHandlerMap.get(this.name);
                if (handler != null) {
                    handler.sendQuit("DEAD: You've been Shot!");
                }

            } else shield--;
        }
        return isHit;
    }

    /**
     * Gets the robot's state as a JSON object.
     *
     * @return A JSON object representing the robot's state.
     */
    public JsonObject state() {
        return StateJson.state(this);
    }

    /**
     * Adds a property to the robot's state.
     *
     * @param key   The property key.
     * @param value The property value.
     */
    public void addProperty(String key, String value) {
        // Implementation depends on how you want to store additional properties
        // For now, this is a placeholder method
    }

    /**
     * Adds a property to the robot's state with OperationalStatus.
     *
     * @param key    The property key.
     * @param status The operational status value.
     */
    public void addProperty(String key, OperationalStatus status) {
        addProperty(key, status.toString());
    }

    /**
     * Reloads the robot's shots.
     * It sets the status to RELOAD, sends a reload message to the server,
     * waits for a specified duration, and then resets the status to NORMAL.
     *
     * @return true if the reload was successful.
     */
    public boolean reload() {
        try {
            setStatus(RELOAD);
            Server handler = MultiServers.clientHandlerMap.get(this.name);
            if (handler != null) {
                handler.sendReloadMessage();
            }
            shots = maxShots;
            Thread.sleep(REPAIR_DURATION * 1000L);
            setStatus(NORMAL);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    /**
     * Repairs the robot's shields.
     * It sets the status to REPAIR, sends a repair message to the server,
     * waits for a specified duration, and then resets the status to NORMAL.
     *
     * @return true if the repair was successful.
     */
    public boolean repair() {
        try {
            setStatus(REPAIR);
            Server handler = MultiServers.clientHandlerMap.get(this.name);
            if (handler != null) {
                handler.sendRepairMessage();
            }
            shield = maxShields;
            Thread.sleep(REPAIR_DURATION * 1000L);
            setStatus(NORMAL);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
    public boolean setMine(){
        try{ setStatus(SETTING_MINE);
        Server handler = MultiServers.clientHandlerMap.get(this.name);
        if (handler != null) {
            handler.sendSettingMineMessage();
        }
        int cacheShield = shield;
        shield = 0;
        Thread.sleep(MINE_SET_TIME * 1000L);
        shield = cacheShield;
        setStatus(NORMAL);
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Robot other = (Robot) obj;
        return Objects.equals(this.name, other.getName());
    }

    /**
     * Generates a hash code for the robot based on its name.
     *
     * @return The hash code of the robot.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }


}