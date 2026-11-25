package com.bajarmart.dao;

import com.bajarmart.model.Sale;
import com.bajarmart.model.SaleItem;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Data Access Object (DAO) for managing Sale transactions, items, and inventory deductions.
 * Implements strict ACID transaction handling.
 * 
 * @author Bajar Mart Team
 */
public class SaleDAO {

    /**
     * Processes a POS Sale checkout transaction atomically.
     * 
     * @param sale the sale header details
     * @param items list of line items in the cart
     * @return true if checkout succeeded, false otherwise
     */
    public boolean processCheckout(Sale sale, List<SaleItem> items) {
        if (items == null || items.isEmpty()) {
            System.err.println("SaleDAO.processCheckout: Cart items cannot be empty.");
            return false;
        }

        // Generate Invoice Number if not already provided
        if (sale.getInvoiceNumber() == null || sale.getInvoiceNumber().trim().isEmpty()) {
            sale.setInvoiceNumber(generateInvoiceNumber());
        }

        String insertSaleSql = "INSERT INTO sales (invoice_number, discount, gst, total_amount, payment_mode, customer_id, cashier_id) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        String insertItemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, selling_price) VALUES (?, ?, ?, ?)";
        
        String updateProductStockSql = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        
        String insertLogSql = "INSERT INTO inventory_logs (product_id, quantity_changed, type, remarks) VALUES (?, ?, 'SALE', ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert Sale Record
            int saleId = -1;
            try (PreparedStatement psSale = conn.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                psSale.setString(1, sale.getInvoiceNumber());
                psSale.setDouble(2, sale.getDiscount());
                psSale.setDouble(3, sale.getGst());
                psSale.setDouble(4, sale.getTotalAmount());
                psSale.setString(5, sale.getPaymentMode());
                
                if (sale.getCustomerId() != null && sale.getCustomerId() > 0) {
                    psSale.setInt(6, sale.getCustomerId());
                } else {
                    psSale.setNull(6, java.sql.Types.INTEGER);
                }
                
                if (sale.getCashierId() != null && sale.getCashierId() > 0) {
                    psSale.setInt(7, sale.getCashierId());
                } else {
                    psSale.setNull(7, java.sql.Types.INTEGER);
                }

                int affected = psSale.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rs = psSale.getGeneratedKeys()) {
                    if (rs.next()) {
                        saleId = rs.getInt(1);
                        sale.setId(saleId);
                    }
                }
            }

            if (saleId <= 0) {
                conn.rollback();
                return false;
            }

