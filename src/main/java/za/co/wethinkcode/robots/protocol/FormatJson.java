package za.co.wethinkcode.robots.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.JsonObject;

public class FormatJson {

    public static String formatted(String unformattedJson) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        Object jsonObject = mapper.readValue(unformattedJson, Object.class);
        return "\n\n" + mapper.writeValueAsString(jsonObject) + "\n";
    }

    public static String formatted(JsonObject json) throws JsonProcessingException {
        String unformattedJson = json.toString();
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        Object jsonObject = mapper.readValue(unformattedJson, Object.class);
        return "\n\n" + mapper.writeValueAsString(jsonObject) + "\n";
    }
}
