package com.bajarmart.dao;

import com.bajarmart.model.AuditLog;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for writing and querying Audit Logs.
 * 
 * @author Bajar Mart Team
 */
public class AuditLogDAO {

    private static final String BASE_SELECT = 
        "SELECT l.id, l.admin_id, l.action_type, l.target_table, l.record_id, l.details, l.created_at, " +
        "COALESCE(a.full_name, 'System Administrator') AS admin_name " +
        "FROM audit_logs l " +
        "LEFT JOIN admins a ON l.admin_id = a.id ";

    /**
     * Records a new audit log entry into the database.
     * 
     * @param adminId ID of performing admin (or null for system actions)
     * @param actionType action name (INSERT, UPDATE, DELETE, LOGIN)
     * @param targetTable affected table name (e.g. products, categories)
     * @param recordId target record ID
     * @param details description or JSON representation of modification
     * @return true if successfully inserted, false otherwise
     */
    public boolean logAction(Integer adminId, String actionType, String targetTable, int recordId, String details) {
        String sql = "INSERT INTO audit_logs (admin_id, action_type, target_table, record_id, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (adminId != null && adminId > 0) {
                ps.setInt(1, adminId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }

            ps.setString(2, (actionType != null) ? actionType.trim().toUpperCase() : "UNKNOWN");
            ps.setString(3, (targetTable != null) ? targetTable.trim().toLowerCase() : "general");
            ps.setInt(4, recordId);
            ps.setString(5, (details != null && !details.trim().isEmpty()) ? details.trim() : "No additional details provided");

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in AuditLogDAO.logAction: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all audit logs ordered by created_at DESC.
     * 
     * @return List of AuditLog objects
     */
    public List<AuditLog> getAll() {
        List<AuditLog> logs = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY l.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                logs.add(mapResultSetToAuditLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in AuditLogDAO.getAll: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Filters audit logs dynamically based on criteria.
     */
    public List<AuditLog> filterLogs(String actionType, String targetTable, String startDate, String endDate) {
        List<AuditLog> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (actionType != null && !actionType.trim().isEmpty() && !"ALL".equalsIgnoreCase(actionType.trim())) {
            sql.append("AND l.action_type = ? ");
            params.add(actionType.trim().toUpperCase());
        }

        if (targetTable != null && !targetTable.trim().isEmpty() && !"ALL".equalsIgnoreCase(targetTable.trim())) {
            sql.append("AND l.target_table = ? ");
            params.add(targetTable.trim().toLowerCase());
        }

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND l.created_at >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND l.created_at <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        sql.append("ORDER BY l.created_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in AuditLogDAO.filterLogs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Count total audit logs.
     */
    public int getTotalLogsCount() {
        return getCountByQuery("SELECT COUNT(*) FROM audit_logs");
    }

    /**
     * Count INSERT action logs.
     */
    public int getInsertCount() {
        return getCountByQuery("SELECT COUNT(*) FROM audit_logs WHERE action_type = 'INSERT'");
    }

    /**
     * Count UPDATE action logs.
     */
    public int getUpdateCount() {
        return getCountByQuery("SELECT COUNT(*) FROM audit_logs WHERE action_type = 'UPDATE'");
    }

    /**
     * Count DELETE action logs.
     */
    public int getDeleteCount() {
        return getCountByQuery("SELECT COUNT(*) FROM audit_logs WHERE action_type = 'DELETE'");
    }

    private int getCountByQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in AuditLogDAO.getCountByQuery: " + e.getMessage());
        }
        return 0;
    }

    private AuditLog mapResultSetToAuditLog(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getInt("id"));

        int adminId = rs.getInt("admin_id");
        log.setAdminId(rs.wasNull() ? null : adminId);
        log.setAdminName(rs.getString("admin_name"));

        log.setActionType(rs.getString("action_type"));
        log.setTargetTable(rs.getString("target_table"));
        log.setRecordId(rs.getInt("record_id"));
        log.setDetails(rs.getString("details"));
        log.setCreatedAt(rs.getTimestamp("created_at"));

        return log;
    }
}
