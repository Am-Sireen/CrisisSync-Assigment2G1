package common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <<entity>> One row of the Equipment table, sent between server and clients.
 * 'version' is the optimistic-locking counter used to prevent the Race Condition.
 */
public record Equipment(
        int equipmentId,
        String equipmentType,
        EquipmentStatus status,
        int currentStationId,
        int engineHours,
        LocalDateTime lastStatusUpdate,
        int version
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
