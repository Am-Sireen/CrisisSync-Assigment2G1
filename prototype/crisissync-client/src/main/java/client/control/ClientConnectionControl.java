package client.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.OperationType;
import common.protocol.UpdateEquipmentRequest;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * <<control>> Client-side OCSF connection (EnhancedClient -> AbstractClient).
 * The JavaFX boundary calls only these methods; this class never touches MySQL.
 * Server IP and port come from the login screen (no hard-coded localhost).
 */
public class ClientConnectionControl extends EnhancedClient {

    public ClientConnectionControl(String host, int port) {
        super(host, port);
    }

    /** READ: asks the server for all Equipment rows. */
    @SuppressWarnings("unchecked")
    public CompletableFuture<List<Equipment>> loadEquipment() {
        return sendRequest(OperationType.GET_ALL_EQUIPMENT, null)
                .thenApply(resp -> {
                    if (!resp.isOk()) {
                        throw new IllegalStateException(resp.getErrorMessage());
                    }
                    return (List<Equipment>) resp.payloadAs(ArrayList.class);
                });
    }

    /** WRITE: sends the version the user saw; the server answers OK or CONFLICT. */
    public CompletableFuture<MessageEnvelope> updateEquipment(int equipmentId, EquipmentStatus newStatus,
                                                              int newStationId, int expectedVersion) {
        return sendRequest(OperationType.UPDATE_EQUIPMENT,
                new UpdateEquipmentRequest(equipmentId, newStatus, newStationId, expectedVersion));
    }

    /** Live sync: called for every EQUIPMENT_UPDATED broadcast from the server. */
    public void onEquipmentUpdated(Consumer<Equipment> listener) {
        onPush(OperationType.EQUIPMENT_UPDATED, env -> listener.accept(env.payloadAs(Equipment.class)));
    }
}
