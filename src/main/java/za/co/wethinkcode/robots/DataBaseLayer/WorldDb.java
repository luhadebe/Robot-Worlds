package za.co.wethinkcode.robots.DataBaseLayer;

import net.lemnik.eodsql.QueryTool;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.Domain.world.World;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database operations related to storing, retrieving,
 * and managing {@link World} objects and their associated obstacles.
 * <p>
 * This class provides methods to connect/disconnect to the SQLite database,
 * save worlds with obstacles, list stored worlds, restore a world into memory,
 * and delete worlds by name.
 */
public class WorldDb {
    /** Prefix used for SQLite database URLs. */
    public static final String DISK_DB_URL_PREFIX = "jdbc:sqlite:";

    private final String dbUrl;
    private Connection connection;
    private WorldDAI DAI;

    /**
     * Constructs a new {@code WorldDb} instance.
     *
     * @param dbUrl The path to the SQLite database file.
     */
    public WorldDb(String dbUrl) {
        this.dbUrl = DISK_DB_URL_PREFIX + dbUrl;
    }

    /**
     * Establishes a connection to the database and initializes
     * the Data Access Interface (DAI).
     *
     * @throws RuntimeException if the connection fails.
     */
    public void connect() {
        try {
            connection = DriverManager.getConnection(dbUrl);
            DAI = QueryTool.getQuery(connection, WorldDAI.class);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Closes the active database connection.
     *
     * @throws SQLException if closing the connection fails.
     */
    public void disconnect() throws SQLException {
        connection.close();
    }

    /**
     * Saves a world and its associated obstacles into the database.
     *
     * @param world The {@link World} object to be saved.
     * @param name  The name of the world.
     * @throws SQLException if database operations fail.
     */
    public void saveWorldByName(World world, String name) throws SQLException {
        DAI.addWorld(name, world.getWIDTH());
        int world_id = DAI.recentlyAddedWorldId();
        for (Obstacle o : world.getObstacles()) {
            int x = o.getTopLeft().getX();
            int y = o.getTopLeft().getY();
            DAI.addObstacle(o.getType().toString(), x, y);
            int obstacle_id = DAI.recentlyAddedObstacleId();
            DAI.addWorldToObstacleLink(world_id, obstacle_id);
        }
    }

    /**
     * Retrieves a formatted table of all stored worlds,
     * including their size and number of obstacles.
     *
     * @return A string table representation of all worlds.
     */
    public String getWorlds() {
        StringBuilder table = new StringBuilder();
        table.append("World Name      | Size  | Number of obstacles\n---------------- ------- ----------------------\n");
        List<WorldDO> worldDOs = DAI.getWorlds();
        for (WorldDO wDO : worldDOs) {
            String worldName = wDO.getName();
            int size = wDO.getSize();
            int numberOfObstacles = 0;
            try {
                numberOfObstacles = DAI.getObstaclesByWorldName(wDO.getName()).size();
            } catch (Exception e) {
                // ignore if no obstacles found
            }
            table.append(worldName).append(" ".repeat(18 - worldName.length()))
                    .append(size).append(" ".repeat(8 - String.valueOf(size).length()))
                    .append(numberOfObstacles).append("\n");
        }
        return table.toString();
    }

    /**
     * Restores a world by name from the database and updates
     * the provided {@link World} instance with its obstacles and size.
     *
     * @param worldName     The name of the world to restore.
     * @param currentWorld  The current world instance to update.
     * @throws SQLException if database operations fail.
     */
    public void restoreWorldByName(String worldName, World currentWorld) throws SQLException {
        List<Obstacle> obstacleList = new ArrayList<>(List.of());
        WorldDO worldDO = DAI.getWorldByName(worldName);
        List<ObstacleDO> obstacleDOs = List.of();
        try {
            obstacleDOs = DAI.getObstaclesByWorldName(worldName);
        } catch (Exception e) {
            // ignore if no obstacles found
        }
        for (ObstacleDO oDO : obstacleDOs) {
            int x = oDO.getX();
            int y = oDO.getY();
            ObstacleType type = switch (oDO.getType().toLowerCase()) {
                case "bottomless pit" -> ObstacleType.BOTTOMLESS_PIT;
                case "lake" -> ObstacleType.LAKE;
                case "mountain" -> ObstacleType.MOUNTAIN;
                case "mine" -> ObstacleType.MINE;
                default -> ObstacleType.OBSTACLE;
            };
            obstacleList.add(new Obstacle(x, y, x, y, type));
        }

        currentWorld.setObstacles(obstacleList);
        currentWorld.setSize(worldDO.getSize());
    }

    /**
     * Deletes a world and all its associated obstacles from the database.
     *
     * @param worldName The name of the world to delete.
     */
    public void deleteWorldByName(String worldName) {
        WorldDO worldDO = DAI.getWorldByName(worldName);
        DAI.removeWorld(worldDO.getWorld_id());
        List<ObstacleDO> obstacleDOs = DAI.getObstaclesByWorldName(worldName);
        DAI.removeWorldToObstacleLink(worldDO.getWorld_id());
        for (ObstacleDO oDO : obstacleDOs) {
            DAI.removeObstacle(oDO.getId());
        }
    }
}
