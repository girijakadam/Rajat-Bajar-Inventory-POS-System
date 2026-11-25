package com.bajarmart.dao;

import com.bajarmart.model.Sale;
import com.bajarmart.model.SaleItem;
import com.bajarmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) providing analytics, aggregation statistics,
 * daily trends, top products, and payment mode breakdowns for Sales Reports.
 * 
 * @author Bajar Mart Team
 */
public class ReportDAO {

    /**
     * DTO for high-level sales metrics.
     */
    public static class ReportSummary {
        private double totalRevenue;
        private int totalOrders;
        private double avgOrderValue;
        private double totalDiscount;
        private double totalGst;

        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

        public int getTotalOrders() { return totalOrders; }
        public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

        public double getAvgOrderValue() { return avgOrderValue; }
        public void setAvgOrderValue(double avgOrderValue) { this.avgOrderValue = avgOrderValue; }

        public double getTotalDiscount() { return totalDiscount; }
        public void setTotalDiscount(double totalDiscount) { this.totalDiscount = totalDiscount; }

        public double getTotalGst() { return totalGst; }
        public void setTotalGst(double totalGst) { this.totalGst = totalGst; }
    }

    /**
     * DTO for Top Selling Products.
     */
    public static class TopProduct {
        private int productId;
        private String productName;
        private String barcode;
        private int totalQuantitySold;
        private double totalRevenue;

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getBarcode() { return barcode; }
        public void setBarcode(String barcode) { this.barcode = barcode; }

        public int getTotalQuantitySold() { return totalQuantitySold; }
        public void setTotalQuantitySold(int totalQuantitySold) { this.totalQuantitySold = totalQuantitySold; }

        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
    }

    /**
     * DTO for Daily Sales Trends.
     */
    public static class DailyTrend {
        private String date;
        private int orderCount;
        private double totalRevenue;

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public int getOrderCount() { return orderCount; }
        public void setOrderCount(int orderCount) { this.orderCount = orderCount; }

        public int getTransactionCount() { return orderCount; }
        public void setTransactionCount(int transactionCount) { this.orderCount = transactionCount; }

        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
    }

    /**
     * DTO for Payment Mode Breakdown.
     */
    public static class PaymentBreakdown {
        private String paymentMode;
        private int orderCount;
        private double totalAmount;

        public String getPaymentMode() { return paymentMode; }
        public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

        public int getOrderCount() { return orderCount; }
        public void setOrderCount(int orderCount) { this.orderCount = orderCount; }

        public int getTransactionCount() { return orderCount; }
        public void setTransactionCount(int transactionCount) { this.orderCount = transactionCount; }

        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    }

    /**
     * Retrieves filtered sales transactions with complete customer, cashier, and line item details.
     */
    public List<Sale> getFilteredSales(String startDate, String endDate, String paymentMode, Integer customerId) {
        List<Sale> sales = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT s.id, s.invoice_number, s.sale_date, s.discount, s.gst, s.total_amount, s.payment_mode, " +
            "s.customer_id, s.cashier_id, c.name AS customer_name, c.mobile AS customer_mobile, a.full_name AS cashier_name " +
            "FROM sales s " +
            "LEFT JOIN customers c ON s.customer_id = c.id " +
            "LEFT JOIN admins a ON s.cashier_id = a.id " +
            "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND s.sale_date >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND s.sale_date <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        if (paymentMode != null && !paymentMode.trim().isEmpty() && !"ALL".equalsIgnoreCase(paymentMode.trim())) {
            sql.append("AND s.payment_mode = ? ");
            params.add(paymentMode.trim());
        }

        if (customerId != null && customerId > 0) {
            sql.append("AND s.customer_id = ? ");
            params.add(customerId);
        }

        sql.append("ORDER BY s.sale_date DESC");

        String itemSql = "SELECT si.id, si.sale_id, si.product_id, si.quantity, si.selling_price, " +
                         "p.name AS product_name, p.barcode " +
                         "FROM sale_items si " +
                         "LEFT JOIN products p ON si.product_id = p.id " +
                         "WHERE si.sale_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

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

                    int custId = rs.getInt("customer_id");
                    s.setCustomerId(rs.wasNull() ? null : custId);

                    int cashId = rs.getInt("cashier_id");
                    s.setCashierId(rs.wasNull() ? null : cashId);

                    s.setCustomerName(rs.getString("customer_name"));
                    s.setCustomerMobile(rs.getString("customer_mobile"));
                    s.setCashierName(rs.getString("cashier_name"));

