package common.protocol;

import common.entity.EquipmentStatus;

import java.io.Serializable;

/**
 * Request payload for UPDATE_EQUIPMENT.
 * expectedVersion = the version the client saw in its table (optimistic locking).
 */
public record UpdateEquipmentRequest(
        int equipmentId,
        EquipmentStatus newStatus,
        int newStationId,
        int expectedVersion
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
