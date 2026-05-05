package za.co.wethinkcode.robots.DataBaseLayer;

import net.lemnik.eodsql.ResultColumn;

/**
 * Data Object (DO) representing a World entity in the database.
 *
 * <p>This class acts as a simple container for data retrieved from
 * or stored in the database. It corresponds to a row in the "World"
 * table and provides getter and setter methods for each column.</p>
 */
public class WorldDO {
    /** The unique identifier (primary key) of the world. */
    private int id;

    /** The name of the world. */
    private String name;

    /** The size of the world (e.g., dimensions or width). */
    private int size;

    /**
     * Default constructor for creating an empty WorldDO.
     * Required for frameworks and libraries that instantiate
     * objects via reflection (e.g., EODSQL).
     */
    public WorldDO() {
    }

    /**
     * Gets the unique world ID.
     *
     * @return the world ID
     */
    public int getWorld_id() {
        return id;
    }

    /**
     * Sets the world ID (maps to the "world_id" column in the database).
     *
     * @param id the unique identifier of the world
     */
    @ResultColumn(value = "world_id")
    public void setWorld_id(int id) {
        this.id = id;
    }

    /**
     * Gets the world name.
     *
     * @return the name of the world
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the world name.
     *
     * @param name the name of the world
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the size of the world.
     *
     * @return the size of the world
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the size of the world.
     *
     * @param size the size of the world
     */
    public void setSize(int size) {
        this.size = size;
    }
}