                    // Fetch Line Items
                    try (PreparedStatement psItem = conn.prepareStatement(itemSql)) {
                        psItem.setInt(1, s.getId());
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

                    sales.add(s);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ReportDAO.getFilteredSales: " + e.getMessage());
        }
        return sales;
    }

    /**
     * Calculates summary financial metrics for the specified filter criteria.
     */
    public ReportSummary getReportSummary(String startDate, String endDate, String paymentMode, Integer customerId) {
        ReportSummary summary = new ReportSummary();
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) AS total_orders, " +
            "COALESCE(SUM(total_amount), 0.00) AS total_revenue, " +
            "COALESCE(SUM(discount), 0.00) AS total_discount, " +
            "COALESCE(SUM(gst), 0.00) AS total_gst " +
            "FROM sales WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND sale_date >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND sale_date <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        if (paymentMode != null && !paymentMode.trim().isEmpty() && !"ALL".equalsIgnoreCase(paymentMode.trim())) {
            sql.append("AND payment_mode = ? ");
            params.add(paymentMode.trim());
        }

        if (customerId != null && customerId > 0) {
            sql.append("AND customer_id = ? ");
            params.add(customerId);
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int totalOrders = rs.getInt("total_orders");
                    double totalRevenue = rs.getDouble("total_revenue");
                    double totalDiscount = rs.getDouble("total_discount");
                    double totalGst = rs.getDouble("total_gst");

                    summary.setTotalOrders(totalOrders);
                    summary.setTotalRevenue(totalRevenue);
                    summary.setTotalDiscount(totalDiscount);
                    summary.setTotalGst(totalGst);
                    summary.setAvgOrderValue(totalOrders > 0 ? (totalRevenue / totalOrders) : 0.00);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ReportDAO.getReportSummary: " + e.getMessage());
        }
        return summary;
    }

    /**
     * Retrieves top-selling products by quantity and revenue generated.
     */
    public List<TopProduct> getTopSellingProducts(String startDate, String endDate, int limit) {
        List<TopProduct> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT si.product_id, p.name AS product_name, p.barcode, " +
            "SUM(si.quantity) AS total_qty, " +
            "SUM(si.quantity * si.selling_price) AS total_rev " +
            "FROM sale_items si " +
            "JOIN sales s ON si.sale_id = s.id " +
            "LEFT JOIN products p ON si.product_id = p.id " +
            "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND s.sale_date >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND s.sale_date <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        sql.append("GROUP BY si.product_id, p.name, p.barcode ORDER BY total_qty DESC LIMIT ?");
        params.add(limit <= 0 ? 5 : limit);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TopProduct tp = new TopProduct();
                    tp.setProductId(rs.getInt("product_id"));
                    tp.setProductName(rs.getString("product_name"));
                    tp.setBarcode(rs.getString("barcode"));
                    tp.setTotalQuantitySold(rs.getInt("total_qty"));
                    tp.setTotalRevenue(rs.getDouble("total_rev"));
                    list.add(tp);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ReportDAO.getTopSellingProducts: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves daily revenue and order counts for trend line chart.
     */
    public List<DailyTrend> getDailySalesTrend(String startDate, String endDate) {
        List<DailyTrend> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT DATE(sale_date) AS sale_day, COUNT(*) AS order_cnt, SUM(total_amount) AS daily_rev " +
            "FROM sales WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND sale_date >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND sale_date <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        sql.append("GROUP BY DATE(sale_date) ORDER BY sale_day ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DailyTrend dt = new DailyTrend();
                    dt.setDate(rs.getString("sale_day"));
                    dt.setOrderCount(rs.getInt("order_cnt"));
                    dt.setTotalRevenue(rs.getDouble("daily_rev"));
                    list.add(dt);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ReportDAO.getDailySalesTrend: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves breakdown of revenue by payment mode (Cash, Card, UPI, etc.).
     */
    public List<PaymentBreakdown> getPaymentModeBreakdown(String startDate, String endDate) {
        List<PaymentBreakdown> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT payment_mode, COUNT(*) AS order_cnt, SUM(total_amount) AS total_amt " +
            "FROM sales WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND sale_date >= ? ");
            params.add(startDate.trim() + " 00:00:00");
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND sale_date <= ? ");
            params.add(endDate.trim() + " 23:59:59");
        }

        sql.append("GROUP BY payment_mode ORDER BY total_amt DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PaymentBreakdown pb = new PaymentBreakdown();
                    pb.setPaymentMode(rs.getString("payment_mode"));
                    pb.setOrderCount(rs.getInt("order_cnt"));
                    pb.setTotalAmount(rs.getDouble("total_amt"));
                    list.add(pb);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in ReportDAO.getPaymentModeBreakdown: " + e.getMessage());
        }
        return list;
    }
}
