package com.bajarmart.dao;

import com.bajarmart.model.Customer;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing database operations relating to Customers.
 * Uses PreparedStatements to prevent SQL Injection.
 * 
 * @author Bajar Mart Team
 */
public class CustomerDAO {

    /**
     * Retrieves all customers ordered by name ASC.
     */
    public List<Customer> getAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT id, name, mobile, email, user_id FROM customers ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.getAll: " + e.getMessage());
        }
        return customers;
    }

    /**
     * Retrieves a customer by ID.
     */
    public Customer getById(int id) {
        String sql = "SELECT id, name, mobile, email, user_id FROM customers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.getById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a customer by user account ID (linked to admins.id).
     */
    public Customer getByUserId(int userId) {
        String sql = "SELECT id, name, mobile, email, user_id FROM customers WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.getByUserId: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a customer by mobile number.
     */
    public Customer getByMobile(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) return null;
        String sql = "SELECT id, name, mobile, email, user_id FROM customers WHERE mobile = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, mobile.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.getByMobile: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a customer by email address.
     */
    public Customer getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;
        String sql = "SELECT id, name, mobile, email, user_id FROM customers WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.getByEmail: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserts a new customer.
     * Returns generated ID if successful, or -1 otherwise.
     */
    public int insert(Customer customer) {
        String sql = "INSERT INTO customers (name, mobile, email, user_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, customer.getName());
            
            if (customer.getMobile() != null && !customer.getMobile().trim().isEmpty()) {
                ps.setString(2, customer.getMobile().trim());
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            
            if (customer.getEmail() != null && !customer.getEmail().trim().isEmpty()) {
                ps.setString(3, customer.getEmail().trim());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }

            if (customer.getUserId() != null && customer.getUserId() > 0) {
                ps.setInt(4, customer.getUserId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.insert: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates an existing customer.
     */
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, mobile = ?, email = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, customer.getName());
            
            if (customer.getMobile() != null && !customer.getMobile().trim().isEmpty()) {
                ps.setString(2, customer.getMobile().trim());
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            
            if (customer.getEmail() != null && !customer.getEmail().trim().isEmpty()) {
                ps.setString(3, customer.getEmail().trim());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            
            ps.setInt(4, customer.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.update: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a customer.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.delete: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if mobile number already exists.
     */
    public boolean isMobileExists(String mobile, int excludeId) {
        if (mobile == null || mobile.trim().isEmpty()) return false;
        String sql = excludeId > 0 ? 
            "SELECT COUNT(*) FROM customers WHERE mobile = ? AND id != ?" : 
            "SELECT COUNT(*) FROM customers WHERE mobile = ?";
            
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, mobile.trim());
            if (excludeId > 0) ps.setInt(2, excludeId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.isMobileExists: " + e.getMessage());
        }
        return false;
    }

    /**
     * Checks if email address already exists in customers.
     */
    public boolean isEmailExists(String email, int excludeId) {
        if (email == null || email.trim().isEmpty()) return false;
        String sql = excludeId > 0 ?
            "SELECT COUNT(*) FROM customers WHERE email = ? AND id != ?" :
            "SELECT COUNT(*) FROM customers WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            if (excludeId > 0) ps.setInt(2, excludeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CustomerDAO.isEmailExists: " + e.getMessage());
        }
        return false;
    }

    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setMobile(rs.getString("mobile"));
        c.setEmail(rs.getString("email"));
        
        int uid = rs.getInt("user_id");
        c.setUserId(rs.wasNull() ? null : uid);
        return c;
    }
}
