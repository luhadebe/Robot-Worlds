package za.co.wethinkcode.robots.Infrastructure.server;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

/**
 * RobotWorldJsonClient is a JSON-based client implementation for communicating
 * with the Robot Worlds server. It handles opening and closing connections,
 * sending requests, and processing JSON responses.
 *
 * <p>This class is designed to be used for integration testing or client-server
 * communication in the Robot Worlds project.</p>
 */
public class RobotWorldJsonClient implements RobotWorldClient {
    /** JSON object mapper used for parsing and generating JSON data. */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** The client socket used to connect to the server. */
    private Socket socket;

    /** Output stream to send data to the server. */
    private PrintStream out;

    /** Input stream to read responses from the server. */
    private BufferedReader in;

    /**
     * Connects the client to a Robot Worlds server using the given
     * IP address and port number.
     *
     * @param ipAddress the IP address of the server
     * @param port      the port number of the server
     * @throws RuntimeException if an error occurs during connection
     */
    @Override
    public void connect(String ipAddress, int port) {
        try {
            Thread.sleep(500); // Small delay to ensure server readiness
            socket = new Socket(ipAddress, port);
            out = new PrintStream(socket.getOutputStream());
            in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream()));
        } catch (IOException e) {
            throw new RuntimeException("Error connecting to Robot Worlds server.", e);
        } catch (InterruptedException e) {
            // Interrupted during sleep, ignored
        }
    }

    /**
     * Checks if the client is currently connected to the server.
     *
     * @return {@code true} if connected, {@code false} otherwise
     */
    @Override
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Disconnects the client from the server by closing all open resources.
     *
     * @throws RuntimeException if an error occurs during disconnection
     */
    @Override
    public void disconnect() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            throw new RuntimeException("Error disconnecting from Robot Worlds server.", e);
        }
    }

    /**
     * Sends a JSON-formatted request string to the server and returns the parsed response.
     *
     * @param requestJsonString the request in JSON string format
     * @return the server response as a {@link JsonNode}
     * @throws RuntimeException if the response cannot be read or parsed
     */
    @Override
    public JsonNode sendRequest(String requestJsonString) {
        try {
            out.println(requestJsonString);
            out.flush();

            String response = in.readLine();

            if (response == null) {
                // Server closed connection or robot not found
                return OBJECT_MAPPER.readTree("{\"result\":\"ERROR\",\"data\":{\"message\":\"Robot does not exist\"}}");
            }

            if (response.trim().isEmpty()) {
                // Server returned an empty response
                return OBJECT_MAPPER.readTree("{\"result\":\"ERROR\",\"data\":{\"message\":\"Empty response from server\"}}");
            }

            return OBJECT_MAPPER.readTree(response);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error parsing server response as JSON: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("Error reading server response: " + e.getMessage(), e);
        }
    }

    /**
     * Sends a request string to the server and returns the raw string response.
     *
     * @param requestString the request in plain string format
     * @return the server response as a raw string
     * @throws RuntimeException if the response cannot be read
     */
    @Override
    public String sendRequestAsString(String requestString) {
        try {
            out.println(requestString);
            out.flush();

            String response = in.readLine();

            if (response == null) {
                return "{\"result\":\"ERROR\",\"data\":{\"message\":\"Robot does not exist\"}}";
            }

            return response;

        } catch (IOException e) {
            throw new RuntimeException("Error reading server response: " + e.getMessage(), e);
        }
    }
}
