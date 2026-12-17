package common.entity;

/**
 * Closed list of equipment statuses (matches the 'status' column values in MySQL).
 */
public enum EquipmentStatus {
    AVAILABLE("Available"),
    RESERVED("Reserved"),
    OUT_OF_SERVICE("OutOfService");

    private final String dbValue;

    EquipmentStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** The exact text stored in the Equipment.status column. */
    public String dbValue() {
        return dbValue;
    }

    public static EquipmentStatus fromDb(String value) {
        for (EquipmentStatus s : values()) {
            if (s.dbValue.equalsIgnoreCase(value)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown equipment status: " + value);
    }

    @Override
    public String toString() {
        return dbValue;
    }
}
