package server.control;

/**
 * Callbacks from the server control layer to the server monitor boundary (JavaFX).
 * Called from OCSF network threads: the boundary must switch to the FX thread.
 */
public interface ServerEventListener {

    void clientConnected(String clientId, String ipAddress, String hostName);

    void clientDisconnected(String clientId, String reason);

    void log(String line);
}
