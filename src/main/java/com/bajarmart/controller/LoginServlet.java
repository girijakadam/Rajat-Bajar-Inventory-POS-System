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
 * Servlet handling Super Admin and Cashier Email-based Authentication, Role Verification,
 * and Session Management in Rajat Bajar IMS.
 * 
 * Strict Role Verification:
 * - The role selected on the login page is verified against the account's actual database role.
 * - Unauthorized role elevation is strictly prevented on the server side.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AdminDAO adminDAO = new AdminDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    public void init() throws ServletException {
        super.init();
        try {
            adminDAO.ensureDemoAccountsExist();
        } catch (Exception e) {
            System.err.println("Notice: Could not automatically seed demo accounts on servlet initialization: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        // Check if DB error occurred
        int adminCount = adminDAO.getAdminCount();
        if (adminDAO.getLastErrorMessage() != null) {
            request.setAttribute("error", "Database Connection Notice: " + adminDAO.getLastErrorMessage() + 
                ". Please ensure MySQL server is running on port 3306.");
            adminDAO.clearLastError();
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // Auto-seed recruiter demo accounts (demo.admin@rajatbajar.com & demo.cashier@rajatbajar.com)
        adminDAO.ensureDemoAccountsExist();

        // If no accounts exist at all, redirect to setup
        if (adminCount == 0) {
            response.sendRedirect(request.getContextPath() + "/setup");
            return;
        }

        // If already authenticated, redirect directly to dashboard
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("admin") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Forward to the redesigned login page
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String email = request.getParameter("email");
        if (email == null || email.trim().isEmpty()) {
            email = request.getParameter("username"); // fallback compatibility
        }
        String password = request.getParameter("password");
        String selectedRole = request.getParameter("role");

        // Input Validation
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Email address and password are required.");
            request.setAttribute("enteredEmail", email != null ? email.trim() : "");
            request.setAttribute("selectedRole", selectedRole != null ? selectedRole.trim() : "SUPER_ADMIN");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        email = email.trim();
        Admin user = adminDAO.getByEmailOrUsername(email);
        if (user == null) {
            // If demo accounts were not yet initialized in the database, seed them and retry lookup
            adminDAO.ensureDemoAccountsExist();
            user = adminDAO.getByEmailOrUsername(email);
        }

        // Check for database errors
        if (adminDAO.getLastErrorMessage() != null) {
            request.setAttribute("error", "Database Error: " + adminDAO.getLastErrorMessage());
            adminDAO.clearLastError();
            request.setAttribute("enteredEmail", email);
            request.setAttribute("selectedRole", selectedRole);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // Verify credentials with BCrypt
        if (user != null && PasswordHasher.checkPassword(password, user.getPasswordHash())) {

            // Automatic upgrade: If legacy password was stored in plain text, hash it now with BCrypt
            if (!user.getPasswordHash().startsWith("$2a$") && !user.getPasswordHash().startsWith("$2b$")) {
                adminDAO.updatePassword(user.getId(), PasswordHasher.hashPassword(password));
            }

            // 1. Account Status Guard
            if (!user.isActive()) {
                auditLogDAO.logAction(user.getId(), "LOGIN_BLOCKED", "admins", user.getId(), 
                    "Blocked login attempt for deactivated account: '" + user.getEmail() + "' (" + user.getRole() + ")");

                request.setAttribute("error", "Your account is currently DEACTIVATED. Please contact the Super Administrator.");
                request.setAttribute("enteredEmail", email);
                request.setAttribute("selectedRole", selectedRole);
                request.getRequestDispatcher("/index.jsp").forward(request, response);
                return;
            }

            // 2. Strict Role Verification Guard: Validate browser selection against actual database role
            if (selectedRole != null && !selectedRole.trim().isEmpty()) {
                String reqRole = selectedRole.trim().toUpperCase();
                boolean roleValid = false;

                if ("SUPER_ADMIN".equals(reqRole) && user.isSuperAdmin()) {
                    roleValid = true;
                } else if ("CASHIER".equals(reqRole) && user.isCashier()) {
                    roleValid = true;
                }

                if (!roleValid) {
                    auditLogDAO.logAction(user.getId(), "ROLE_MISMATCH_LOGIN_BLOCKED", "admins", user.getId(), 
                        "Role verification failed for '" + email + "'. Form selected: [" + reqRole + "], but actual DB role is: [" + user.getRole() + "].");

                    request.setAttribute("error", "Role Mismatch: This account is authorized as '" + user.getRoleDisplayName() + 
                                                 "'. Please select '" + user.getRoleDisplayName() + "' in the role dropdown to sign in.");
                    request.setAttribute("enteredEmail", email);
                    request.setAttribute("selectedRole", user.isSuperAdmin() ? "SUPER_ADMIN" : "CASHIER");
                    request.getRequestDispatcher("/index.jsp").forward(request, response);
                    return;
                }
            }

            // 3. Successful Login
            adminDAO.updateLastLogin(user.getId());

            String normalizedRole = user.isSuperAdmin() ? Role.SUPER_ADMIN.name() : Role.CASHIER.name();
            user.setRole(normalizedRole);

            HttpSession session = request.getSession(true);
            session.setAttribute("admin", user);
            session.setAttribute("user", user);
            session.setAttribute("email", user.getEmail() != null ? user.getEmail() : user.getUsername());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("role", normalizedRole);

            auditLogDAO.logAction(user.getId(), "LOGIN", "admins", user.getId(), 
                "User '" + user.getEmail() + "' (" + user.getFullName() + ") with role [" + normalizedRole + "] logged in successfully.");

            // Both roles route through /dashboard, which tailors the view based on role
            response.sendRedirect(request.getContextPath() + "/dashboard");

        } else {
            // Authentication Failure
            Integer attemptedUserId = (user != null) ? user.getId() : 0;
            auditLogDAO.logAction(attemptedUserId, "LOGIN_FAILED", "admins", attemptedUserId, 
                "Failed login attempt for identifier: '" + email + "'");

            request.setAttribute("error", "Invalid email address or password.");
            request.setAttribute("enteredEmail", email);
            request.setAttribute("selectedRole", selectedRole != null ? selectedRole : "SUPER_ADMIN");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
}
