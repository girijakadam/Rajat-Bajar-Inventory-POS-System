package com.bajarmart.dao;

import com.bajarmart.model.Admin;
import com.bajarmart.model.Role;
import com.bajarmart.util.DBConnection;
import com.bajarmart.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing database operations relating to Super Admin and Cashier accounts.
 * Features automatic fallback for legacy database schemas, robust error capturing, and demo account seeding.
 * 
 * @author Bajar Mart Team
 */
public class AdminDAO {

    private String lastErrorMessage = null;

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public void clearLastError() {
        this.lastErrorMessage = null;
    }

    private static final String SELECT_BASE = 
        "SELECT id, username, password_hash, full_name, email, phone, role, status, created_at, last_login " +
        "FROM admins ";

    /**
     * Gets the total count of staff accounts in the system.
     */
    public int getAdminCount() {
        lastErrorMessage = null;
        String sql = "SELECT COUNT(*) FROM admins";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            lastErrorMessage = e.getMessage();
            System.err.println("SQL Error in AdminDAO.getAdminCount: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets total count of users matching a role (SUPER_ADMIN or CASHIER).
     */
    public int countByRole(String role) {
        if (role == null) return 0;
        String normalizedRole = role.trim().toUpperCase();
        
        String sql;
        if ("CASHIER".equals(normalizedRole) || "ADMIN".equals(normalizedRole)) {
            sql = "SELECT COUNT(*) FROM admins WHERE role IN ('CASHIER', 'ADMIN')";
        } else {
            sql = "SELECT COUNT(*) FROM admins WHERE role = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (!("CASHIER".equals(normalizedRole) || "ADMIN".equals(normalizedRole))) {
                ps.setString(1, normalizedRole);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            // Fallback for pre-migration table where role column does not exist
            if ("SUPER_ADMIN".equalsIgnoreCase(role)) {
                return getAdminCount();
            }
        }
        return 0;
    }

    /**
     * Inserts a new Account (Super Admin or Cashier).
     */
    public boolean insert(Admin admin) {
        return insertWithGeneratedId(admin) > 0;
    }

    /**
     * Inserts a new Account and returns generated ID.
     */
    public int insertWithGeneratedId(Admin admin) {
        lastErrorMessage = null;
        String sql = "INSERT INTO admins (username, password_hash, full_name, email, phone, role, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            String username = admin.getUsername();
            if (username == null || username.trim().isEmpty()) {
                // If username not provided, generate from email prefix
                if (admin.getEmail() != null && admin.getEmail().contains("@")) {
                    username = admin.getEmail().split("@")[0].replaceAll("[^a-zA-Z0-9_]", "");
                } else {
                    username = "user_" + System.currentTimeMillis() % 100000;
                }
            }

            ps.setString(1, username.trim());
            ps.setString(2, admin.getPasswordHash());
            ps.setString(3, admin.getFullName().trim());

            if (admin.getEmail() != null && !admin.getEmail().trim().isEmpty()) {
                ps.setString(4, admin.getEmail().trim().toLowerCase());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }

            if (admin.getPhone() != null && !admin.getPhone().trim().isEmpty()) {
                ps.setString(5, admin.getPhone().trim());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }

            ps.setString(6, (admin.getRole() != null) ? admin.getRole() : Role.CASHIER.name());
            ps.setString(7, (admin.getStatus() != null) ? admin.getStatus() : "ACTIVE");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            // Fallback for pre-migration table where email/phone/role/status columns do not exist yet
            String fallbackSql = "INSERT INTO admins (username, password_hash, full_name) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(fallbackSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, admin.getUsername() != null ? admin.getUsername().trim() : "admin");
                ps.setString(2, admin.getPasswordHash());
                ps.setString(3, admin.getFullName().trim());
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
            } catch (SQLException ex2) {
                lastErrorMessage = ex2.getMessage();
                System.err.println("SQL Error in AdminDAO.insertWithGeneratedId: " + ex2.getMessage());
            }
        }
        return -1;
    }

