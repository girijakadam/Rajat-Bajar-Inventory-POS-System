package com.bajarmart.controller;

import com.bajarmart.dao.AdminDAO;
import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Role;
import com.bajarmart.util.PasswordHasher;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet handling First-Time Super Administrator Setup.
 * Initializes the root SUPER_ADMIN account when no administrator exists in the database.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "SetupServlet", urlPatterns = {"/setup"})
public class SetupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AdminDAO adminDAO = new AdminDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // If an admin already exists, setup is disabled -> redirect to login
        if (adminDAO.getAdminCount() > 0) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Forward to Setup page
        request.getRequestDispatcher("/WEB-INF/views/setup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Guard: Prevent setup if admin already exists
        if (adminDAO.getAdminCount() > 0) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String username = request.getParameter("username");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Validate non-empty fields
        if (username == null || username.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty() ||
            password == null || password.isEmpty()) {

            request.setAttribute("error", "Username, Full Name, and Password are required for Super Administrator setup.");
            request.getRequestDispatcher("/WEB-INF/views/setup.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Password and Confirm Password do not match.");
            request.getRequestDispatcher("/WEB-INF/views/setup.jsp").forward(request, response);
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters long.");
            request.getRequestDispatcher("/WEB-INF/views/setup.jsp").forward(request, response);
            return;
        }

        username = username.trim().toLowerCase();
        fullName = fullName.trim();
        email = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : null;
        phone = (phone != null && !phone.trim().isEmpty()) ? phone.trim() : null;

        // Hash password using BCrypt
        String passwordHash = PasswordHasher.hashPassword(password);
        
        // Initial setup account is always SUPER_ADMIN
        Admin admin = new Admin(0, username, passwordHash, fullName, email, phone, Role.SUPER_ADMIN.name(), "ACTIVE");

        int adminId = adminDAO.insertWithGeneratedId(admin);
        if (adminId > 0) {
            // Record audit log
            auditLogDAO.logAction(adminId, "SUPER_ADMIN_SETUP", "admins", adminId, 
                "First-Time Super Administrator Setup completed for '" + username + "' (" + fullName + ")");

            HttpSession session = request.getSession(true);
            session.setAttribute("toastMessage", "Super Administrator setup completed successfully! Please sign in.");
            session.setAttribute("toastType", "success");

            response.sendRedirect(request.getContextPath() + "/login");
        } else {
            request.setAttribute("error", "Failed to create Super Administrator account due to a database error. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/setup.jsp").forward(request, response);
        }
    }
}
