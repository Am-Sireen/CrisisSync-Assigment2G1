package client.boundary;

import client.control.ClientConnectionControl;
import common.entity.Equipment;
import common.entity.EquipmentStatus;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * <<boundary>> Main client screen:
 * - TableView with all Equipment rows (kept live by server broadcasts, no Refresh needed),
 * - update form: closed status list (ComboBox) + new station id,
 * - green confirmation on success, Conflict alert when the server rejects (Race Condition).
 */
public class EquipmentBoundary {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ClientApp app;
    private final ClientConnectionControl connection;

    private final ObservableList<Equipment> rows = FXCollections.observableArrayList();
    private final TableView<Equipment> table = new TableView<>(rows);
    private final ComboBox<EquipmentStatus> statusBox =
            new ComboBox<>(FXCollections.observableArrayList(EquipmentStatus.values()));
    private final TextField stationField = new TextField();
    private final Button updateButton = new Button("Update");
    private final Label messageLabel = new Label();

    public EquipmentBoundary(ClientApp app, ClientConnectionControl connection) {
        this.app = app;
        this.connection = connection;
    }

    public Parent build() {
        table.getColumns().add(column("ID", Equipment::equipmentId));
        table.getColumns().add(column("Type", Equipment::equipmentType));
        table.getColumns().add(column("Status", Equipment::status));
        table.getColumns().add(column("Station", Equipment::currentStationId));
        table.getColumns().add(column("Engine Hours", Equipment::engineHours));
        table.getColumns().add(column("Last Update", e -> format(e.lastStatusUpdate())));
        table.getColumns().add(column("Version", Equipment::version));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> fillForm(selected));

        statusBox.setPromptText("New status");
        stationField.setPromptText("New station id");
        stationField.setPrefColumnCount(8);
        updateButton.setDefaultButton(true);
        updateButton.setOnAction(e -> update());

        Button reloadButton = new Button("Reload");
        reloadButton.setOnAction(e -> reload());
        Button disconnectButton = new Button("Disconnect");
        disconnectButton.setOnAction(e -> connection.disconnect());

        HBox form = new HBox(8,
                new Label("Selected item ->  Status:"), statusBox,
                new Label("Station:"), stationField,
                updateButton, reloadButton, disconnectButton);
        form.setAlignment(Pos.CENTER_LEFT);

        messageLabel.setWrapText(true);
        messageLabel.setStyle("-fx-font-weight: bold;");

        BorderPane root = new BorderPane(table);
        root.setBottom(new VBox(8, form, messageLabel));
        BorderPane.setMargin(root.getBottom(), new Insets(10, 0, 0, 0));
        root.setPadding(new Insets(10));

        // Live sync: every successful update on the server is broadcast to this screen
        connection.onEquipmentUpdated(item -> Platform.runLater(() -> replaceRow(item)));
        connection.setOnDisconnected(reason -> Platform.runLater(() -> app.showLogin("Disconnected: " + reason)));
        return root;
    }

    /** READ: loads all rows from the server. */
    public void reload() {
        connection.loadEquipment().whenComplete((list, error) -> Platform.runLater(() -> {
            if (error != null) {
                showError("Load failed: " + rootMessage(error));
                return;
            }
            Integer selectedId = selectedId();
            rows.setAll(list);
            reselect(selectedId);
        }));
    }

    /** WRITE: sends status + station + the version this client saw. */
    private void update() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select an equipment row first.");
            return;
        }
        EquipmentStatus newStatus = statusBox.getValue();
        if (newStatus == null) {
            showError("Choose a status.");
            return;
        }
        int station;
        try {
            station = Integer.parseInt(stationField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Station id must be a number.");
            return;
        }

        updateButton.setDisable(true);
        connection.updateEquipment(selected.equipmentId(), newStatus, station, selected.version())
                .whenComplete((resp, error) -> Platform.runLater(() -> {
                    updateButton.setDisable(false);
                    if (error != null) {
                        showError("Update failed: " + rootMessage(error));
                    } else {
                        handleUpdateResponse(resp);
                    }
                }));
    }

    private void handleUpdateResponse(MessageEnvelope resp) {
        if (resp.isOk()) {
            Equipment saved = resp.payloadAs(Equipment.class);
            replaceRow(saved);
            messageLabel.setText("Saved: item " + saved.equipmentId() + " is now " + saved.status()
                    + " at station " + saved.currentStationId() + " (version " + saved.version() + ")");
            messageLabel.setStyle("-fx-text-fill: #1b7f2a; -fx-font-weight: bold;");
        } else if (resp.getStatus() == ResponseStatus.CONFLICT) {
            showError("CONFLICT - your update was rejected.");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Conflict");
            alert.setHeaderText("Race Condition: another dispatcher was faster");
            alert.setContentText(resp.getErrorMessage());
            alert.show();
            reload();
        } else {
            showError(resp.getStatus() + ": " + resp.getErrorMessage());
        }
    }

    private void replaceRow(Equipment item) {
        Integer selectedId = selectedId();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).equipmentId() == item.equipmentId()) {
                rows.set(i, item);
                reselect(selectedId);
                return;
            }
        }
        rows.add(item);
        reselect(selectedId);
    }

    private void fillForm(Equipment selected) {
        if (selected != null) {
            statusBox.setValue(selected.status());
            stationField.setText(String.valueOf(selected.currentStationId()));
        }
    }

    private Integer selectedId() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        return selected == null ? null : selected.equipmentId();
    }

    private void reselect(Integer id) {
        if (id == null) {
            return;
        }
        for (Equipment e : rows) {
            if (e.equipmentId() == id) {
                table.getSelectionModel().select(e);
                return;
            }
        }
    }

    private void showError(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
    }

    private static String format(LocalDateTime time) {
        return time == null ? "" : time.format(TIME);
    }

    private static String rootMessage(Throwable error) {
        Throwable t = error;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    private static <T> TableColumn<Equipment, T> column(String title, Function<Equipment, T> getter) {
        TableColumn<Equipment, T> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleObjectProperty<>(getter.apply(c.getValue())));
        return col;
    }
}
