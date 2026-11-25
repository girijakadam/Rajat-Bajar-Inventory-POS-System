package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.InventoryLogDAO;
import com.bajarmart.dao.ProductDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.InventoryLog;
import com.bajarmart.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Servlet Controller for managing Inventory Logs, Stock Ins, Stock Outs, and Stock Adjustments.
 * Strictly restricted to SUPER_ADMIN.
 * 
 * @author Bajar Mart Team
 */
@WebServlet("/inventory")
public class InventoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final InventoryLogDAO inventoryLogDAO = new InventoryLogDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Administrator privileges required.");
            return;
        }

        // Extract query parameters for filtering
        String prodIdStr = request.getParameter("productId");
        String type = request.getParameter("type");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        Integer productId = null;
        if (prodIdStr != null && !prodIdStr.trim().isEmpty()) {
            try {
                productId = Integer.parseInt(prodIdStr.trim());
            } catch (NumberFormatException ignored) {}
        }

        // Retrieve filtered logs and products list
        List<InventoryLog> logs = inventoryLogDAO.filterLogs(productId, type, startDate, endDate);
        List<Product> products = productDAO.getAll();

        // Calculate KPI summary stats
        int totalMovements = inventoryLogDAO.getTotalMovementsCount();
        int stockInCount = inventoryLogDAO.getTotalStockInCount();
        int stockOutCount = inventoryLogDAO.getTotalStockOutCount();
        int adjustmentCount = inventoryLogDAO.getTotalAdjustmentCount();

        // Pass attributes to JSP
        request.setAttribute("logs", logs);
        request.setAttribute("products", products);
        request.setAttribute("totalMovements", totalMovements);
        request.setAttribute("stockInCount", stockInCount);
        request.setAttribute("stockOutCount", stockOutCount);
        request.setAttribute("adjustmentCount", adjustmentCount);

        request.setAttribute("selectedProductId", productId);
        request.setAttribute("selectedType", (type != null) ? type.trim() : "ALL");
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        request.setAttribute("activePage", "inventory");

        request.getRequestDispatcher("/WEB-INF/views/inventory.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Unauthorized: Super Administrator privileges required.");
            return;
        }

        String action = request.getParameter("action");
        if ("adjustStock".equalsIgnoreCase(action)) {
            handleAdjustStock(request, session, currentAdmin);
        } else {
            session.setAttribute("toastMessage", "Invalid inventory operation requested.");
            session.setAttribute("toastType", "warning");
        }

        response.sendRedirect(request.getContextPath() + "/inventory");
    }

    private void handleAdjustStock(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String productIdStr = request.getParameter("productId");
        String adjustmentType = request.getParameter("type");
        String quantityStr = request.getParameter("quantity");
        String remarks = request.getParameter("remarks");

        if (productIdStr == null || adjustmentType == null || quantityStr == null) {
            session.setAttribute("toastMessage", "All fields are required for stock adjustments.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int productId;
        int qty;
        try {
            productId = Integer.parseInt(productIdStr.trim());
            qty = Integer.parseInt(quantityStr.trim());
        } catch (NumberFormatException e) {
            session.setAttribute("toastMessage", "Invalid product ID or quantity entered.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (qty < 0) {
            session.setAttribute("toastMessage", "Quantity must be non-negative.");
            session.setAttribute("toastType", "warning");
            return;
        }

        Product product = productDAO.getById(productId);
        if (product == null) {
            session.setAttribute("toastMessage", "Selected product does not exist.");
            session.setAttribute("toastType", "danger");
            return;
        }

        boolean success = false;
        if ("STOCK_IN".equalsIgnoreCase(adjustmentType)) {
            success = inventoryLogDAO.recordStockIn(productId, qty, remarks != null ? remarks.trim() : "Stock Added");
        } else if ("STOCK_OUT".equalsIgnoreCase(adjustmentType)) {
            success = inventoryLogDAO.recordStockOut(productId, qty, remarks != null ? remarks.trim() : "Stock Removed");
        } else if ("ADJUSTMENT".equalsIgnoreCase(adjustmentType)) {
            success = inventoryLogDAO.recordAdjustment(productId, qty, remarks != null ? remarks.trim() : "Stock Adjusted");
        }

        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "INVENTORY_ADJUSTED", "products", productId, 
                "Super Admin '" + currentAdmin.getUsername() + "' updated inventory for '" + product.getName() + "' (Operation: " + adjustmentType + ", Qty/Target: " + qty + ")");

            session.setAttribute("toastMessage", "Inventory updated successfully for '" + product.getName() + "'!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update inventory. Please verify that stock removal does not exceed available stock.");
            session.setAttribute("toastType", "danger");
        }
    }
}
