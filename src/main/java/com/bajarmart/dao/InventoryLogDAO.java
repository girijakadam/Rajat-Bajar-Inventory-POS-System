package com.bajarmart.dao;

import com.bajarmart.model.InventoryLog;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing Inventory Logs and atomic stock operations.
 * Supports Stock In, Stock Out, and Physical Stock Adjustments with strict database transaction integrity.
 * 
 * @author Bajar Mart Team
 */
public class InventoryLogDAO {

    private static final String BASE_SELECT = 
        "SELECT l.id, l.product_id, l.quantity_changed, l.type, l.remarks, l.created_at, " +
        "p.name AS product_name, p.barcode AS product_barcode " +
        "FROM inventory_logs l " +
        "LEFT JOIN products p ON l.product_id = p.id ";

    /**
     * Retrieves all inventory movement logs ordered by created_at DESC.
     * 
     * @return List of InventoryLog objects
     */
    public List<InventoryLog> getAll() {
        List<InventoryLog> logs = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY l.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in InventoryLogDAO.getAll: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Filters inventory movement logs dynamically based on criteria.
     * 
     * @param productId optional product ID filter
     * @param type optional movement type filter (STOCK_IN, STOCK_OUT, SALE, ADJUSTMENT)
     * @param startDate optional start date string (YYYY-MM-DD)
     * @param endDate optional end date string (YYYY-MM-DD)
     * @return List of filtered InventoryLog objects
     */
    public List<InventoryLog> filterLogs(Integer productId, String type, String startDate, String endDate) {
        List<InventoryLog> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (productId != null && productId > 0) {
            sql.append("AND l.product_id = ? ");
            params.add(productId);
        }

        if (type != null && !type.trim().isEmpty() && !"ALL".equalsIgnoreCase(type.trim())) {
            sql.append("AND l.type = ? ");
            params.add(type.trim().toUpperCase());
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
                    logs.add(mapResultSetToLog(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in InventoryLogDAO.filterLogs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Performs an atomic Stock-In operation: adds quantity to product stock and records log.
     * 
     * @param productId target product ID
     * @param quantity quantity to add (must be > 0)
     * @param remarks remarks or PO reference
     * @return true if successful, false otherwise
     */
    public boolean recordStockIn(int productId, int quantity, String remarks) {
        if (productId <= 0 || quantity <= 0) {
            return false;
        }

        String updateStockSql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
        String insertLogSql = "INSERT INTO inventory_logs (product_id, quantity_changed, type, remarks) VALUES (?, ?, 'STOCK_IN', ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Add Stock
            try (PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                psStock.setInt(1, quantity);
                psStock.setInt(2, productId);
                int updated = psStock.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // 2. Insert Log
            try (PreparedStatement psLog = conn.prepareStatement(insertLogSql)) {
                psLog.setInt(1, productId);
                psLog.setInt(2, quantity);
                psLog.setString(3, (remarks != null && !remarks.trim().isEmpty()) ? remarks.trim() : "Stock Added");
                psLog.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Exception in InventoryLogDAO.recordStockIn: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { System.err.println("Rollback error: " + ex.getMessage()); }
            }
            return false;
        } finally {
            closeConnectionQuietly(conn);
        }
    }

    /**
     * Performs an atomic Stock-Out operation: reduces product stock (verifying sufficiency) and records log.
     * 
     * @param productId target product ID
     * @param quantity quantity to remove (must be > 0)
     * @param remarks reason for removal (e.g., Damaged, Expired, Internal Use)
     * @return true if successful, false otherwise
     */
    public boolean recordStockOut(int productId, int quantity, String remarks) {
        if (productId <= 0 || quantity <= 0) {
            return false;
        }

        String updateStockSql = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        String insertLogSql = "INSERT INTO inventory_logs (product_id, quantity_changed, type, remarks) VALUES (?, ?, 'STOCK_OUT', ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Deduct Stock safely
            try (PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                psStock.setInt(1, quantity);
                psStock.setInt(2, productId);
                psStock.setInt(3, quantity);

                int updated = psStock.executeUpdate();
                if (updated == 0) {
                    // Insufficient stock or product not found
                    conn.rollback();
                    return false;
                }
            }

            // 2. Insert Log (stored as negative quantity changed)
            try (PreparedStatement psLog = conn.prepareStatement(insertLogSql)) {
                psLog.setInt(1, productId);
                psLog.setInt(2, -quantity);
                psLog.setString(3, (remarks != null && !remarks.trim().isEmpty()) ? remarks.trim() : "Stock Removed");
                psLog.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Exception in InventoryLogDAO.recordStockOut: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { System.err.println("Rollback error: " + ex.getMessage()); }
            }
            return false;
        } finally {
            closeConnectionQuietly(conn);
        }
    }

    /**
     * Performs an atomic physical stock adjustment: updates stock to target new quantity and logs delta.
     * 
     * @param productId target product ID
     * @param newQuantity new target stock level (must be >= 0)
     * @param remarks audit reconciliation notes
     * @return true if successful, false otherwise
     */
    public boolean recordAdjustment(int productId, int newQuantity, String remarks) {
        if (productId <= 0 || newQuantity < 0) {
            return false;
        }

        String selectStockSql = "SELECT quantity FROM products WHERE id = ? FOR UPDATE";
        String updateStockSql = "UPDATE products SET quantity = ? WHERE id = ?";
        String insertLogSql = "INSERT INTO inventory_logs (product_id, quantity_changed, type, remarks) VALUES (?, ?, 'ADJUSTMENT', ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int currentQuantity = 0;

            // 1. Fetch & Lock Current Stock
            try (PreparedStatement psSelect = conn.prepareStatement(selectStockSql)) {
                psSelect.setInt(1, productId);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        currentQuantity = rs.getInt("quantity");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            int delta = newQuantity - currentQuantity;
            if (delta == 0) {
                // No change needed
                conn.rollback();
                return true;
            }

            // 2. Update Product Stock
            try (PreparedStatement psUpdate = conn.prepareStatement(updateStockSql)) {
                psUpdate.setInt(1, newQuantity);
                psUpdate.setInt(2, productId);
                psUpdate.executeUpdate();
            }

            // 3. Log Adjustment
            try (PreparedStatement psLog = conn.prepareStatement(insertLogSql)) {
                psLog.setInt(1, productId);
                psLog.setInt(2, delta);
                String formattedRemarks = String.format("Audit Adjustment: Old Qty: %d, New Qty: %d. %s", 
                        currentQuantity, newQuantity, (remarks != null ? remarks.trim() : ""));
                psLog.setString(3, formattedRemarks);
                psLog.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("SQL Exception in InventoryLogDAO.recordAdjustment: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { System.err.println("Rollback error: " + ex.getMessage()); }
            }
            return false;
        } finally {
            closeConnectionQuietly(conn);
        }
    }

    /**
     * Count total recorded movements.
     */
    public int getTotalMovementsCount() {
        return getCountByQuery("SELECT COUNT(*) FROM inventory_logs");
    }

    /**
     * Count STOCK_IN records.
     */
    public int getTotalStockInCount() {
        return getCountByQuery("SELECT COUNT(*) FROM inventory_logs WHERE type = 'STOCK_IN'");
    }

    /**
     * Count STOCK_OUT & SALE records.
     */
    public int getTotalStockOutCount() {
        return getCountByQuery("SELECT COUNT(*) FROM inventory_logs WHERE type IN ('STOCK_OUT', 'SALE')");
    }

    /**
     * Count ADJUSTMENT records.
     */
    public int getTotalAdjustmentCount() {
        return getCountByQuery("SELECT COUNT(*) FROM inventory_logs WHERE type = 'ADJUSTMENT'");
    }

    private int getCountByQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in InventoryLogDAO.getCountByQuery: " + e.getMessage());
        }
        return 0;
    }

    private InventoryLog mapResultSetToLog(ResultSet rs) throws SQLException {
        InventoryLog log = new InventoryLog();
        log.setId(rs.getInt("id"));
        log.setProductId(rs.getInt("product_id"));
        log.setQuantityChanged(rs.getInt("quantity_changed"));
        log.setType(rs.getString("type"));
        log.setRemarks(rs.getString("remarks"));
        log.setCreatedAt(rs.getTimestamp("created_at"));

        log.setProductName(rs.getString("product_name"));
        log.setProductBarcode(rs.getString("product_barcode"));

        return log;
    }

    private void closeConnectionQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
