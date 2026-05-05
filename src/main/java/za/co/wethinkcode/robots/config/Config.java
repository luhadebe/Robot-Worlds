package za.co.wethinkcode.robots.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/**
 * The {@code Config} class is responsible for loading, storing,
 * and updating configuration settings for the robot simulation.
 *
 * <p>Configuration values are read from a {@code config.properties} file
 * and stored in static variables for global access.</p>
 *
 * <p>It also provides functionality to override configuration values
 * at runtime using command-line arguments.</p>
 */
public class Config {

    /** Time in milliseconds required to set a mine. */
    public static int MINE_SET_TIME;

    /** Height of the world grid. */
    public static int HEIGHT;

    /** Width of the world grid. */
    public static int WIDTH;

    /** Hostname or IP address of the server. */
    public static String HOST;

    /** Port number for the server to listen on. */
    public static int PORT;

    /** Maximum visibility range of a robot in the world. */
    public static int VISIBILITY;

    /** Duration (in seconds) required to repair a robot. */
    public static int REPAIR_DURATION;

    /** Duration (in seconds) required to reload a robot’s weapon. */
    public static int RELOAD_DURATION;

    /** Maximum shield strength a robot can have. */
    public static int MAX_SHIELD;

    /** Maximum number of shots a robot can carry. */
    public static int MAX_SHOTS;

    /** Obstacle configuration mode (e.g., "random", "manual", or custom positions). */
    public static String OBSTACLE_MODE;

    /**
     * Loads configuration settings from the specified properties file.
     * <p>The properties file should contain key-value pairs defining
     * world size, visibility, repair/reload times, mine set time,
     * shield/shots capacity, and obstacle settings.</p>
     *
     * @param configFile the path to the configuration file
     * @throws RuntimeException if the file cannot be read
     */
    public static void loadConfig(String configFile) {
        Properties properties = new Properties();
        File rawFile = new File(configFile);

        // Ensures the correct absolute path to the config file is used
        File file = new File(rawFile.getAbsolutePath().replace(
                "config.properties",
                "src/main/java/za/co/wethinkcode/robots/config/config.properties"
        ));

        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            properties.load(fileInputStream);
            HEIGHT = Integer.parseInt(properties.getProperty("HEIGHT"));
            WIDTH = Integer.parseInt(properties.getProperty("WIDTH"));
            HOST = properties.getProperty("HOST");
            PORT = Integer.parseInt(properties.getProperty("PORT"));
            VISIBILITY = Integer.parseInt(properties.getProperty("VISIBILITY"));
            REPAIR_DURATION = Integer.parseInt(properties.getProperty("REPAIR_DURATION"));
            RELOAD_DURATION = Integer.parseInt(properties.getProperty("RELOAD_DURATION"));
            MINE_SET_TIME = Integer.parseInt(properties.getProperty("MINE_SET_TIME"));
            MAX_SHIELD = Integer.parseInt(properties.getProperty("MAX_SHIELD"));
            MAX_SHOTS = Integer.parseInt(properties.getProperty("MAX_SHOTS"));
            OBSTACLE_MODE = properties.getProperty("OBSTACLE_MODE");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration file: " + configFile, e);
        }
    }

    /**
     * Updates configuration values based on command-line arguments.
     * <p>This method overrides specific settings (world size, port, obstacles)
     * and writes them back to the {@code config.properties} file.</p>
     *
     * @param port the port number to run the server on
     * @param size the size of the world (applies to both height and width)
     * @param obstaclePos optional list of obstacle positions;
     *                    if {@code null}, defaults are applied
     */
    public static void setFromArgs(int port, int size, List<String> obstaclePos) {
        HEIGHT = size;
        WIDTH = size;
        PORT = port;

        if (obstaclePos != null) {
            OBSTACLE_MODE = parseObstacles(obstaclePos);
        } else if (size == 1) {
            OBSTACLE_MODE = "0";
        }

        String filePath = "src/main/java/za/co/wethinkcode/robots/config/config.properties";
        Properties props = new Properties();

        try (FileInputStream in = new FileInputStream(filePath)) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Could not load properties file.");
            e.printStackTrace();
            return;
        }

        props.setProperty("HEIGHT", String.valueOf(size));
        props.setProperty("WIDTH", String.valueOf(size));
        props.setProperty("PORT", String.valueOf(port));
        props.setProperty("OBSTACLE_MODE", OBSTACLE_MODE);

        try (FileOutputStream out = new FileOutputStream(filePath)) {
            props.store(out, "Updated specific properties");
        } catch (IOException e) {
            System.out.println("Could not save updated properties.");
            e.printStackTrace();
        }
    }

    /**
     * Converts a list of obstacle positions into a formatted string representation.
     * <p>Each position is wrapped in square brackets and separated by spaces.</p>
     *
     * @param obstacles a list of obstacle positions as strings
     * @return a single string containing all formatted obstacle positions
     */
    private static String parseObstacles(List<String> obstacles) {
        StringBuilder obstacleStr = new StringBuilder();
        for (String pos : obstacles) {
            pos = "[" + pos + "]";
            obstacleStr.append(pos).append(" ");
        }
        return obstacleStr.toString().trim();
    }
}
