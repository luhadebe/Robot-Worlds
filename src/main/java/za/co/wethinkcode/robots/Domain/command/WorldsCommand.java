package za.co.wethinkcode.robots.Domain.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.world.World;

import java.sql.SQLException;

/**
 * Prints all worlds that are stored in the database (name, size and number of obstacles)
 */
public class WorldsCommand extends Command {
    private static WorldsCommand instance;
    private final WorldDb db;

    public WorldsCommand(String dbUrl) {
        super("Worlds");
        db = new WorldDb(dbUrl);
    }

    public static synchronized WorldsCommand getInstance(String dbUrl) {
        if (instance == null) {
            instance = new WorldsCommand(dbUrl);
        }
        return instance;
    }

    @Override
    public JsonObject execute(World world) throws JsonProcessingException {
        return null;
    }

    public void worlds() throws SQLException {
        db.connect();
        System.out.println("Worlds from the Database:\n");
        System.out.println(db.getWorlds());
        db.disconnect();

    }

}
