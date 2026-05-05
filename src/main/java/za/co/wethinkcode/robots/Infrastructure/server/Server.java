package za.co.wethinkcode.robots.Infrastructure.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.protocol.FormatJson;
import za.co.wethinkcode.robots.protocol.ServerResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.net.SocketException;

import static za.co.wethinkcode.robots.Infrastructure.server.CommandHandler.handleCommand;
//import static za.co.wethinkcode.robots.client.Client.formatServerResponse;

/**
 * Server class to handle client connections and process commands.
 */
public class Server implements Runnable {

    private static World world;
    private final Socket socket;
    private String robotName;

    /**
     * Constructor to initialize the server with a socket and world instance.
     *
     * @param socket        The socket for client connection.
     * @param worldInstance The world instance to interact with.
     * @throws IOException If an I/O error occurs when creating the input/output streams.
     */
    public Server(Socket socket, World worldInstance) throws IOException {
        String clientMachine = socket.getInetAddress().getHostName();
        System.out.println("Connection from " + clientMachine);
        MultiServers.printServerPrompt();
        world = worldInstance;
        this.socket = socket;
    }

    /**
     * @return world of the server
     */
    public static World getWorld() {
        return world;
    }

    /**
     * The main method that runs the server and handles client requests.
     */
    public void run() {
        try (PrintStream out = new PrintStream(socket.getOutputStream());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String messageFromClient;
            while ((messageFromClient = in.readLine()) != null) {
                JsonObject request = JsonParser.parseString(messageFromClient).getAsJsonObject();
                try {
                    robotName = request.get("robot").getAsString();
                } catch (Exception e) {
                    out.println(ServerResponse.error("Unsupported command").build());
                    out.flush();
                    continue;
                }


                if (!MultiServers.clientHandlerMap.containsKey(robotName)) {
                    MultiServers.clientHandlerMap.put(robotName, this);
                }
                String commandName = request.get("command").getAsString();
                JsonArray args = request.get("arguments").getAsJsonArray();

                world.setCurrentRobotByName(robotName);
                JsonObject response = handleCommand(commandName, args, robotName, world);
                MultiServers.printServerPrompt();
                world.deleteDeadBots();
                System.out.println(FormatJson.formatted(response.toString()));
                out.println(response);
            }
        } catch (SocketException e) {
            System.out.println("Client Socket has been closed " + e.getMessage());
        } catch (IOException ex) {
            System.out.println("Error with taking input " + ex.getMessage());
            throw new RuntimeException(ex);
        } finally {
            if (robotName != null) {
                MultiServers.clientHandlerMap.remove(robotName);
                world.removeRobotByName(robotName);
                System.out.println("Client disconnected");
            }
        }
    }

    /**
     * Sends a reload message to the client indicating that the reload command was successful.
     * It includes the current state of the robot in the response.
     */
    public void sendRepairMessage() {
        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(ServerResponse.RobotSimpleMessage("!<REPAIRING>", world.getCurrentRobot()));

        } catch (IOException e) {
            System.out.println("Repair message unable to send" + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a reload message to the client indicating that the robot has been reloaded.
     * It includes the current state of the robot in the response.
     */
    public void sendReloadMessage() {
        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(ServerResponse.RobotSimpleMessage("!<RELOADING>", world.getCurrentRobot()));

        } catch (IOException e) {
            System.out.println("Reload message unable to send" + e);
            throw new RuntimeException(e);
        }
    }
    public void sendSettingMineMessage() {
        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(ServerResponse.RobotSimpleMessage("!<SETTING_MINE>", world.getCurrentRobot()));

        } catch (IOException e) {
            System.out.println("Setting Mine message unable to send" + e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends a quit message to the client and closes the socket connection.
     * It also removes the robot from the client handler map.
     */
    public void sendQuit(String quitReason) {
        try {
            PrintStream out = new PrintStream(socket.getOutputStream());
            out.println(ServerResponse.simpleMessage(quitReason));
            socket.close();
            MultiServers.clientHandlerMap.remove(robotName);
        } catch (IOException e) {
            System.out.println("Quit message unable to send" + e);
            throw new RuntimeException(e);
        }
    }


}