    /**
     * Retrieves an account by Email (primary identifier for Rajat Bajar login).
     */
    public Admin getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;
        lastErrorMessage = null;
        String sql = SELECT_BASE + "WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        } catch (SQLException e) {
            // Fallback for pre-migration schema: check username
            return getByUsername(email);
        }
        return null;
    }

    /**
     * Retrieves an account by Email OR Username (robust authentication lookup).
     */
    public Admin getByEmailOrUsername(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return null;
        lastErrorMessage = null;
        String sql = SELECT_BASE + "WHERE LOWER(email) = LOWER(?) OR LOWER(username) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, identifier.trim());
            ps.setString(2, identifier.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        } catch (SQLException e) {
            // Fallback for pre-migration schema where 'email' column does not exist
            String fallbackSql = "SELECT id, username, password_hash, full_name FROM admins WHERE LOWER(username) = LOWER(?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement psFallback = conn.prepareStatement(fallbackSql)) {
                psFallback.setString(1, identifier.trim());
                try (ResultSet rs = psFallback.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToAdmin(rs);
                    }
                }
            } catch (SQLException ex2) {
                lastErrorMessage = ex2.getMessage();
                System.err.println("SQL Error in AdminDAO.getByEmailOrUsername: " + ex2.getMessage());
            }
        }
        return null;
    }

    /**
     * Retrieves an Admin by username with automatic legacy schema fallback.
     */
    public Admin getByUsername(String username) {
        if (username == null || username.trim().isEmpty()) return null;
        lastErrorMessage = null;
        String sql = SELECT_BASE + "WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        } catch (SQLException e) {
            // Fallback for pre-migration schema
            String fallbackSql = "SELECT id, username, password_hash, full_name FROM admins WHERE LOWER(username) = LOWER(?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement psFallback = conn.prepareStatement(fallbackSql)) {
                psFallback.setString(1, username.trim());
                try (ResultSet rs = psFallback.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToAdmin(rs);
                    }
                }
            } catch (SQLException ex2) {
                lastErrorMessage = ex2.getMessage();
                System.err.println("SQL Error in AdminDAO.getByUsername: " + ex2.getMessage());
            }
        }
        return null;
    }

    /**
     * Backward-compatible alias for getByEmailOrUsername.
     */
    public Admin getByUsernameOrEmail(String identifier) {
        return getByEmailOrUsername(identifier);
    }

    /**
     * Retrieves an Admin by ID.
     */
    public Admin getById(int id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        } catch (SQLException e) {
            String fallbackSql = "SELECT id, username, password_hash, full_name FROM admins WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement psFallback = conn.prepareStatement(fallbackSql)) {
                psFallback.setInt(1, id);
                try (ResultSet rs = psFallback.executeQuery()) {
                    if (rs.next()) return mapResultSetToAdmin(rs);
                }
            } catch (SQLException ignored) {}
        }
        return null;
    }

    /**
     * Retrieves all accounts, optionally filtered by role (ALL, SUPER_ADMIN, CASHIER).
     */
    public List<Admin> getAll(String roleFilter) {
        List<Admin> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (roleFilter != null && !roleFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(roleFilter.trim())) {
            if ("CASHIER".equalsIgnoreCase(roleFilter.trim()) || "ADMIN".equalsIgnoreCase(roleFilter.trim())) {
                sql.append("WHERE role IN ('CASHIER', 'ADMIN') ");
            } else {
                sql.append("WHERE role = ? ");
            }
        }
        sql.append("ORDER BY role ASC, full_name ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (roleFilter != null && !roleFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(roleFilter.trim())) {
                if (!"CASHIER".equalsIgnoreCase(roleFilter.trim()) && !"ADMIN".equalsIgnoreCase(roleFilter.trim())) {
                    ps.setString(1, roleFilter.trim().toUpperCase());
                }
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAdmin(rs));
                }
            }
        } catch (SQLException e) {
            // Fallback for pre-migration table
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, username, password_hash, full_name FROM admins ORDER BY full_name ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAdmin(rs));
                }
            } catch (SQLException ignored) {}
        }
        return list;
    }

    /**
     * Updates Admin profile details.
     */
    public boolean updateProfile(int id, String fullName, String username, String email, String phone) {
        String sql = "UPDATE admins SET full_name = ?, username = ?, email = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, fullName.trim());
            ps.setString(2, username.trim());
            
            if (email != null && !email.trim().isEmpty()) {
                ps.setString(3, email.trim().toLowerCase());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }

            if (phone != null && !phone.trim().isEmpty()) {
                ps.setString(4, phone.trim());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }

            ps.setInt(5, id);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Fallback for pre-migration table
            String fallbackSql = "UPDATE admins SET full_name = ?, username = ? WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(fallbackSql)) {
                ps.setString(1, fullName.trim());
                ps.setString(2, username.trim());
                ps.setInt(3, id);
                return ps.executeUpdate() > 0;
            } catch (SQLException ignored) {}
        }
        return false;
    }

    public boolean updateProfile(int id, String fullName, String username) {
        return updateProfile(id, fullName, username, null, null);
    }

    /**
     * Updates Admin password hash.
     */
    public boolean updatePassword(int id, String newPasswordHash) {
        String sql = "UPDATE admins SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, newPasswordHash);
            ps.setInt(2, id);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in AdminDAO.updatePassword: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates Account Status (ACTIVE / INACTIVE).
     */
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE admins SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.trim().toUpperCase());
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in AdminDAO.updateStatus: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates Account Role (SUPER_ADMIN or CASHIER).
     */
    public boolean updateRole(int id, String role) {
        String sql = "UPDATE admins SET role = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, role.trim().toUpperCase());
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in AdminDAO.updateRole: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates last login timestamp to now.
     */
    public boolean updateLastLogin(int id) {
        String sql = "UPDATE admins SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Deletes an account.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM admins WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in AdminDAO.delete: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if username is taken by another account.
     */
    public boolean isUsernameExists(String username, int excludeId) {
        if (username == null || username.trim().isEmpty()) return false;
        String sql = (excludeId > 0) ? 
            "SELECT COUNT(*) FROM admins WHERE LOWER(username) = LOWER(?) AND id != ?" :
            "SELECT COUNT(*) FROM admins WHERE LOWER(username) = LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, username.trim());
            if (excludeId > 0) {
                ps.setInt(2, excludeId);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in AdminDAO.isUsernameExists: " + e.getMessage());
        }
        return false;
    }

    /**
     * Checks if email is taken by another account.
     */
    public boolean isEmailExists(String email, int excludeId) {
        if (email == null || email.trim().isEmpty()) return false;
        String sql = (excludeId > 0) ? 
            "SELECT COUNT(*) FROM admins WHERE LOWER(email) = LOWER(?) AND id != ?" :
            "SELECT COUNT(*) FROM admins WHERE LOWER(email) = LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            if (excludeId > 0) {
                ps.setInt(2, excludeId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    /**
     * Checks if phone is taken by another account.
     */
    public boolean isPhoneExists(String phone, int excludeId) {
        if (phone == null || phone.trim().isEmpty()) return false;
        String sql = (excludeId > 0) ? 
            "SELECT COUNT(*) FROM admins WHERE phone = ? AND id != ?" :
            "SELECT COUNT(*) FROM admins WHERE phone = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone.trim());
            if (excludeId > 0) {
                ps.setInt(2, excludeId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    /**
     * Auto-seeds the mandatory demo accounts required for recruiters:
     * 1. Super Admin: demo.admin@rajatbajar.com / DemoAdmin@123
     * 2. Cashier: demo.cashier@rajatbajar.com / DemoCashier@123
     */
    public void ensureDemoAccountsExist() {
        try {
            // 1. Super Admin Demo
            Admin sa = getByEmail("demo.admin@rajatbajar.com");
            if (sa == null) {
                sa = getByUsername("demo_admin");
            }
            if (sa == null) {
                String saHash = PasswordHasher.hashPassword("DemoAdmin@123");
                Admin newSa = new Admin(0, "demo_admin", saHash, "Demo Super Admin", "demo.admin@rajatbajar.com", "9800000001", Role.SUPER_ADMIN.name(), "ACTIVE");
                insert(newSa);
            } else {
                if (!PasswordHasher.checkPassword("DemoAdmin@123", sa.getPasswordHash())) {
                    updatePassword(sa.getId(), PasswordHasher.hashPassword("DemoAdmin@123"));
                }
                if (!sa.isActive()) {
                    updateStatus(sa.getId(), "ACTIVE");
                }
                if (!sa.isSuperAdmin()) {
                    updateRole(sa.getId(), Role.SUPER_ADMIN.name());
                }
                if (sa.getEmail() == null || !sa.getEmail().equalsIgnoreCase("demo.admin@rajatbajar.com")) {
                    updateProfile(sa.getId(), sa.getFullName(), sa.getUsername(), "demo.admin@rajatbajar.com", sa.getPhone());
                }
            }

            // 2. Cashier Demo
            Admin cashier = getByEmail("demo.cashier@rajatbajar.com");
            if (cashier == null) {
                cashier = getByUsername("demo_cashier");
            }
            if (cashier == null) {
                String cashHash = PasswordHasher.hashPassword("DemoCashier@123");
                Admin newCashier = new Admin(0, "demo_cashier", cashHash, "Demo Cashier Staff", "demo.cashier@rajatbajar.com", "9800000002", Role.CASHIER.name(), "ACTIVE");
                insert(newCashier);
            } else {
                if (!PasswordHasher.checkPassword("DemoCashier@123", cashier.getPasswordHash())) {
                    updatePassword(cashier.getId(), PasswordHasher.hashPassword("DemoCashier@123"));
                }
                if (!cashier.isActive()) {
                    updateStatus(cashier.getId(), "ACTIVE");
                }
                if (!cashier.isCashier() || "ADMIN".equalsIgnoreCase(cashier.getRole())) {
                    updateRole(cashier.getId(), Role.CASHIER.name());
                }
                if (cashier.getEmail() == null || !cashier.getEmail().equalsIgnoreCase("demo.cashier@rajatbajar.com")) {
                    updateProfile(cashier.getId(), cashier.getFullName(), cashier.getUsername(), "demo.cashier@rajatbajar.com", cashier.getPhone());
                }
            }

            // 3. Ensure legacy default admin (if exists with username 'admin') has email and SUPER_ADMIN role
            Admin defaultAdmin = getByUsername("admin");
            if (defaultAdmin != null) {
                if (defaultAdmin.getEmail() == null || defaultAdmin.getEmail().trim().isEmpty()) {
                    updateProfile(defaultAdmin.getId(), defaultAdmin.getFullName(), defaultAdmin.getUsername(), "admin@rajatbajar.com", defaultAdmin.getPhone());
                }
                if (!defaultAdmin.isSuperAdmin()) {
                    updateRole(defaultAdmin.getId(), Role.SUPER_ADMIN.name());
                }
            }
        } catch (Exception e) {
            System.err.println("Notice: Could not automatically seed demo accounts: " + e.getMessage());
        }
    }

    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setId(rs.getInt("id"));
        admin.setUsername(rs.getString("username"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setFullName(rs.getString("full_name"));
        
        try {
            admin.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {}

        try {
            admin.setPhone(rs.getString("phone"));
        } catch (SQLException ignored) {}

        try {
            String role = rs.getString("role");
            if (role == null || role.trim().isEmpty() || "ADMIN".equalsIgnoreCase(role)) {
                // If legacy table or role is ADMIN, if username is 'admin' make it SUPER_ADMIN, else CASHIER
                if ("admin".equalsIgnoreCase(admin.getUsername())) {
                    admin.setRole(Role.SUPER_ADMIN.name());
                } else {
                    admin.setRole(Role.CASHIER.name());
                }
            } else {
                admin.setRole(role);
            }
        } catch (SQLException ignored) {
            admin.setRole("admin".equalsIgnoreCase(admin.getUsername()) ? Role.SUPER_ADMIN.name() : Role.CASHIER.name());
        }

        try {
            String status = rs.getString("status");
            admin.setStatus(status != null ? status : "ACTIVE");
        } catch (SQLException ignored) {
            admin.setStatus("ACTIVE");
        }

        try {
            admin.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException ignored) {}

        try {
            admin.setLastLogin(rs.getTimestamp("last_login"));
        } catch (SQLException ignored) {}

        return admin;
    }
}
