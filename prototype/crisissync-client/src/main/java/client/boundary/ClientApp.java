package client.boundary;

import client.control.ClientConnectionControl;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * <<boundary>> JavaFX entry point of the client: login screen -> equipment screen.
 */
public class ClientApp extends Application {

    private Stage stage;
    private ClientConnectionControl connection;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showLogin(null);
        stage.show();
    }

    /** Shows the IP/port screen (optionally with a message, e.g. after a disconnect). */
    void showLogin(String message) {
        LoginBoundary login = new LoginBoundary(this, message);
        stage.setTitle("CrisisSync Client - Connect");
        stage.setScene(new Scene(login.build(), 420, 260));
    }

    /** Called by LoginBoundary after a successful connection. */
    void showEquipment(ClientConnectionControl connection) {
        this.connection = connection;
        EquipmentBoundary screen = new EquipmentBoundary(this, connection);
        stage.setTitle("CrisisSync Client - Equipment (" + connection.getHost() + ":" + connection.getPort() + ")");
        stage.setScene(new Scene(screen.build(), 1000, 560));
        screen.reload();
    }

    @Override
    public void stop() {
        if (connection != null) {
            connection.disconnect();
        }
    }
}
