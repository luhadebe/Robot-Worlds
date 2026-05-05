package za.co.wethinkcode.robots.Domain.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.world.World;

import java.sql.SQLException;

public class RestoreCommand extends Command {
    private static RestoreCommand instance;
    private final WorldDb db;

    public RestoreCommand(String dbUrl) {
        super("restore");
        db = new WorldDb(dbUrl);
    }

    public static synchronized RestoreCommand getInstance(String dbUrl) {
        if (instance == null) {
            instance = new RestoreCommand(dbUrl);
        }
        return instance;
    }

    @Override
    public JsonObject execute(World world) throws JsonProcessingException {
        return null; // not used for server input
    }

    public void restore(World world, String name) throws SQLException {
        try {
            db.connect();
            db.restoreWorldByName(name, world);
            System.out.println("Restored world: " + name);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (NullPointerException e) {
            System.out.printf("World with name '%s' not found.", name);
        } finally {
            db.disconnect();
        }
    }
}

