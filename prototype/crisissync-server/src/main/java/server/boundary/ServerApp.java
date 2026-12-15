package server.boundary;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * <<boundary>> JavaFX entry point of the server (Server Monitor).
 */
public class ServerApp extends Application {

    private ServerMonitorBoundary monitor;

    @Override
    public void start(Stage stage) {
        monitor = new ServerMonitorBoundary();
        stage.setTitle("CrisisSync Server Monitor - G16");
        stage.setScene(new Scene(monitor.build(), 1050, 650));
        stage.show();
    }

    @Override
    public void stop() {
        if (monitor != null) {
            monitor.stopServer();
        }
    }
}
