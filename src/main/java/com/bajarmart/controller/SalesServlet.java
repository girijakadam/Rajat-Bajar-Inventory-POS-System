package com.bajarmart.controller;

import com.bajarmart.dao.CustomerDAO;
import com.bajarmart.dao.ProductDAO;
import com.bajarmart.dao.SaleDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Customer;
import com.bajarmart.model.Product;
import com.bajarmart.model.Sale;
import com.bajarmart.model.SaleItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling requests for POS Billing & Sales transactions.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "SalesServlet", urlPatterns = {"/sales"})
public class SalesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final SaleDAO saleDAO = new SaleDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String invoiceIdStr = request.getParameter("invoiceId");
        if (invoiceIdStr != null && !invoiceIdStr.trim().isEmpty()) {
            try {
                int invoiceId = Integer.parseInt(invoiceIdStr.trim());
                Sale completedSale = saleDAO.getSaleById(invoiceId);
                request.setAttribute("completedSale", completedSale);
            } catch (NumberFormatException e) {
                System.err.println("Invalid invoice ID parameter: " + invoiceIdStr);
            }
        }

        // Fetch products, customers, and recent sales for POS view
        List<Product> products = productDAO.getAll();
        List<Customer> customers = customerDAO.getAll();
        List<Sale> salesHistory = saleDAO.getAllSales();

        request.setAttribute("products", products);
        request.setAttribute("customers", customers);
        request.setAttribute("salesHistory", salesHistory);

        // Forward to POS Terminal view
        request.getRequestDispatcher("/WEB-INF/views/sales.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/sales");
            return;
        }

        try {
            if ("checkout".equalsIgnoreCase(action)) {
                handleCheckout(request, response, session);
                return;
            } else if ("addCustomer".equalsIgnoreCase(action)) {
                handleQuickAddCustomer(request, session);
            } else {
                session.setAttribute("toastMessage", "Invalid action performed.");
                session.setAttribute("toastType", "warning");
            }
        } catch (Exception e) {
            System.err.println("Error in SalesServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred during sale processing.");
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/sales");
    }

    private void handleCheckout(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws IOException {
        
        String customerIdStr = request.getParameter("customerId");
        String paymentMode = request.getParameter("paymentMode");
        String discountStr = request.getParameter("discount");
        String gstStr = request.getParameter("gst");
        String totalAmountStr = request.getParameter("totalAmount");

        String[] productIds = request.getParameterValues("productId[]");
        String[] quantities = request.getParameterValues("quantity[]");
        String[] sellingPrices = request.getParameterValues("sellingPrice[]");

        if (productIds == null || productIds.length == 0) {
            session.setAttribute("toastMessage", "Cannot process checkout with an empty cart.");
            session.setAttribute("toastType", "warning");
            response.sendRedirect(request.getContextPath() + "/sales");
            return;
        }

        Integer customerId = null;
        if (customerIdStr != null && !customerIdStr.trim().isEmpty()) {
            try {
                int cid = Integer.parseInt(customerIdStr.trim());
                if (cid > 0) customerId = cid;
            } catch (NumberFormatException ignored) {}
        }

        Integer cashierId = null;
        Object adminObj = session.getAttribute("admin");
        if (adminObj instanceof com.bajarmart.model.Admin) {
            cashierId = ((com.bajarmart.model.Admin) adminObj).getId();
        }

        double discount = parseDouble(discountStr, 0.0);
        double gst = parseDouble(gstStr, 0.0);
        double totalAmount = parseDouble(totalAmountStr, 0.0);
        if (paymentMode == null || paymentMode.trim().isEmpty()) {
            paymentMode = "Cash";
        }

        Sale sale = new Sale();
        sale.setDiscount(discount);
        sale.setGst(gst);
        sale.setTotalAmount(totalAmount);
        sale.setPaymentMode(paymentMode.trim());
        sale.setCustomerId(customerId);
        sale.setCashierId(cashierId);

        List<SaleItem> items = new ArrayList<>();
        for (int i = 0; i < productIds.length; i++) {
            int prodId = Integer.parseInt(productIds[i].trim());
            int qty = Integer.parseInt(quantities[i].trim());
            double price = Double.parseDouble(sellingPrices[i].trim());

            SaleItem item = new SaleItem();
            item.setProductId(prodId);
            item.setQuantity(qty);
            item.setSellingPrice(price);
            items.add(item);
        }

        boolean success = saleDAO.processCheckout(sale, items);
        if (success) {
            session.setAttribute("toastMessage", "Sale #" + sale.getInvoiceNumber() + " processed successfully!");
            session.setAttribute("toastType", "success");
            // Redirect with invoice ID so print modal opens automatically
            response.sendRedirect(request.getContextPath() + "/sales?invoiceId=" + sale.getId());
        } else {
            session.setAttribute("toastMessage", "Checkout failed! Please check product stock availability.");
            session.setAttribute("toastType", "danger");
            response.sendRedirect(request.getContextPath() + "/sales");
        }
    }

    private void handleQuickAddCustomer(HttpServletRequest request, HttpSession session) {
        String name = request.getParameter("name");
        String mobile = request.getParameter("mobile");
        String email = request.getParameter("email");

        if (name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Customer name is required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        name = name.trim();
        mobile = (mobile != null) ? mobile.trim() : "";
        email = (email != null) ? email.trim() : "";

        if (!mobile.isEmpty() && customerDAO.isMobileExists(mobile, 0)) {
            session.setAttribute("toastMessage", "Customer with mobile '" + mobile + "' already exists.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Customer customer = new Customer(0, name, mobile, email);
        int generatedId = customerDAO.insert(customer);
        if (generatedId > 0) {
            session.setAttribute("toastMessage", "Customer '" + name + "' added successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to add customer.");
            session.setAttribute("toastType", "danger");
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
}
