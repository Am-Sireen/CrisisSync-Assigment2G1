package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.UpdateEquipmentRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <<control>> Data Access Object for the Equipment table (JDBC + PreparedStatement only).
 *
 * Race Condition prevention = Optimistic Locking (option A of the assignment):
 * the UPDATE is ONE atomic statement that checks the version the client saw.
 * MySQL executes concurrent UPDATEs on the same row one after the other (row lock),
 * so only the first one still matches "version = ?"; every other one updates 0 rows -> Conflict.
 */
public class EquipmentDAO {

    public static final String SELECT_ALL_SQL =
            "SELECT equipment_id, equipment_type, status, current_station_id, engine_hours, "
                    + "last_status_update, version FROM Equipment ORDER BY equipment_id";

    private static final String SELECT_BY_ID_SQL =
            "SELECT equipment_id, equipment_type, status, current_station_id, engine_hours, "
                    + "last_status_update, version FROM Equipment WHERE equipment_id = ?";

    /** Base atomic update: succeeds only if nobody changed the row since the client read it. */
    public static final String UPDATE_SQL =
            "UPDATE Equipment SET status = ?, current_station_id = ?, "
                    + "last_status_update = NOW(), version = version + 1 "
                    + "WHERE equipment_id = ? AND version = ?";

    /** Reserving additionally requires the item to still be 'Available' (as in the assignment). */
    public static final String RESERVE_SQL = UPDATE_SQL + " AND status = 'Available'";

    private final DBConnection db;

    public EquipmentDAO(DBConnection db) {
        this.db = db;
    }

    public List<Equipment> findAll() throws SQLException {
        List<Equipment> items = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        }
        return items;
    }

    public Optional<Equipment> findById(int equipmentId) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Atomic optimistic-locking update.
     * @return the updated row if executeUpdate() == 1 (this client won the lock),
     *         or empty if executeUpdate() == 0 (another client updated it first -> Conflict).
     */
    public Optional<Equipment> updateWithVersion(UpdateEquipmentRequest req) throws SQLException {
        String sql = req.newStatus() == EquipmentStatus.RESERVED ? RESERVE_SQL : UPDATE_SQL;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.newStatus().dbValue());
            ps.setInt(2, req.newStationId());
            ps.setInt(3, req.equipmentId());
            ps.setInt(4, req.expectedVersion());
            int updated = ps.executeUpdate();
            if (updated == 1) {
                return findById(req.equipmentId());
            }
            return Optional.empty();
        }
    }

    private Equipment mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("last_status_update");
        return new Equipment(
                rs.getInt("equipment_id"),
                rs.getString("equipment_type"),
                EquipmentStatus.fromDb(rs.getString("status")),
                rs.getInt("current_station_id"),
                rs.getInt("engine_hours"),
                ts == null ? null : ts.toLocalDateTime(),
                rs.getInt("version")
        );
    }
}
