package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.ReportDAO;
import com.bajarmart.dao.SaleDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.AuditLog;
import com.bajarmart.model.Role;
import com.bajarmart.model.Sale;
import com.bajarmart.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Controller handling requests to the Dashboard.
 * Delivers tailored views and metrics based on Role:
 * - SUPER_ADMIN: Full system control, inventory, accounts, revenue, and security activities.
 * - CASHIER: POS billing shortcuts, today's cashier sales, today's invoices, and recent transactions.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;

        if (currentAdmin == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int totalProducts = 0;
        int totalCategories = 0;
        int totalSuppliers = 0;
        int totalCustomers = 0;
        int totalAdmins = 0;
        int totalCashiers = 0;
        int totalSalesCount = 0;
        double todaySales = 0.0;
        int todayInvoicesCount = 0;
        double monthlyRevenue = 0.0;
        double totalRevenue = 0.0;
        int lowStockCount = 0;

        try (Connection conn = DBConnection.getConnection()) {
            
            // Total Products
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalProducts = rs.getInt(1);
            }

            // Total Categories
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM categories");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalCategories = rs.getInt(1);
            }

            // Total Suppliers
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM suppliers");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalSuppliers = rs.getInt(1);
            }

            // Total Customers
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM customers");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalCustomers = rs.getInt(1);
            }

            // Total Super Admins
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM admins WHERE role = 'SUPER_ADMIN'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalAdmins = rs.getInt(1);
            }

            // Total Cashiers (CASHIER or legacy ADMIN)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM admins WHERE role IN ('CASHIER', 'ADMIN')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalCashiers = rs.getInt(1);
            }

            // Total Sales Count
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM sales");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalSalesCount = rs.getInt(1);
            }

            // Today's Sales & Invoices Count
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(total_amount), 0), COUNT(*) FROM sales WHERE DATE(sale_date) = CURRENT_DATE");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    todaySales = rs.getDouble(1);
                    todayInvoicesCount = rs.getInt(2);
                }
            }

            // Monthly Revenue
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(total_amount), 0) FROM sales WHERE MONTH(sale_date) = MONTH(CURRENT_DATE) AND YEAR(sale_date) = YEAR(CURRENT_DATE)");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) monthlyRevenue = rs.getDouble(1);
            }

            // Total All-Time Revenue
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(total_amount), 0) FROM sales");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalRevenue = rs.getDouble(1);
            }

            // Low Stock Products (< 10)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products WHERE quantity < 10");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lowStockCount = rs.getInt(1);
            }

        } catch (Exception e) {
            System.err.println("Error fetching dashboard statistics: " + e.getMessage());
        }

        // Set common attributes
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("totalCategories", totalCategories);
        request.setAttribute("totalSuppliers", totalSuppliers);
        request.setAttribute("totalCustomers", totalCustomers);
        request.setAttribute("totalAdmins", totalAdmins);
        request.setAttribute("totalCashiers", totalCashiers);
        request.setAttribute("totalSalesCount", totalSalesCount);
        request.setAttribute("todaySales", todaySales);
        request.setAttribute("todayInvoicesCount", todayInvoicesCount);
        request.setAttribute("monthlyRevenue", monthlyRevenue);
        request.setAttribute("totalRevenue", totalRevenue);
        request.setAttribute("lowStockCount", lowStockCount);
        request.setAttribute("activePage", "dashboard");

        // Guarantee role synchronization for dashboard view rendering
        String roleName = currentAdmin.isSuperAdmin() ? Role.SUPER_ADMIN.name() : Role.CASHIER.name();
        session.setAttribute("role", roleName);
        request.setAttribute("isSuperAdmin", currentAdmin.isSuperAdmin());

        if (currentAdmin.isSuperAdmin()) {
            // Super Admin gets recent system and security audit activities
            List<AuditLog> allLogs = auditLogDAO.getAll();
            List<AuditLog> recentActivities = (allLogs.size() > 10) ? allLogs.subList(0, 10) : allLogs;
            request.setAttribute("recentActivities", recentActivities);
        } else {
            // Cashier gets recent sales transactions & payment breakdown
            List<Sale> allSales = saleDAO.getAllSales();
            List<Sale> recentSales = (allSales.size() > 8) ? allSales.subList(0, 8) : allSales;
            request.setAttribute("recentSales", recentSales);

            List<ReportDAO.PaymentBreakdown> paymentBreakdown = reportDAO.getPaymentModeBreakdown(null, null);
            request.setAttribute("paymentBreakdown", paymentBreakdown);
        }

        // Forward to tailored dashboard view
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
