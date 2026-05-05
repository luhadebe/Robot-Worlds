package za.co.wethinkcode.robots.Domain.world;

import za.co.wethinkcode.robots.Domain.Position;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.robot.Robot;

import java.io.FileWriter;
import java.io.IOException;

/**
 * The AsciiWorld class is responsible for generating an ASCII representation of the world.
 * It takes a World object and creates a text file with the current state of the world,
 * including obstacles and robots.
 */
public class AsciiWorld {
    private final StringBuilder content = new StringBuilder();
    private final World world;

    /**
     * Constructor for AsciiWorld.
     *
     * @param world The World object representing the current state of the world.
     */
    public AsciiWorld(World world) {
        this.world = world;
        content.append("\n------Legend-------\n" +
                "MOUNTAIN :      🏔️\n" +
                "LAKE :          🌊\n" +
                "BOTTOMLESS_PIT :🕳️\n" +
                "MINE           :☢\uFE0F\n" +
                "ROBOT :         🤖\n");
    }


    /**
     * Returns the content of the ASCII representation.
     *
     * @return A StringBuilder containing the ASCII representation of the world.
     */
    public StringBuilder getContent() {
        return content;
    }

    /**
     * Generates an ASCII representation of the world and writes it to a text file.
     */
    public void printToTxt() {
        int width = world.getWIDTH() + 1;
        int height = world.getHEIGHT() + 1;

        int xOffset = width / 2;
        int yOffset = height / 2;

        String[][] grid = new String[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = "  ";
            }
        }

        // Place obstacles at their topLeft coordinate
        for (Obstacle obstacle : world.getObstacles()) {
            Position pos = obstacle.getTopLeft();
            int x = pos.getX();
            int y = pos.getY();

            if (isInsideGrid(x, y, width, height)) {
                int gridX = x + xOffset;
                int gridY = yOffset - y;

                String chr = switch (obstacle.getType()) {
                    case MOUNTAIN -> "🏔️";
                    case LAKE -> "🌊";
                    case BOTTOMLESS_PIT -> "🕳️";
                    case OBSTACLE -> "🧱";
                    case MINE -> "☢\uFE0F";
                    default -> "❓";

                };

                grid[gridY][gridX] = chr;
            }
        }

        // Place robots
        for (Robot robot : world.getBots()) {
            Position pos = robot.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            if (isInsideGrid(x, y, width, height)) {
                int gridX = x + xOffset;
                int gridY = yOffset - y;
                grid[gridY][gridX] = "\uD83E\uDD16";
            }
        }

        content.append(" _".repeat(width)).append("\n");
        for (int y = 0; y < height; y++) {
            content.append("|");
            for (int x = 0; x < width; x++) {
                content.append(grid[y][x]);
            }
            content.append("|\n");
        }
        content.append(" _".repeat(width)).append("\n");

        // Save to file
        try (FileWriter writer = new FileWriter("Ascii-World.txt")) {
            writer.write(content.toString());
            System.out.println("\nSuccessfully wrote world to Ascii-World.txt");
        } catch (IOException e) {
            System.out.println("\nFailed to write to file: " + e.getMessage());
        }
    }

    /**
     * Checks if the given world coordinates are inside the grid boundaries.
     *
     * @param x      The x-coordinate (can be negative).
     * @param y      The y-coordinate (can be negative).
     * @param width  The width of the grid.
     * @param height The height of the grid.
     * @return true if the coordinates are inside the world, false otherwise.
     */
    private boolean isInsideGrid(int x, int y, int width, int height) {
        int halfWidth = width / 2;
        int halfHeight = height / 2;
        return x >= -halfWidth && x <= halfWidth && y >= -halfHeight && y <= halfHeight;
    }
}