            // 2. Insert Items & Update Product Quantities & Insert Inventory Logs
            try (PreparedStatement psItem = conn.prepareStatement(insertItemSql);
                 PreparedStatement psStock = conn.prepareStatement(updateProductStockSql);
                 PreparedStatement psLog = conn.prepareStatement(insertLogSql)) {

                for (SaleItem item : items) {
                    // a. Insert Sale Item
                    psItem.setInt(1, saleId);
                    if (item.getProductId() != null && item.getProductId() > 0) {
                        psItem.setInt(2, item.getProductId());
                    } else {
                        psItem.setNull(2, java.sql.Types.INTEGER);
                    }
                    psItem.setInt(3, item.getQuantity());
                    psItem.setDouble(4, item.getSellingPrice());
                    psItem.executeUpdate();

                    // b. Deduct Stock (Ensure sufficient stock)
                    if (item.getProductId() != null && item.getProductId() > 0) {
                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, item.getProductId());
                        psStock.setInt(3, item.getQuantity());
                        
                        int stockUpdated = psStock.executeUpdate();
                        if (stockUpdated == 0) {
                            System.err.println("SaleDAO.processCheckout: Insufficient stock for product ID " + item.getProductId());
                            conn.rollback();
                            return false;
                        }

                        // c. Log Inventory Change
                        psLog.setInt(1, item.getProductId());
                        psLog.setInt(2, -item.getQuantity());
                        psLog.setString(3, "Sale Invoice #" + sale.getInvoiceNumber());
                        psLog.executeUpdate();
                    }
                }
            }

            conn.commit(); // Commit Transaction
            return true;

        } catch (SQLException e) {
            System.err.println("SQL Exception in SaleDAO.processCheckout: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback error: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error restoring autoCommit: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Retrieves all sales history ordered by date DESC.
     */
    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT s.id, s.invoice_number, s.sale_date, s.discount, s.gst, s.total_amount, s.payment_mode, " +
                     "s.customer_id, s.cashier_id, c.name AS customer_name, c.mobile AS customer_mobile, a.full_name AS cashier_name " +
                     "FROM sales s " +
                     "LEFT JOIN customers c ON s.customer_id = c.id " +
                     "LEFT JOIN admins a ON s.cashier_id = a.id " +
                     "ORDER BY s.sale_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Sale s = new Sale();
                s.setId(rs.getInt("id"));
                s.setInvoiceNumber(rs.getString("invoice_number"));
                s.setSaleDate(rs.getTimestamp("sale_date"));
                s.setDiscount(rs.getDouble("discount"));
                s.setGst(rs.getDouble("gst"));
                s.setTotalAmount(rs.getDouble("total_amount"));
                s.setPaymentMode(rs.getString("payment_mode"));
                
                int custId = rs.getInt("customer_id");
                s.setCustomerId(rs.wasNull() ? null : custId);
                
                int cashId = rs.getInt("cashier_id");
                s.setCashierId(rs.wasNull() ? null : cashId);
                
                s.setCustomerName(rs.getString("customer_name"));
                s.setCustomerMobile(rs.getString("customer_mobile"));
                s.setCashierName(rs.getString("cashier_name"));
                
                sales.add(s);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SaleDAO.getAllSales: " + e.getMessage());
        }
        return sales;
    }

    /**
     * Retrieves sales transactions for a specific customer ID.
     */
    public List<Sale> getSalesByCustomerId(int customerId) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT s.id, s.invoice_number, s.sale_date, s.discount, s.gst, s.total_amount, s.payment_mode, " +
                     "s.customer_id, s.cashier_id, c.name AS customer_name, c.mobile AS customer_mobile, a.full_name AS cashier_name " +
                     "FROM sales s " +
                     "LEFT JOIN customers c ON s.customer_id = c.id " +
                     "LEFT JOIN admins a ON s.cashier_id = a.id " +
                     "WHERE s.customer_id = ? " +
                     "ORDER BY s.sale_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sale s = new Sale();
                    s.setId(rs.getInt("id"));
                    s.setInvoiceNumber(rs.getString("invoice_number"));
                    s.setSaleDate(rs.getTimestamp("sale_date"));
                    s.setDiscount(rs.getDouble("discount"));
                    s.setGst(rs.getDouble("gst"));
                    s.setTotalAmount(rs.getDouble("total_amount"));
                    s.setPaymentMode(rs.getString("payment_mode"));
                    s.setCustomerId(customerId);
                    
                    int cashId = rs.getInt("cashier_id");
                    s.setCashierId(rs.wasNull() ? null : cashId);
                    
                    s.setCustomerName(rs.getString("customer_name"));
                    s.setCustomerMobile(rs.getString("customer_mobile"));
                    s.setCashierName(rs.getString("cashier_name"));
                    sales.add(s);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SaleDAO.getSalesByCustomerId: " + e.getMessage());
        }
        return sales;
    }

    /**
     * Retrieves a single Sale by ID, including its list of line items.
     */
    public Sale getSaleById(int id) {
        String saleSql = "SELECT s.id, s.invoice_number, s.sale_date, s.discount, s.gst, s.total_amount, s.payment_mode, " +
                         "s.customer_id, s.cashier_id, c.name AS customer_name, c.mobile AS customer_mobile, a.full_name AS cashier_name " +
                         "FROM sales s " +
                         "LEFT JOIN customers c ON s.customer_id = c.id " +
                         "LEFT JOIN admins a ON s.cashier_id = a.id " +
                         "WHERE s.id = ?";

        String itemSql = "SELECT si.id, si.sale_id, si.product_id, si.quantity, si.selling_price, " +
                         "p.name AS product_name, p.barcode " +
                         "FROM sale_items si " +
                         "LEFT JOIN products p ON si.product_id = p.id " +
                         "WHERE si.sale_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psSale = conn.prepareStatement(saleSql)) {

            psSale.setInt(1, id);
            try (ResultSet rs = psSale.executeQuery()) {
                if (rs.next()) {
                    Sale s = new Sale();
                    s.setId(rs.getInt("id"));
                    s.setInvoiceNumber(rs.getString("invoice_number"));
                    s.setSaleDate(rs.getTimestamp("sale_date"));
                    s.setDiscount(rs.getDouble("discount"));
                    s.setGst(rs.getDouble("gst"));
                    s.setTotalAmount(rs.getDouble("total_amount"));
                    s.setPaymentMode(rs.getString("payment_mode"));
                    
                    int custId = rs.getInt("customer_id");
                    s.setCustomerId(rs.wasNull() ? null : custId);
                    
                    int cashId = rs.getInt("cashier_id");
                    s.setCashierId(rs.wasNull() ? null : cashId);
                    
                    s.setCustomerName(rs.getString("customer_name"));
                    s.setCustomerMobile(rs.getString("customer_mobile"));
                    s.setCashierName(rs.getString("cashier_name"));

                    // Load items
                    try (PreparedStatement psItem = conn.prepareStatement(itemSql)) {
                        psItem.setInt(1, id);
                        try (ResultSet rsItem = psItem.executeQuery()) {
                            List<SaleItem> items = new ArrayList<>();
                            while (rsItem.next()) {
                                SaleItem item = new SaleItem();
                                item.setId(rsItem.getInt("id"));
                                item.setSaleId(rsItem.getInt("sale_id"));
                                
                                int prodId = rsItem.getInt("product_id");
                                item.setProductId(rsItem.wasNull() ? null : prodId);
                                
                                item.setQuantity(rsItem.getInt("quantity"));
                                item.setSellingPrice(rsItem.getDouble("selling_price"));
                                item.setProductName(rsItem.getString("product_name"));
                                item.setBarcode(rsItem.getString("barcode"));
                                items.add(item);
                            }
                            s.setItems(items);
                        }
                    }

                    return s;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in SaleDAO.getSaleById: " + e.getMessage());
        }
        return null;
    }

    private String generateInvoiceNumber() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        int randomNum = new Random().nextInt(9000) + 1000;
        return "INV-" + dateStr + "-" + randomNum;
    }
}
