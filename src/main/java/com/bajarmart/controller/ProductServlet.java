package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.CategoryDAO;
import com.bajarmart.dao.ProductDAO;
import com.bajarmart.dao.SupplierDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Category;
import com.bajarmart.model.Product;
import com.bajarmart.model.Supplier;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Controller handling requests for Product Management (CRUD).
 * Strictly restricted to SUPER_ADMIN.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "ProductServlet", urlPatterns = {"/products"})
public class ProductServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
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

        String filter = request.getParameter("filter");
        List<Product> products;

        if ("low_stock".equalsIgnoreCase(filter)) {
            products = productDAO.getLowStock();
            request.setAttribute("isLowStockFilter", true);
        } else {
            products = productDAO.getAll();
            request.setAttribute("isLowStockFilter", false);
        }

        // Fetch categories and suppliers for dropdowns in modals
        List<Category> categories = categoryDAO.getAll();
        List<Supplier> suppliers = supplierDAO.getAll();

        request.setAttribute("products", products);
        request.setAttribute("categories", categories);
        request.setAttribute("suppliers", suppliers);
        request.setAttribute("activePage", "products");

        // Forward to the products management page
        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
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
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            switch (action) {
                case "add":
                    handleAddProduct(request, session, currentAdmin);
                    break;
                case "update":
                    handleUpdateProduct(request, session, currentAdmin);
                    break;
                case "delete":
                    handleDeleteProduct(request, session, currentAdmin);
                    break;
                default:
                    session.setAttribute("toastMessage", "Invalid action performed.");
                    session.setAttribute("toastType", "warning");
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in ProductServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred: " + e.getMessage());
            session.setAttribute("toastType", "danger");
        }

        // Redirect back to GET list page to prevent form resubmission
        response.sendRedirect(request.getContextPath() + "/products");
    }

    private void handleAddProduct(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String barcode = request.getParameter("barcode");
        String name = request.getParameter("name");
        String categoryIdStr = request.getParameter("categoryId");
        String brand = request.getParameter("brand");
        String purchasePriceStr = request.getParameter("purchasePrice");
        String sellingPriceStr = request.getParameter("sellingPrice");
        String quantityStr = request.getParameter("quantity");
        String expiryDateStr = request.getParameter("expiryDate");
        String supplierIdStr = request.getParameter("supplierId");
        String description = request.getParameter("description");

        if (barcode == null || barcode.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Product barcode and name are required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        barcode = barcode.trim();
        name = name.trim();

        if (productDAO.isBarcodeExists(barcode, 0)) {
            session.setAttribute("toastMessage", "Product with barcode '" + barcode + "' already exists.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Integer categoryId = parseInteger(categoryIdStr);
        Integer supplierId = parseInteger(supplierIdStr);
        double purchasePrice = parseDouble(purchasePriceStr, 0.0);
        double sellingPrice = parseDouble(sellingPriceStr, 0.0);
        int quantity = parseInt(quantityStr, 0);
        Date expiryDate = parseDate(expiryDateStr);

        Product product = new Product(0, barcode, name, categoryId, brand != null ? brand.trim() : "",
                purchasePrice, sellingPrice, quantity, expiryDate, supplierId,
                description != null ? description.trim() : "");

        if (productDAO.insert(product)) {
            Product inserted = productDAO.getByBarcode(barcode);
            int prodId = (inserted != null) ? inserted.getId() : 0;
            auditLogDAO.logAction(currentAdmin.getId(), "PRODUCT_CREATED", "products", prodId, 
                "Super Admin '" + currentAdmin.getUsername() + "' added new product: '" + name + "' (Barcode: " + barcode + ", Qty: " + quantity + ", Price: ₹" + sellingPrice + ")");

            session.setAttribute("toastMessage", "Product '" + name + "' added successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to add product.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleUpdateProduct(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String barcode = request.getParameter("barcode");
        String name = request.getParameter("name");
        String categoryIdStr = request.getParameter("categoryId");
        String brand = request.getParameter("brand");
        String purchasePriceStr = request.getParameter("purchasePrice");
        String sellingPriceStr = request.getParameter("sellingPrice");
        String quantityStr = request.getParameter("quantity");
        String expiryDateStr = request.getParameter("expiryDate");
        String supplierIdStr = request.getParameter("supplierId");
        String description = request.getParameter("description");

        if (idStr == null || barcode == null || barcode.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Invalid data provided for update.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        barcode = barcode.trim();
        name = name.trim();

        if (productDAO.isBarcodeExists(barcode, id)) {
            session.setAttribute("toastMessage", "Another product is registered with barcode '" + barcode + "'.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Integer categoryId = parseInteger(categoryIdStr);
        Integer supplierId = parseInteger(supplierIdStr);
        double purchasePrice = parseDouble(purchasePriceStr, 0.0);
        double sellingPrice = parseDouble(sellingPriceStr, 0.0);
        int quantity = parseInt(quantityStr, 0);
        Date expiryDate = parseDate(expiryDateStr);

        Product product = new Product(id, barcode, name, categoryId, brand != null ? brand.trim() : "",
                purchasePrice, sellingPrice, quantity, expiryDate, supplierId,
                description != null ? description.trim() : "");

        if (productDAO.update(product)) {
            auditLogDAO.logAction(currentAdmin.getId(), "PRODUCT_UPDATED", "products", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' updated product ID " + id + ": '" + name + "' (Price: ₹" + sellingPrice + ", Qty: " + quantity + ")");

            session.setAttribute("toastMessage", "Product updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update product.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleDeleteProduct(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            session.setAttribute("toastMessage", "Product ID not specified for deletion.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        Product prod = productDAO.getById(id);
        String prodName = (prod != null) ? prod.getName() : "ID " + id;

        if (productDAO.delete(id)) {
            auditLogDAO.logAction(currentAdmin.getId(), "PRODUCT_DELETED", "products", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' deleted product ID " + id + " ('" + prodName + "')");

            session.setAttribute("toastMessage", "Product deleted successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to delete product.");
            session.setAttribute("toastType", "danger");
        }
    }

    private Integer parseInteger(String val) {
        if (val == null || val.trim().isEmpty() || "0".equals(val.trim())) return null;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseInt(String val, int defaultVal) {
        if (val == null || val.trim().isEmpty()) return defaultVal;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private double parseDouble(String val, double defaultVal) {
        if (val == null || val.trim().isEmpty()) return defaultVal;
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private Date parseDate(String val) {
        if (val == null || val.trim().isEmpty()) return null;
        try {
            return Date.valueOf(val.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
