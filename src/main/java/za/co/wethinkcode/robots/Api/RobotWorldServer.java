package za.co.wethinkcode.robots.Api;

import io.javalin.Javalin;
import io.javalin.json.JavalinGson;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.robot.Robot;
import za.co.wethinkcode.robots.Domain.world.World;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;

/**
 * RobotWorldServer sets up and runs the REST API server for managing robot worlds.
 * <p>
 * It uses Javalin as the web framework and exposes endpoints for:
 * <ul>
 *     <li>Retrieving the current world state</li>
 *     <li>Restoring a world by name from the database</li>
 *     <li>Launching robots into the world</li>
 *     <li>Querying robot states</li>
 * </ul>
 * In addition, a socket server is also started on port 5000 for potential raw socket connections.
 */
public class RobotWorldServer {
    private final Javalin server;
    private final World currentWorld;
    private final WorldDb worldDb;

    /**
     * Creates a new instance of the RobotWorldServer.
     *
     * @param currentWorld the in-memory representation of the world
     * @param worldDb      the database connection for storing/restoring worlds
     */
    public RobotWorldServer(World currentWorld, WorldDb worldDb) {
        this.currentWorld = currentWorld;
        this.worldDb = worldDb;

        server = Javalin.create(config -> {
            config.jsonMapper(new JavalinGson());
        });

        // Registers API routes
        registerRoutes();
    }

    /**
     * Registers all API routes (world and robot endpoints).
     */
    private void registerRoutes() {
        // GET current world
        server.get("/world", ctx -> RobotWorldApiHandler.getCurrentWorld(ctx, currentWorld));

        // GET world by name
        server.get("/world/{name}", ctx -> RobotWorldApiHandler.getNamedWorld(ctx, currentWorld, worldDb));

        // POST robot by name
        server.post("/robot/{name}", ctx -> RobotWorldApiHandler.launchRobot(ctx, currentWorld));

        // GET robot by name
        server.get("/robot/{name}", ctx -> {
            Robot robot = currentWorld.getRobotByName(ctx.pathParam("name"));
            if (robot != null && robot.getLastResponse() != null) {
                ctx.json(robot.getLastResponse());
            } else if (robot != null) {
                ctx.json(Map.of("state", robot.state())); // fallback if never launched
            } else {
                ctx.status(404).json(Map.of("error", "Robot not found"));
            }
        });
    }

    /**
     * Main entry point for starting the Robot World servers.
     * <p>
     * This method starts:
     * <ul>
     *     <li>A socket server on port 5000</li>
     *     <li>A REST API server (Javalin) on port 7000</li>
     * </ul>
     *
     * @param args program arguments (not used)
     */
    public static void main(String[] args) {
        // Start socket server on port 5000 in background
        new Thread(() -> {
            try {
                System.out.println("Starting socket server on port 5000...");
                ServerSocket serverSocket = new ServerSocket(5000);
                while (true) {
                    Socket client = serverSocket.accept();
                    System.out.println("Client connected: " + client.getInetAddress());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // Start Javalin REST API server on port 7000
        World world = new World(false, 20, 20);
        WorldDb db = new WorldDb("robotworlds.db");
        db.connect();

        RobotWorldServer server = new RobotWorldServer(world, db);
        server.start(7000);

        System.out.println("Javalin API server started on port 7000");
    }

    /**
     * Starts the REST API server on the given port.
     *
     * @param port the port number to listen on
     */
    public void start(int port) {
        server.start(port);
    }

    /**
     * Stops the REST API server.
     */
    public void stop() {
        server.stop();
    }
}
