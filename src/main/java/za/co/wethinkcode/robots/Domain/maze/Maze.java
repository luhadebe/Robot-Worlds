package za.co.wethinkcode.robots.Domain.maze;

import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.config.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Maze class represents a maze with obstacles.
 * It contains a list of obstacles and provides methods to access them.
 */
public class Maze {

    private List<Obstacle> obstacleList = new ArrayList<>();

    /**
     * Constructor for the Maze class.
     * It loads the configuration and initializes the maze with obstacles based on the configuration.
     */
    public Maze(String mode) {
        // Only load config if it hasn't been loaded yet (for testing purposes)
        if (Config.WIDTH == 0 || Config.HEIGHT == 0) {
            Config.loadConfig("config.properties");
        }
        mode = mode.isEmpty() ? Config.OBSTACLE_MODE : mode;
        if (mode.equals("Random")) {
            Random r = new Random();
            randomize(r.nextInt(0, Config.WIDTH));

        } else if (isInt(mode)) {
            randomize(Integer.parseInt(mode));
        } else if (mode.contains("[")) {
            try {
                obstacleList = processObjectStringArray(mode);

            } catch (Exception e) {
                System.out.println("Cannot get Obstacles from Config " + e.getMessage());
                obstacleList = new ArrayList<>();
            }
        }
    }

    private ArrayList<Obstacle> processObjectStringArray(String obsStr) {

        ArrayList<Obstacle> obstacleList = new ArrayList<>();
        String[] obs = obsStr.split(" ");
        for (String o : obs) {

            String[] parts = o.split(",");
            String[] parts_1 = parts[0].split("\\[");
            String oType = parts_1[0];

            int x = Integer.parseInt(parts_1[1]);
            int y = Integer.parseInt(parts[1].substring(0, parts[1].length() - 1));

            ObstacleType type = switch (oType) {
                case "BP" -> ObstacleType.BOTTOMLESS_PIT;
                case "M" -> ObstacleType.MOUNTAIN;
                case "L" -> ObstacleType.LAKE;
                case "" -> ObstacleType.OBSTACLE;
                case "M2" -> ObstacleType.MINE;
                default -> throw new IllegalStateException("Unexpected value: " + oType);
            };

            obstacleList.add(new Obstacle(x, y, x, y, type));

        }
        return obstacleList;
    }

    /**
     * Gets the list of obstacles in the maze.
     *
     * @return The list of obstacles.
     */
    public List<Obstacle> getObstacles() {
        return obstacleList;
    }

    /**
     * @param n The number of random obstacles to be generated.
     *          adds "n" random types of obstacles in the maze
     */
    private void randomize(int n) {
        // Config should already be loaded by constructor
        Random r = new Random();
        Obstacle newObstacle;

        // Check if the world is large enough to place obstacles
        if (Config.WIDTH <= 1 || Config.HEIGHT <= 1) {
            System.out.println("World too small to place obstacles (WIDTH: " + Config.WIDTH + ", HEIGHT: " + Config.HEIGHT + ")");
        }

        for (int i = 0; i < n; i++) {
            boolean canAdd = true;

            // Ensure we have valid bounds for random generation
            int maxX = Config.WIDTH / 2;
            int maxY = Config.HEIGHT / 2;

            int topLeftX = r.nextInt(-maxX, maxX);
            int topLeftY = r.nextInt(-maxY, maxY);
            ObstacleType type = ObstacleType.values()[r.nextInt(0, ObstacleType.values().length)];
            newObstacle = new Obstacle(topLeftX, topLeftY, topLeftX, topLeftY, type);

            for (Obstacle o : obstacleList) {
                if (o.isOverlapping(newObstacle)) {
                    canAdd = false;
                    break;
                }
            }

            // Only add the obstacle if we found a valid position and it was created
            if (canAdd) {
                obstacleList.add(newObstacle);
            }
        }

    }

    /**
     * Checks if a string can be parsed as an integer.
     *
     * @param n The string to check.
     * @return true if the string can be parsed as an integer, false otherwise.
     */
    private boolean isInt(String n) {
        try {
            Integer.parseInt(n);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
