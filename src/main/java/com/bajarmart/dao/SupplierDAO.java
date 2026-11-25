package com.bajarmart.dao;

import com.bajarmart.model.Supplier;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing database operations relating to Suppliers.
 * Uses PreparedStatements to prevent SQL Injection.
 * 
 * @author Bajar Mart Team
 */
public class SupplierDAO {

    /**
     * Retrieves all suppliers from the database, ordered alphabetically by name.
     * 
     * @return a List of Supplier objects
     */
    public List<Supplier> getAll() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT id, name, contact_person, phone, email, address FROM suppliers ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Supplier sup = new Supplier();
                sup.setId(rs.getInt("id"));
                sup.setName(rs.getString("name"));
                sup.setContactPerson(rs.getString("contact_person"));
                sup.setPhone(rs.getString("phone"));
                sup.setEmail(rs.getString("email"));
                sup.setAddress(rs.getString("address"));
                suppliers.add(sup);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.getAll: " + e.getMessage());
        }
        return suppliers;
    }

    /**
     * Retrieves a single Supplier by its ID.
     * 
     * @param id the supplier ID
     * @return Supplier object if found, or null otherwise
     */
    public Supplier getById(int id) {
        String sql = "SELECT id, name, contact_person, phone, email, address FROM suppliers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Supplier sup = new Supplier();
                    sup.setId(rs.getInt("id"));
                    sup.setName(rs.getString("name"));
                    sup.setContactPerson(rs.getString("contact_person"));
                    sup.setPhone(rs.getString("phone"));
                    sup.setEmail(rs.getString("email"));
                    sup.setAddress(rs.getString("address"));
                    return sup;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.getById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserts a new Supplier into the database.
     * 
     * @param supplier the supplier to insert
     * @return true if insertion succeeded, false otherwise
     */
    public boolean insert(Supplier supplier) {
        String sql = "INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, supplier.getName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getPhone());
            ps.setString(4, supplier.getEmail());
            ps.setString(5, supplier.getAddress());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.insert: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing Supplier in the database.
     * 
     * @param supplier the supplier containing updated values
     * @return true if update succeeded, false otherwise
     */
    public boolean update(Supplier supplier) {
        String sql = "UPDATE suppliers SET name = ?, contact_person = ?, phone = ?, email = ?, address = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, supplier.getName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getPhone());
            ps.setString(4, supplier.getEmail());
            ps.setString(5, supplier.getAddress());
            ps.setInt(6, supplier.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.update: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a Supplier from the database by its ID.
     * Note: Referencing products will automatically have their supplier_id set to NULL.
     * 
     * @param id the supplier ID
     * @return true if deletion succeeded, false otherwise
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.delete: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if email or phone is already registered by another supplier.
     * 
     * @param email the email to check
     * @param phone the phone to check
     * @param excludeId the ID to exclude (use 0 or negative for insert validation)
     * @return true if duplicates are found, false otherwise
     */
    public boolean isEmailOrPhoneExists(String email, String phone, int excludeId) {
        if ((email == null || email.trim().isEmpty()) && (phone == null || phone.trim().isEmpty())) {
            return false;
        }

        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM suppliers WHERE ");
        boolean hasEmail = email != null && !email.trim().isEmpty();
        boolean hasPhone = phone != null && !phone.trim().isEmpty();

        if (hasEmail && hasPhone) {
            sql.append("(email = ? OR phone = ?)");
        } else if (hasEmail) {
            sql.append("email = ?");
        } else {
            sql.append("phone = ?");
        }

        if (excludeId > 0) {
            sql.append(" AND id != ?");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            if (hasEmail) {
                ps.setString(index++, email.trim());
            }
            if (hasPhone) {
                ps.setString(index++, phone.trim());
            }
            if (excludeId > 0) {
                ps.setInt(index, excludeId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SupplierDAO.isEmailOrPhoneExists: " + e.getMessage());
        }
        return false;
    }
}
