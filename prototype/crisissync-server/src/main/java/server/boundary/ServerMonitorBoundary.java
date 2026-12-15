package server.boundary;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import server.control.CrisisSyncServer;
import server.control.ServerEventListener;
import server.dao.DBConnection;
import server.dao.EquipmentDAO;

import java.sql.Connection;

/**
 * <<boundary>> Server Monitor UI (one central instance):
 * - start/stop the OCSF server (port + MySQL credentials typed here, never hard-coded),
 * - live table of connected clients (IP, host name, CONNECTED / DISCONNECTED),
 * - Audit & Concurrency log (READ / WRITE / WINNER / CONFLICT / BROADCAST).
 */
public class ServerMonitorBoundary implements ServerEventListener {

    /** One row of the connected-clients table. */
    public static final class ClientRow {
        final String clientId;
        final String ip;
        final String host;
        final SimpleStringProperty status = new SimpleStringProperty("CONNECTED");

        ClientRow(String clientId, String ip, String host) {
            this.clientId = clientId;
            this.ip = ip;
            this.host = host;
        }
    }

    private final ObservableList<ClientRow> clients = FXCollections.observableArrayList();
    private final TextArea logArea = new TextArea();
    private final TextField portField = new TextField(String.valueOf(CrisisSyncServer.DEFAULT_PORT));
    private final TextField dbHostField = new TextField(DBConnection.DEFAULT_HOST);
    private final TextField dbUserField = new TextField("root");
    private final PasswordField dbPasswordField = new PasswordField();
    private final Button startButton = new Button("Start Server");
    private final Button stopButton = new Button("Stop Server");
    private final Label statusLabel = new Label("Server stopped");

    private CrisisSyncServer server;

    public Parent build() {
        dbPasswordField.setPromptText("MySQL password");
        portField.setPrefColumnCount(5);
        dbHostField.setPrefColumnCount(9);
        dbUserField.setPrefColumnCount(6);
        stopButton.setDisable(true);
        startButton.setOnAction(e -> startServer());
        stopButton.setOnAction(e -> stopServer());

        HBox top = new HBox(8,
                new Label("Port:"), portField,
                new Label("MySQL host:"), dbHostField,
                new Label("User:"), dbUserField,
                new Label("Password:"), dbPasswordField,
                startButton, stopButton);
        top.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setStyle("-fx-font-weight: bold;");

        TableView<ClientRow> table = new TableView<>(clients);
        table.getColumns().add(column("Client", r -> r.clientId));
        table.getColumns().add(column("IP Address", r -> r.ip));
        table.getColumns().add(column("Host Name", r -> r.host));
        TableColumn<ClientRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> c.getValue().status);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle(empty || item == null ? ""
                        : "CONNECTED".equals(item) ? "-fx-text-fill: #1b7f2a; -fx-font-weight: bold;"
                        : "-fx-text-fill: #c62828; -fx-font-weight: bold;");
            }
        });
        statusCol.setPrefWidth(140);
        table.getColumns().add(statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(170);

        logArea.setEditable(false);
        logArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        VBox.setVgrow(logArea, Priority.ALWAYS);

        VBox center = new VBox(6,
                new Label("Connected clients"), table,
                new Label("Audit & Concurrency log"), logArea);
        center.setPadding(new Insets(8, 0, 0, 0));

        BorderPane root = new BorderPane(center);
        root.setTop(new VBox(6, top, statusLabel));
        root.setPadding(new Insets(10));
        return root;
    }

    private static TableColumn<ClientRow, String> column(String title,
                                                         java.util.function.Function<ClientRow, String> getter) {
        TableColumn<ClientRow, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        return col;
    }

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setText("Invalid port");
            return;
        }
        DBConnection db = new DBConnection(dbHostField.getText().trim(),
                dbUserField.getText().trim(), dbPasswordField.getText());
        try (Connection ignored = db.getConnection()) {
            log("[DB]       Connected to MySQL: " + db.getUrl());
        } catch (Exception ex) {
            statusLabel.setText("MySQL connection failed: " + ex.getMessage());
            log("[DB]       ERROR: " + ex.getMessage());
            return;
        }
        server = new CrisisSyncServer(port, new EquipmentDAO(db), this);
        try {
            server.listen();
            statusLabel.setText("Server running on port " + port);
            startButton.setDisable(true);
            stopButton.setDisable(false);
        } catch (Exception ex) {
            statusLabel.setText("Cannot listen on port " + port + ": " + ex.getMessage());
            server = null;
        }
    }

    public void stopServer() {
        if (server == null) {
            return;
        }
        try {
            server.close();
        } catch (Exception ignored) {
        }
        server = null;
        statusLabel.setText("Server stopped");
        startButton.setDisable(false);
        stopButton.setDisable(true);
    }

    // ------------------------------------------------ ServerEventListener (network threads)
    @Override
    public void clientConnected(String clientId, String ipAddress, String hostName) {
        Platform.runLater(() -> clients.add(new ClientRow(clientId, ipAddress, hostName)));
    }

    @Override
    public void clientDisconnected(String clientId, String reason) {
        Platform.runLater(() -> {
            for (ClientRow row : clients) {
                if (row.clientId.equals(clientId)) {
                    row.status.set("DISCONNECTED");
                }
            }
        });
    }

    @Override
    public void log(String line) {
        System.out.println(line);
        Platform.runLater(() -> logArea.appendText(line + System.lineSeparator()));
    }
}
