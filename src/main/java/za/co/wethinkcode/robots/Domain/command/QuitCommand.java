package za.co.wethinkcode.robots.Domain.command;

import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.Domain.world.World;
import za.co.wethinkcode.robots.Infrastructure.server.MultiServerEngine;

import java.io.IOException;

public class QuitCommand extends Command {
    private static QuitCommand instance;

    private QuitCommand() {
        super("quit");
    }

    public static synchronized QuitCommand getInstance() {
        if (instance == null) instance = new QuitCommand();
        return instance;
    }

    @Override
    public JsonObject execute(World world) {
        return new JsonObject();
    }

    public void quit(MultiServerEngine server) {
        System.out.println("Shutting down server...");
        server.broadcastMessage("quit");
        try {
            server.shutdown();
        } catch (IOException e) {
            System.out.println("Error shutting down: " + e.getMessage());
        }
    }

}
