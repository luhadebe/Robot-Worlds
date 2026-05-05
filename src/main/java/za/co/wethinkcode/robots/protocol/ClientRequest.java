package za.co.wethinkcode.robots.protocol;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * This class formats a request to a JSON object to create a request
 * to send to a server
 */
public class ClientRequest {
    /**
     * creates a request in JSON format
     *
     * @param robotName - name of robot sending the command
     * @param command   - command name
     * @param arguments - values of a command or request
     * @return Json object response
     */
    public static JsonObject request(String robotName, String command, String[] arguments) {
        JsonObject jsonRequest = new JsonObject();
        JsonArray array = new JsonArray();
        for (String element : arguments) {
            array.add(element);
        }
        jsonRequest.addProperty("robot", robotName);
        jsonRequest.addProperty("command", command);
        jsonRequest.add("arguments", array);

        return jsonRequest;

    }
}
