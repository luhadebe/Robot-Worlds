package za.co.wethinkcode.robots.maze;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.Domain.maze.Maze;
import za.co.wethinkcode.robots.Domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.Domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.config.Config;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {

    @BeforeEach
    void setUp() {
        // Ensure config is loaded before each test
        Config.WIDTH = 10;
        Config.HEIGHT = 10;
        Config.OBSTACLE_MODE = "0"; // default for tests
    }

    @Test
    void testMazeWithRandomMode() {
        Maze maze = new Maze("Random");
        List<Obstacle> obstacles = maze.getObstacles();

        // Obstacles should not be null
        assertNotNull(obstacles);
        // Could be empty if overlap prevents placement, but should not throw
    }

    @Test
    void testMazeWithIntegerMode() {
        Maze maze = new Maze("3");  // request 3 obstacles
        List<Obstacle> obstacles = maze.getObstacles();

        assertNotNull(obstacles);
        assertTrue(obstacles.size() <= 3, "Obstacles should be at most 3 (overlap might reduce count)");
    }

    @Test
    void testMazeWithExplicitObstacleString() {
        String obstacleConfig = "BP[1,2] M[3,4] L[-1,-1]"; // Bottomless pit, mountain, lake
        Maze maze = new Maze(obstacleConfig);

        List<Obstacle> obstacles = maze.getObstacles();
        assertEquals(3, obstacles.size());

        Obstacle first = obstacles.getFirst();
        assertEquals(1, first.getBottomRight().getX());
        assertEquals(2, first.getBottomRight().getY());
        assertEquals(ObstacleType.BOTTOMLESS_PIT, first.getType());
    }

    @Test
    void testMazeWithInvalidObstacleString() {
        Maze maze = new Maze("InvalidString");
        List<Obstacle> obstacles = maze.getObstacles();

        // Should not crash, should just be empty
        assertNotNull(obstacles);
        assertTrue(obstacles.isEmpty());
    }

    @Test
    void testMazeEmptyModeFallsBackToConfig() {
        Config.OBSTACLE_MODE = "2"; // fallback mode
        Maze maze = new Maze("");
        List<Obstacle> obstacles = maze.getObstacles();

        assertNotNull(obstacles);
        assertTrue(obstacles.size() <= 2);
    }
}
