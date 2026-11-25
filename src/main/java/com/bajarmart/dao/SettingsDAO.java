package com.bajarmart.dao;

import com.bajarmart.model.SystemSetting;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for System Settings and Privacy Configurations.
 * 
 * @author Bajar Mart Team
 */
public class SettingsDAO {

    private static final String SELECT_BASE = 
        "SELECT s.setting_key, s.setting_value, s.setting_group, s.description, s.updated_at, s.updated_by, " +
        "COALESCE(a.full_name, 'System') AS updated_by_name " +
        "FROM system_settings s " +
        "LEFT JOIN admins a ON s.updated_by = a.id ";

    /**
     * Retrieves all system settings.
     */
    public List<SystemSetting> getAll() {
        List<SystemSetting> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY s.setting_group ASC, s.setting_key ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToSetting(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.getAll: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves all settings mapped by key for quick property lookups.
     */
    public Map<String, String> getSettingsMap() {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT setting_key, setting_value FROM system_settings";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.getSettingsMap: " + e.getMessage());
        }
        return map;
    }

    /**
     * Retrieves a single setting by key.
     */
    public SystemSetting getByKey(String key) {
        String sql = SELECT_BASE + "WHERE s.setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSetting(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.getByKey: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves string value of setting with a fallback.
     */
    public String getValue(String key, String defaultValue) {
        String sql = "SELECT setting_value FROM system_settings WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String val = rs.getString("setting_value");
                    return (val != null) ? val : defaultValue;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.getValue: " + e.getMessage());
        }
        return defaultValue;
    }

    /**
     * Updates an individual setting.
     */
    public boolean update(String key, String value, Integer updatedBy) {
        String sql = "UPDATE system_settings SET setting_value = ?, updated_by = ? WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, value);
            if (updatedBy != null && updatedBy > 0) {
                ps.setInt(2, updatedBy);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, key);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.update: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates multiple settings in batch.
     */
    public boolean updateMultiple(Map<String, String> settings, Integer updatedBy) {
        String sql = "UPDATE system_settings SET setting_value = ?, updated_by = ? WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (Map.Entry<String, String> entry : settings.entrySet()) {
                ps.setString(1, entry.getValue());
                if (updatedBy != null && updatedBy > 0) {
                    ps.setInt(2, updatedBy);
                } else {
                    ps.setNull(2, java.sql.Types.INTEGER);
                }
                ps.setString(3, entry.getKey());
                ps.addBatch();
            }

            ps.executeBatch();
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Error in SettingsDAO.updateMultiple: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if customer registration is enabled.
     */
    public boolean isCustomerRegistrationAllowed() {
        return Boolean.parseBoolean(getValue("allow_customer_registration", "true"));
    }

    private SystemSetting mapResultSetToSetting(ResultSet rs) throws SQLException {
        SystemSetting s = new SystemSetting();
        s.setKey(rs.getString("setting_key"));
        s.setValue(rs.getString("setting_value"));
        s.setGroup(rs.getString("setting_group"));
        s.setDescription(rs.getString("description"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        int uid = rs.getInt("updated_by");
        s.setUpdatedBy(rs.wasNull() ? null : uid);
        s.setUpdatedByName(rs.getString("updated_by_name"));
        return s;
    }
}
