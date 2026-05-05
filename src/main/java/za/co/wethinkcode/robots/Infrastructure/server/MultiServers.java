package za.co.wethinkcode.robots.Infrastructure.server;

import com.fasterxml.jackson.core.JsonProcessingException;
import picocli.CommandLine;
import picocli.CommandLine.Option;
import za.co.wethinkcode.flow.Recorder;
import za.co.wethinkcode.robots.Domain.command.*;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.config.Config;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The {@code MultiServers} class is responsible for managing multiple client connections
 * and handling server-side commands. It sets up the server environment, initializes
 * world configurations, processes input commands, and coordinates saving/restoring
 * of game states.
 *
 * <p>This class makes use of the {@link MultiServerEngine} to handle network communication
 * and client sessions. Additionally, it integrates with command implementations from
 * the {@code Domain.command} package.</p>
 *
 * <p>Usage: This class can be executed via command line with options for port,
 * world size, and obstacle positions.</p>
 */
public class MultiServers implements Runnable {

    /**
     * A thread-safe map storing connected client handlers.
     * Key = client identifier, Value = {@link Server} instance handling that client.
     */
    public static final ConcurrentHashMap<String, Server> clientHandlerMap = new ConcurrentHashMap<>();

    /** Database file name used for saving/restoring worlds. */
    private static final String dbUrl = "robotworlds.db";

    /** Reference to the running server engine instance. */
    private static MultiServerEngine server;

    // Static block to log application runs
    static {
        try {
            new Recorder().logRun();
        } catch (Exception e) {
            System.out.println("Error check : " + e.getMessage());
        }
    }

    /** The port number the server should listen on (default: 5000). */
    @Option(names = {"-p", "--port"}, description = "Port Number", defaultValue = "5000")
    private int portOfServer;

    /** The size of the square game world (default: 1). */
    @Option(names = {"-s", "--size"}, description = "World Size (square size) i.e size 2 = 2-by-2 square", defaultValue = "1")
    private int sizeOfWorld;

    /** List of obstacle positions to initialize in the world, if any. */
    @Option(names = {"-o", "--obstacle"}, description = "Obstacle location in x,y i.e '-2,1'")
    private List<String> obstaclePosition;

    /**
     * Returns the currently running {@link MultiServerEngine} instance.
     *
     * @return the active server instance
     */
    public static MultiServerEngine getServer() {
        return server;
    }

    /**
     * Entry point of the server. Initializes configuration and starts the server.
     *
     * @param args command line arguments such as port, size, or obstacles
     */
    public static void main(String[] args) {
        Config.loadConfig("config.properties");
        int exitCode = new CommandLine(new MultiServers()).execute(args);
        System.exit(exitCode);
    }

    /**
     * Processes a given server command string and performs the appropriate action
     * on the {@link World} instance.
     *
     * <p>Supported commands include:</p>
     * <ul>
     *   <li><b>quit/shutdown</b> - shuts down the server</li>
     *   <li><b>dump</b> - prints the current world state</li>
     *   <li><b>save</b> - saves the world state to database</li>
     *   <li><b>restore</b> - restores a saved world state</li>
     *   <li><b>worlds</b> - lists all saved worlds</li>
     *   <li><b>robots</b> - prints connected robots</li>
     *   <li><b>purge</b> - removes a specific robot</li>
     * </ul>
     *
     * @param command       the input command string
     * @param worldInstance the world instance to operate on
     */
    public static void processCommand(String command, World worldInstance) {
        String[] parts = command.split(" ");
        command = parts[0];
        switch (command.toLowerCase()) {
            case "quit":
            case "shutdown":
                QuitCommand.getInstance().quit(server);
                System.exit(0);
                break;
            case "dump":
                try {
                    DumpCommand.getInstance().dump(worldInstance);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                break;
            case "save":
                try {
                    SaveCommand.getInstance(dbUrl).save(worldInstance, parts[1]);
                } catch (SQLException e) {
                    if (e.getMessage().contains("UNIQUE constraint failed")) {
                        System.out.printf("Could Not Save World... : '%s' already Exists!", parts[1]);
                    } else {
                        System.out.println("Could Not Save World...");
                    }
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("Error: Did not get World name; 'save <world name>'");
                }
                break;
            case "restore":
                try {
                    RestoreCommand.getInstance(dbUrl).restore(worldInstance, parts[1]);
                } catch (SQLException e) {
                    throw new RuntimeException("Restore failed: " + e.getMessage());
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("Error: Did not get World name; 'restore <world name>'");
                }
                break;
            case "worlds":
                try {
                    WorldsCommand.getInstance(dbUrl).worlds();
                } catch (SQLException e) {
                    throw new RuntimeException("Fetching Worlds failed: " + e.getMessage());
                }
                break;
            case "robots":
                try {
                    RobotsCommand.getInstance().printRobots(worldInstance);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                break;
            case "purge":
                try {
                    if (parts.length < 2) {
                        System.out.println("Error: Did not get robot name; 'purge <robot name>'");
                        break;
                    }
                    com.google.gson.JsonArray args = new com.google.gson.JsonArray();
                    args.add(parts[1]);
                    PurgeCommand purgeCommand = PurgeCommand.getInstance();
                    purgeCommand.setArguments(args);
                    var result = purgeCommand.execute(worldInstance);
                    if (result.has("message")) {
                        System.out.println(result.get("message").getAsString());
                    } else {
                        System.out.println(result);
                    }
                } catch (Exception e) {
                    System.out.println("Error purging robot: " + e.getMessage());
                    System.out.println();
                }
                break;
        }
    }

    /**
     * Prints the server command prompt indicator.
     */
    public static void printServerPrompt() {
        System.out.print("\nServer Command> ");
    }

    /**
     * Initializes and runs the server.
     * <p>This includes:</p>
     * <ul>
     *   <li>Loading configuration</li>
     *   <li>Creating a new {@link World} instance</li>
     *   <li>Starting the {@link MultiServerEngine}</li>
     *   <li>Entering an interactive loop to read and process server commands</li>
     * </ul>
     */
    @Override
    public void run() {
        Config.loadConfig("config.properties");
        Config.setFromArgs(portOfServer, sizeOfWorld, obstaclePosition);
        World worldInstance = new World(false, sizeOfWorld, sizeOfWorld);
        server = new MultiServerEngine(worldInstance);

        try {
            server.start(Config.PORT);
        } catch (IOException e) {
            System.err.println("Failed to bind to port: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Server Command> ");
            String command;
            try {
                command = scanner.nextLine().trim();
                processCommand(command, worldInstance);
            } catch (Exception e) {
                System.out.println("No input available, exiting input loop.");
                break;
            }
        }
    }
}
