package server.boundary;

import javafx.application.Application;

/**
 * Plain main class for the runnable jar (G16_Prototype_Server.jar).
 */
public final class ServerLauncher {

    private ServerLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(ServerApp.class, args);
    }
}
