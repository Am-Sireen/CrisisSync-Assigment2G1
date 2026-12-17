package client.boundary;

import javafx.application.Application;

/**
 * Plain main class for the runnable jar (G16_Prototype_Client.jar).
 */
public final class ClientLauncher {

    private ClientLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(ClientApp.class, args);
    }
}
