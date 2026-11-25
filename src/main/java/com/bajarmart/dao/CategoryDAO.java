package com.bajarmart.dao;

import com.bajarmart.model.Category;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing database operations relating to Categories.
 * Uses PreparedStatements to prevent SQL Injection.
 * 
 * @author Bajar Mart Team
 */
public class CategoryDAO {

    /**
     * Retrieves all categories from the database, ordered alphabetically by name.
     * 
     * @return a List of Category objects
     */
    public List<Category> getAll() {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name, description FROM categories ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Category cat = new Category();
                cat.setId(rs.getInt("id"));
                cat.setName(rs.getString("name"));
                cat.setDescription(rs.getString("description"));
                categories.add(cat);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.getAll: " + e.getMessage());
        }
        return categories;
    }

    /**
     * Retrieves a single Category by its ID.
     * 
     * @param id the category ID
     * @return Category object if found, or null otherwise
     */
    public Category getById(int id) {
        String sql = "SELECT id, name, description FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Category cat = new Category();
                    cat.setId(rs.getInt("id"));
                    cat.setName(rs.getString("name"));
                    cat.setDescription(rs.getString("description"));
                    return cat;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.getById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserts a new Category into the database.
     * 
     * @param category the category to insert
     * @return true if insertion succeeded, false otherwise
     */
    public boolean insert(Category category) {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.insert: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing Category in the database.
     * 
     * @param category the category containing updated values
     * @return true if update succeeded, false otherwise
     */
    public boolean update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setInt(3, category.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.update: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a Category from the database by its ID.
     * Note: Foreign key on DELETE SET NULL is set on products, 
     * so referencing products will have their category_id set to NULL automatically.
     * 
     * @param id the category ID
     * @return true if deletion succeeded, false otherwise
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.delete: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a category name already exists in the database.
     * Used for server-side validation.
     * 
     * @param name the name to check
     * @param excludeId the ID to exclude (use 0 or negative for insert validation)
     * @return true if the name exists, false otherwise
     */
    public boolean isNameExists(String name, int excludeId) {
        String sql;
        if (excludeId > 0) {
            sql = "SELECT COUNT(*) FROM categories WHERE name = ? AND id != ?";
        } else {
            sql = "SELECT COUNT(*) FROM categories WHERE name = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, name.trim());
            if (excludeId > 0) {
                ps.setInt(2, excludeId);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in CategoryDAO.isNameExists: " + e.getMessage());
        }
        return false;
    }
}
