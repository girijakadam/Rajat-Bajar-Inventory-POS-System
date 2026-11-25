package com.bajarmart.controller;

import com.bajarmart.dao.CustomerDAO;
import com.bajarmart.model.Customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Controller handling requests for Customer Management (CRUD).
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "CustomerServlet", urlPatterns = {"/customers"})
public class CustomerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        List<Customer> customers = customerDAO.getAll();
        request.setAttribute("customers", customers);

        request.getRequestDispatcher("/WEB-INF/views/customers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/customers");
            return;
        }

        try {
            switch (action) {
                case "add":
                    handleAddCustomer(request, session);
                    break;
                case "update":
                    handleUpdateCustomer(request, session);
                    break;
                case "delete":
                    handleDeleteCustomer(request, session);
                    break;
                default:
                    session.setAttribute("toastMessage", "Invalid action performed.");
                    session.setAttribute("toastType", "warning");
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in CustomerServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred.");
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/customers");
    }

    private void handleAddCustomer(HttpServletRequest request, HttpSession session) {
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

        if (customerDAO.insert(customer) > 0) {
            session.setAttribute("toastMessage", "Customer '" + name + "' registered successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to register customer.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleUpdateCustomer(HttpServletRequest request, HttpSession session) {
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String mobile = request.getParameter("mobile");
        String email = request.getParameter("email");

        if (idStr == null || name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Customer name is required for update.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        name = name.trim();
        mobile = (mobile != null) ? mobile.trim() : "";
        email = (email != null) ? email.trim() : "";

        if (!mobile.isEmpty() && customerDAO.isMobileExists(mobile, id)) {
            session.setAttribute("toastMessage", "Another customer is registered with mobile '" + mobile + "'.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Customer customer = new Customer(id, name, mobile, email);

        if (customerDAO.update(customer)) {
            session.setAttribute("toastMessage", "Customer details updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update customer details.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleDeleteCustomer(HttpServletRequest request, HttpSession session) {
        Object adminObj = session.getAttribute("admin");
        if (!(adminObj instanceof com.bajarmart.model.Admin) || !((com.bajarmart.model.Admin) adminObj).isSuperAdmin()) {
            session.setAttribute("toastMessage", "Permission Denied: Only Super Administrator can delete customer records.");
            session.setAttribute("toastType", "danger");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Customer ID not specified for deletion.");
            session.setAttribute("toastType", "warning");
            return;
        }

        try {
            int id = Integer.parseInt(idStr.trim());
            if (customerDAO.delete(id)) {
                session.setAttribute("toastMessage", "Customer deleted successfully!");
                session.setAttribute("toastType", "success");
            } else {
                session.setAttribute("toastMessage", "Failed to delete customer.");
                session.setAttribute("toastType", "danger");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("toastMessage", "Invalid customer ID format.");
            session.setAttribute("toastType", "danger");
        }
    }
}
