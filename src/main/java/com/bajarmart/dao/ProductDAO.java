package com.bajarmart.dao;

import com.bajarmart.model.Product;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing database operations relating to Products.
 * Uses PreparedStatements to prevent SQL Injection.
 * 
 * @author Bajar Mart Team
 */
public class ProductDAO {

    private static final String SELECT_BASE = 
        "SELECT p.id, p.barcode, p.name, p.category_id, p.brand, p.purchase_price, p.selling_price, " +
        "p.quantity, p.expiry_date, p.supplier_id, p.description, " +
        "c.name AS category_name, s.name AS supplier_name " +
        "FROM products p " +
        "LEFT JOIN categories c ON p.category_id = c.id " +
        "LEFT JOIN suppliers s ON p.supplier_id = s.id ";

    /**
     * Retrieves all products ordered by name ASC.
     * 
     * @return List of Product objects
     */
    public List<Product> getAll() {
        List<Product> products = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY p.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.getAll: " + e.getMessage());
        }
        return products;
    }

    /**
     * Retrieves products with low stock (quantity < 10).
     * 
     * @return List of low stock Product objects
     */
    public List<Product> getLowStock() {
        List<Product> products = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.quantity < 10 ORDER BY p.quantity ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.getLowStock: " + e.getMessage());
        }
        return products;
    }

    /**
     * Retrieves a single product by ID.
     * 
     * @param id the product ID
     * @return Product object if found, or null otherwise
     */
    public Product getById(int id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.getById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a single product by barcode.
     */
    public Product getByBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) return null;
        String sql = SELECT_BASE + "WHERE p.barcode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, barcode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.getByBarcode: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserts a new product into the database.
     * 
     * @param product the product to insert
     * @return true if insertion succeeded, false otherwise
     */
    public boolean insert(Product product) {
        String sql = "INSERT INTO products (barcode, name, category_id, brand, purchase_price, selling_price, quantity, expiry_date, supplier_id, description) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, product.getBarcode());
            ps.setString(2, product.getName());
            
            if (product.getCategoryId() != null && product.getCategoryId() > 0) {
                ps.setInt(3, product.getCategoryId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            
            ps.setString(4, product.getBrand());
            ps.setDouble(5, product.getPurchasePrice());
            ps.setDouble(6, product.getSellingPrice());
            ps.setInt(7, product.getQuantity());
            ps.setDate(8, product.getExpiryDate());
            
            if (product.getSupplierId() != null && product.getSupplierId() > 0) {
                ps.setInt(9, product.getSupplierId());
            } else {
                ps.setNull(9, java.sql.Types.INTEGER);
            }
            
            ps.setString(10, product.getDescription());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.insert: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing product in the database.
     * 
     * @param product the product containing updated fields
     * @return true if update succeeded, false otherwise
     */
    public boolean update(Product product) {
        String sql = "UPDATE products SET barcode = ?, name = ?, category_id = ?, brand = ?, purchase_price = ?, " +
                     "selling_price = ?, quantity = ?, expiry_date = ?, supplier_id = ?, description = ? " +
                     "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, product.getBarcode());
            ps.setString(2, product.getName());
            
            if (product.getCategoryId() != null && product.getCategoryId() > 0) {
                ps.setInt(3, product.getCategoryId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            
            ps.setString(4, product.getBrand());
            ps.setDouble(5, product.getPurchasePrice());
            ps.setDouble(6, product.getSellingPrice());
            ps.setInt(7, product.getQuantity());
            ps.setDate(8, product.getExpiryDate());
            
            if (product.getSupplierId() != null && product.getSupplierId() > 0) {
                ps.setInt(9, product.getSupplierId());
            } else {
                ps.setNull(9, java.sql.Types.INTEGER);
            }
            
            ps.setString(10, product.getDescription());
            ps.setInt(11, product.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.update: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a product from the database by ID.
     * 
     * @param id the product ID
     * @return true if deletion succeeded, false otherwise
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.delete: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a barcode is already registered by another product.
     * 
     * @param barcode the barcode to check
     * @param excludeId the ID to exclude (use 0 for insert validation)
     * @return true if barcode exists, false otherwise
     */
    public boolean isBarcodeExists(String barcode, int excludeId) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return false;
        }
        
        String sql;
        if (excludeId > 0) {
            sql = "SELECT COUNT(*) FROM products WHERE barcode = ? AND id != ?";
        } else {
            sql = "SELECT COUNT(*) FROM products WHERE barcode = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, barcode.trim());
            if (excludeId > 0) {
                ps.setInt(2, excludeId);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ProductDAO.isBarcodeExists: " + e.getMessage());
        }
        return false;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setBarcode(rs.getString("barcode"));
        p.setName(rs.getString("name"));
        
        int catId = rs.getInt("category_id");
        p.setCategoryId(rs.wasNull() ? null : catId);
        
        p.setBrand(rs.getString("brand"));
        p.setPurchasePrice(rs.getDouble("purchase_price"));
        p.setSellingPrice(rs.getDouble("selling_price"));
        p.setQuantity(rs.getInt("quantity"));
        p.setExpiryDate(rs.getDate("expiry_date"));
        
        int supId = rs.getInt("supplier_id");
        p.setSupplierId(rs.wasNull() ? null : supId);
        
        p.setDescription(rs.getString("description"));
        
        p.setCategoryName(rs.getString("category_name"));
        p.setSupplierName(rs.getString("supplier_name"));
        
        return p;
    }
}
