package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.SupplierDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Supplier;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Controller handling requests for Supplier Management (CRUD).
 * Strictly restricted to SUPER_ADMIN.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "SupplierServlet", urlPatterns = {"/suppliers"})
public class SupplierServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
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

        List<Supplier> suppliers = supplierDAO.getAll();
        request.setAttribute("suppliers", suppliers);
        request.setAttribute("activePage", "suppliers");

        request.getRequestDispatcher("/WEB-INF/views/suppliers.jsp").forward(request, response);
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
            response.sendRedirect(request.getContextPath() + "/suppliers");
            return;
        }

        try {
            switch (action) {
                case "add":
                    handleAddSupplier(request, session, currentAdmin);
                    break;
                case "update":
                    handleUpdateSupplier(request, session, currentAdmin);
                    break;
                case "delete":
                    handleDeleteSupplier(request, session, currentAdmin);
                    break;
                default:
                    session.setAttribute("toastMessage", "Invalid action performed.");
                    session.setAttribute("toastType", "warning");
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in SupplierServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred: " + e.getMessage());
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/suppliers");
    }

    private void handleAddSupplier(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String name = request.getParameter("name");
        String contactPerson = request.getParameter("contactPerson");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");

        if (name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Supplier company name is required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        name = name.trim();
        Supplier supplier = new Supplier(0, name, 
                contactPerson != null ? contactPerson.trim() : "",
                phone != null ? phone.trim() : "",
                email != null ? email.trim() : "",
                address != null ? address.trim() : "");

        if (supplierDAO.insert(supplier)) {
            auditLogDAO.logAction(currentAdmin.getId(), "SUPPLIER_CREATED", "suppliers", 0, 
                "Super Admin '" + currentAdmin.getUsername() + "' added supplier: '" + name + "'");

            session.setAttribute("toastMessage", "Supplier '" + name + "' added successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to add supplier.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleUpdateSupplier(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String contactPerson = request.getParameter("contactPerson");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");

        if (idStr == null || name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Invalid data provided for update.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        name = name.trim();
        Supplier supplier = new Supplier(id, name,
                contactPerson != null ? contactPerson.trim() : "",
                phone != null ? phone.trim() : "",
                email != null ? email.trim() : "",
                address != null ? address.trim() : "");

        if (supplierDAO.update(supplier)) {
            auditLogDAO.logAction(currentAdmin.getId(), "SUPPLIER_UPDATED", "suppliers", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' updated supplier ID " + id + ": '" + name + "'");

            session.setAttribute("toastMessage", "Supplier updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update supplier.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleDeleteSupplier(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            session.setAttribute("toastMessage", "Supplier ID not specified for deletion.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        if (supplierDAO.delete(id)) {
            auditLogDAO.logAction(currentAdmin.getId(), "SUPPLIER_DELETED", "suppliers", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' deleted supplier ID " + id);

            session.setAttribute("toastMessage", "Supplier deleted successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to delete supplier.");
            session.setAttribute("toastType", "danger");
        }
    }
}
