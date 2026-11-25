package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.CategoryDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Category;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Controller handling requests for Category Management (CRUD).
 * Strictly restricted to SUPER_ADMIN.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "CategoryServlet", urlPatterns = {"/categories"})
public class CategoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CategoryDAO categoryDAO = new CategoryDAO();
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

        List<Category> categories = categoryDAO.getAll();
        request.setAttribute("categories", categories);
        request.setAttribute("activePage", "categories");

        request.getRequestDispatcher("/WEB-INF/views/categories.jsp").forward(request, response);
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
            response.sendRedirect(request.getContextPath() + "/categories");
            return;
        }

        try {
            switch (action) {
                case "add":
                    handleAddCategory(request, session, currentAdmin);
                    break;
                case "update":
                    handleUpdateCategory(request, session, currentAdmin);
                    break;
                case "delete":
                    handleDeleteCategory(request, session, currentAdmin);
                    break;
                default:
                    session.setAttribute("toastMessage", "Invalid action performed.");
                    session.setAttribute("toastType", "warning");
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in CategoryServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred: " + e.getMessage());
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/categories");
    }

    private void handleAddCategory(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Category name is required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        name = name.trim();

        if (categoryDAO.isNameExists(name, 0)) {
            session.setAttribute("toastMessage", "Category '" + name + "' already exists.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Category category = new Category(0, name, description != null ? description.trim() : "");
        if (categoryDAO.insert(category)) {
            auditLogDAO.logAction(currentAdmin.getId(), "CATEGORY_CREATED", "categories", 0, 
                "Super Admin '" + currentAdmin.getUsername() + "' created category: '" + name + "'");

            session.setAttribute("toastMessage", "Category '" + name + "' added successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to add category.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleUpdateCategory(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (idStr == null || name == null || name.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Invalid data provided for update.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        name = name.trim();

        if (categoryDAO.isNameExists(name, id)) {
            session.setAttribute("toastMessage", "Another category with name '" + name + "' already exists.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Category category = new Category(id, name, description != null ? description.trim() : "");
        if (categoryDAO.update(category)) {
            auditLogDAO.logAction(currentAdmin.getId(), "CATEGORY_UPDATED", "categories", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' updated category ID " + id + ": '" + name + "'");

            session.setAttribute("toastMessage", "Category updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update category.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleDeleteCategory(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            session.setAttribute("toastMessage", "Category ID not specified for deletion.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        if (categoryDAO.delete(id)) {
            auditLogDAO.logAction(currentAdmin.getId(), "CATEGORY_DELETED", "categories", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' deleted category ID " + id);

            session.setAttribute("toastMessage", "Category deleted successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to delete category.");
            session.setAttribute("toastType", "danger");
        }
    }
}
