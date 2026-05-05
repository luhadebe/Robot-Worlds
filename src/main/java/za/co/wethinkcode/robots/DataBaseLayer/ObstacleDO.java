package za.co.wethinkcode.robots.DataBaseLayer;

/**
 * Data Object (DO) representing an Obstacle entity in the database.
 *
 * <p>This class acts as a simple container for data retrieved from or stored in the database.
 * It corresponds to a row in the "Obstacle" table and provides getter and setter methods for each column.</p>
 */
public class ObstacleDO {
    /** The unique identifier (primary key) of the obstacle. */
    private int id;

    /** The type of the obstacle (e.g., "lake", "mountain", "mine"). */
    private String type;

    /** The X-coordinate position of the obstacle in the world. */
    private int x;

    /** The Y-coordinate position of the obstacle in the world. */
    private int y;

    /**
     * Gets the unique obstacle ID.
     *
     * @return the obstacle ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the obstacle ID.
     *
     * @param id the unique identifier of the obstacle
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the type of the obstacle.
     *
     * @return the obstacle type
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type of the obstacle.
     *
     * @param type the type of the obstacle
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Gets the X-coordinate of the obstacle.
     *
     * @return the X-coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Sets the X-coordinate of the obstacle.
     *
     * @param x the X-coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Gets the Y-coordinate of the obstacle.
     *
     * @return the Y-coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Sets the Y-coordinate of the obstacle.
     *
     * @param y the Y-coordinate
     */
    public void setY(int y) {
        this.y = y;
    }
}
