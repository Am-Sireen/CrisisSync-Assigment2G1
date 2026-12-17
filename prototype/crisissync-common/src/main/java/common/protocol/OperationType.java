package common.protocol;

/**
 * Protocol actions exchanged over OCSF (carried inside MessageEnvelope).
 */
public enum OperationType {
    /** Client -> Server: load all Equipment rows (READ). */
    GET_ALL_EQUIPMENT,
    /** Client -> Server: update status + station of one item (WRITE, optimistic locking). */
    UPDATE_EQUIPMENT,
    /** Server -> all clients (push / broadcast): an item changed in MySQL. */
    EQUIPMENT_UPDATED
}
