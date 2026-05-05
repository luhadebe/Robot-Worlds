package za.co.wethinkcode.robots.Domain.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;
import net.lemnik.eodsql.EoDException;
import za.co.wethinkcode.robots.DataBaseLayer.WorldDb;
import za.co.wethinkcode.robots.Domain.world.World;

import java.sql.SQLException;

public class SaveCommand extends Command {

    private static SaveCommand instance;
    protected WorldDb myWorldDb;

    public SaveCommand(String dbUrl) {
        super("save");
        myWorldDb = new WorldDb(dbUrl);
    }

    public static synchronized SaveCommand getInstance(String dbUrl) {
        if (instance == null) {
            instance = new SaveCommand(dbUrl);
        }
        return instance;
    }

    @Override
    public JsonObject execute(World world) throws JsonProcessingException {
        return null;
    }

    public void save(World world, String name) throws SQLException {
        try {
            myWorldDb.connect();
            myWorldDb.saveWorldByName(world, name);
            System.out.println("Successfully saved world: " + name + "...");
            myWorldDb.disconnect();
        } catch (SQLException e) {
            System.out.println("Failed " + e.getMessage());
        } catch (EoDException e) {
            System.out.printf("Could Not Save World... : '%s' already Exists!", name);
        }

    }

}
