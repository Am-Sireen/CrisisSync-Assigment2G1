package client.boundary;

import client.control.ClientConnectionControl;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * <<boundary>> Connection screen: the user types the server IP and port
 * (required so 3 different lab computers can connect - localhost is NOT hard-coded).
 */
public class LoginBoundary {

    private final ClientApp app;
    private final String initialMessage;

    private final TextField hostField = new TextField();
    private final TextField portField = new TextField("5555");
    private final Label messageLabel = new Label();

    public LoginBoundary(ClientApp app, String initialMessage) {
        this.app = app;
        this.initialMessage = initialMessage;
    }

    public Parent build() {
        Label title = new Label("Connect to CrisisSync Server");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        hostField.setPromptText("Server IP, e.g. 192.168.1.20");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Server IP:"), hostField);
        form.addRow(1, new Label("Port:"), portField);

        Button connectButton = new Button("Connect");
        connectButton.setDefaultButton(true);
        connectButton.setOnAction(e -> connect());

        if (initialMessage != null) {
            messageLabel.setText(initialMessage);
            messageLabel.setStyle("-fx-text-fill: #c62828;");
        }
        messageLabel.setWrapText(true);

        VBox root = new VBox(12, title, form, connectButton, messageLabel);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(20));
        return root;
    }

    private void connect() {
        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            showError("Please type the server IP address.");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Port must be a number.");
            return;
        }
        ClientConnectionControl connection = new ClientConnectionControl(host, port);
        try {
            connection.connect();
        } catch (Exception ex) {
            showError("Cannot connect to " + host + ":" + port + " - " + ex.getMessage());
            return;
        }
        app.showEquipment(connection);
    }

    private void showError(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #c62828;");
    }
}
