package za.co.wethinkcode.robots.Infrastructure.client;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.protocol.ClientRequest;
import za.co.wethinkcode.robots.protocol.FormatJson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.Scanner;

import static za.co.wethinkcode.robots.config.Config.*;

/**
 * Client class for connecting to the server and sending commands.
 * This class handles the client-side logic for interacting with the robot server.
 */
public class Client {

    private static String robotName;

    public static void main(String[] args) {
        loadConfig("config.properties");

        try (
                Socket socket = new Socket(HOST, PORT);
                PrintStream out = new PrintStream(socket.getOutputStream());
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            System.out.println("Connected to the server. Initializing client robot...");
            System.out.println("Launch a robot using: launch <robottype> <robotname>");
            System.out.println("Robot types: Sniper, Soldier, Bomber ,Hitbot<default>");

            // Start listener thread
            Thread serverListener = new Thread(() -> listenToServer(in));
            serverListener.setDaemon(true);
            serverListener.start();

            // Main command input loop
            commandLoop(out);

        } catch (IOException e) {
            System.out.println("Client failed to connect or communicate. " + e.getMessage());
        }
    }

    /**
     * The function is used to run the main loop of accepting user input and sending commands to the server.
     *
     * @param out - output stream to server
     */
    private static void commandLoop(PrintStream out) {
        // Main command loop
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("> Enter command: ");
            String commandLine = scanner.nextLine().trim();

            if (commandLine.isEmpty()) {
                continue;
            }

            try {
                JsonObject request = buildRequest(commandLine);
                if (request == null) {
                    System.out.println("Invalid command.");
                    continue;
                }

                out.println(request);
                out.flush();

            } catch (Exception e) {
                System.out.println("Error while processing command: " + e.getMessage());
                System.out.print(robotName + " > ");
            }
        }
    }

    /**
     * Parses the input command line and builds a JSON request.
     *
     * @param commandLine The full user command input.
     * @return JsonObject formatted request or null if invalid.
     */
    public static JsonObject buildRequest(String commandLine) {
        String[] parts = commandLine.split(" ");
        String command = parts[0].toLowerCase();
        String[] arguments = Arrays.copyOfRange(parts, 1, parts.length);

        if (command.equals("launch") && arguments.length == 2) {
            robotName = arguments[1];
            return switch (arguments[0].toLowerCase()) {
                case "sniper" -> ClientRequest.request(robotName, "launch", new String[]{"sniper", "1", "5"});
                case "soldier" -> ClientRequest.request(robotName, "launch", new String[]{"soldier", "3", "3"});
                case "bomber" -> ClientRequest.request(robotName, "launch", new String[]{"bomber", "3", "3"});
                default -> ClientRequest.request(robotName, "launch", new String[]{"hitbot", "5", "1"});
            };
        }

        // Require a robot to be launched before further commands
        if (robotName == null || robotName.isEmpty()) {
            System.out.println("Please launch a robot first.");
            return null;
        }

        return ClientRequest.request(robotName, command, arguments);
    }

    /**
     * Listens to the server for incoming messages and processes them.
     * This method handles the server's responses and formats them for display.
     *
     * @param in BufferedReader for receiving responses from the server
     */
    private static void listenToServer(BufferedReader in) {
        try {
            String rawResponse;
            while ((rawResponse = in.readLine()) != null) {
                System.out.println(FormatJson.formatted(rawResponse));
                System.out.print(robotName + " > ");

                if (rawResponse.contains("DEAD") || rawResponse.contains("QUIT") || rawResponse.toLowerCase().contains("quit")) {
                    System.out.println("----- Your Robot DIED... ------");

                    System.exit(0);
                }
                else if (rawResponse.contains("!<RELOADING>")){
                    System.out.println("Your Robot is \uD83D\uDD01 RELOADING...");

                }
                else if (rawResponse.contains("!<REPAIRING>")){
                    System.out.println("Your Robot is \uD83D\uDEE0\uFE0F REPAIRING...");

                }
                else if (rawResponse.contains("!<SETTING_MINE>")){
                    System.out.println("Your Robot is \uD83D\uDCA3 \uD83E\uDDE8 SETTING A MINE...");

                }
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server. " + e.getMessage());
        }
    }
}
