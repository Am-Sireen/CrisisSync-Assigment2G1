package server.control;

import common.entity.Equipment;
import common.protocol.OperationType;
import common.protocol.UpdateEquipmentRequest;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.server.EnhancedServer;
import ocsf.server.ConnectionToClient;
import server.dao.EquipmentDAO;

import java.net.InetAddress;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <<control>> CrisisSync OCSF server (EnhancedServer -> AbstractServer).
 * - READ: GET_ALL_EQUIPMENT -> SELECT through the DAO.
 * - WRITE: UPDATE_EQUIPMENT -> atomic optimistic-locking UPDATE; winner -> sendToAllClients (live sync),
 *   loser -> CONFLICT response.
 * Every request is written to the Audit & Concurrency log of the server monitor.
 */
public class CrisisSyncServer extends EnhancedServer {

    public static final int DEFAULT_PORT = 5555;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final EquipmentDAO equipmentDAO;
    private final ServerEventListener listener;
    /** clientId -> "ip (host)" captured on connect (the socket is gone after disconnect). */
    private final Map<String, String> clientLabels = new ConcurrentHashMap<>();

    public CrisisSyncServer(int port, EquipmentDAO equipmentDAO, ServerEventListener listener) {
        super(port);
        this.equipmentDAO = equipmentDAO;
        this.listener = listener;
        registerHandler(OperationType.GET_ALL_EQUIPMENT, this::handleGetAllEquipment);
        registerHandler(OperationType.UPDATE_EQUIPMENT, this::handleUpdateEquipment);
    }

    // ------------------------------------------------------------------ READ
    private MessageEnvelope handleGetAllEquipment(MessageEnvelope request, ConnectionToClient client) throws Exception {
        List<Equipment> items = equipmentDAO.findAll();
        log("[READ]     " + label(client) + " -> " + EquipmentDAO.SELECT_ALL_SQL
                + "  (" + items.size() + " rows)");
        return MessageEnvelope.ok(request, MessageEnvelope.serializableList(items));
    }

    // ----------------------------------------------------------------- WRITE
    private MessageEnvelope handleUpdateEquipment(MessageEnvelope request, ConnectionToClient client) throws Exception {
        UpdateEquipmentRequest req = request.payloadAs(UpdateEquipmentRequest.class);
        log("[REQUEST]  " + label(client) + " wants item " + req.equipmentId()
                + " -> " + req.newStatus() + " @ station " + req.newStationId()
                + " (seen version " + req.expectedVersion() + ")");

        Optional<Equipment> updated = equipmentDAO.updateWithVersion(req);

        if (updated.isEmpty()) {
            log("[CONFLICT] " + label(client) + " BLOCKED on item " + req.equipmentId()
                    + ": executeUpdate() = 0 (already changed by another client / not Available)");
            return MessageEnvelope.conflict(request,
                    "Conflict: item " + req.equipmentId()
                            + " was already updated by another dispatcher. Your screen is refreshed with the saved state.");
        }

        Equipment saved = updated.get();
        log("[WINNER]   " + label(client) + " got the lock on item " + saved.equipmentId()
                + ": UPDATE ok, " + saved.status() + " @ station " + saved.currentStationId()
                + " (version " + req.expectedVersion() + " -> " + saved.version() + ")");

        // Live sync: push the saved row to ALL connected clients (OCSF broadcast)
        sendToAllClients(MessageEnvelope.push(OperationType.EQUIPMENT_UPDATED, saved));
        log("[BROADCAST] sendToAllClients: item " + saved.equipmentId() + " -> "
                + getSessionManager().getConnectedCount() + " client(s)");

        return MessageEnvelope.ok(request, saved);
    }

    // ------------------------------------------------------ connect / disconnect
    @Override
    protected void onClientConnected(String clientId, ConnectionToClient client) {
        InetAddress address = client.getInetAddress();
        String ip = address == null ? "?" : address.getHostAddress();
        String host = address == null ? "?" : address.getHostName();
        clientLabels.put(clientId, clientId + " " + ip + " (" + host + ")");
        listener.clientConnected(clientId, ip, host);
        log("[CONNECT]  " + clientId + " from " + ip + " (" + host + ")");
    }

    @Override
    protected void onClientDisconnected(String clientId, ConnectionToClient client, String reason) {
        listener.clientDisconnected(clientId, reason);
        log("[DISCONNECT] " + clientLabels.getOrDefault(clientId, clientId) + " - " + reason);
    }

    @Override
    protected void serverStarted() {
        log("[SERVER]   Listening on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        log("[SERVER]   Stopped listening");
    }

    private String label(ConnectionToClient client) {
        String id = getSessionManager().getClientId(client);
        return clientLabels.getOrDefault(id, id);
    }

    private void log(String line) {
        listener.log(LocalTime.now().format(TIME) + "  " + line);
    }
}
