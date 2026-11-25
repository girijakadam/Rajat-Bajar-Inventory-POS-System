package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.model.Admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet handling Admin Logout, audit logging, and complete session invalidation.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object adminObj = session.getAttribute("admin");
            if (adminObj instanceof Admin) {
                Admin admin = (Admin) adminObj;
                auditLogDAO.logAction(admin.getId(), "LOGOUT", "admins", admin.getId(), 
                    "Admin '" + admin.getUsername() + "' (" + admin.getFullName() + ") logged out.");
            }
            session.invalidate(); // Invalidate session completely
        }

        // Redirect back to login page
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}
