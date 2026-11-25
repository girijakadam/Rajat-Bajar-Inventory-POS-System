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
import java.util.List;

/**
 * Super Administrator Controller for Staff & Cashier Account Management.
 * 
 * Capabilities:
 * - Create multiple Cashier accounts with unique email addresses and initial passwords
 * - View comprehensive cashier and administrator roster
 * - Edit cashier details (Name, Email, Mobile)
 * - Activate / Deactivate cashier accounts
 * - Securely reset passwords using BCrypt
 * - Complete audit logging for all account modifications
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "AccountServlet", urlPatterns = {"/accounts"})
public class AccountServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AdminDAO adminDAO = new AdminDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;

        // Super Admin Authorization Guard
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Administrator privileges required.");
            return;
        }

        String roleFilter = request.getParameter("roleFilter");
        if (roleFilter == null || roleFilter.trim().isEmpty()) {
            roleFilter = "ALL";
        }

        List<Admin> accounts = adminDAO.getAll(roleFilter);

        // Account metrics
        int totalAccounts = adminDAO.getAll("ALL").size();
        int superAdminCount = adminDAO.countByRole(Role.SUPER_ADMIN.name());
        int cashierCount = adminDAO.countByRole(Role.CASHIER.name());

        request.setAttribute("accounts", accounts);
        request.setAttribute("selectedFilter", roleFilter.toUpperCase());
        request.setAttribute("totalAccounts", totalAccounts);
        request.setAttribute("superAdminCount", superAdminCount);
        request.setAttribute("cashierCount", cashierCount);
        request.setAttribute("activePage", "accounts");

        request.getRequestDispatcher("/WEB-INF/views/accounts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;

        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Unauthorized action.");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/accounts");
            return;
        }

        try {
            switch (action) {
                case "createCashier":
                case "createAdmin":
                    handleCreateAccount(request, session, currentAdmin);
                    break;
                case "editAccount":
                    handleEditAccount(request, session, currentAdmin);
                    break;
                case "toggleStatus":
                    handleToggleStatus(request, session, currentAdmin);
                    break;
                case "resetPassword":
                    handleResetPassword(request, session, currentAdmin);
                    break;
                case "changeRole":
                    handleChangeRole(request, session, currentAdmin);
                    break;
                case "deleteAccount":
                    handleDeleteAccount(request, session, currentAdmin);
                    break;
                default:
                    session.setAttribute("toastMessage", "Invalid account management action.");
                    session.setAttribute("toastType", "warning");
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in AccountServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred: " + e.getMessage());
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/accounts");
    }

    private void handleCreateAccount(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (fullName == null || fullName.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.isEmpty()) {

            session.setAttribute("toastMessage", "Full Name, Email address, and Password are required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        fullName = fullName.trim();
        email = email.trim().toLowerCase();
        phone = (phone != null && !phone.trim().isEmpty()) ? phone.trim() : null;

        // Auto-assign CASHIER role by default, allow SUPER_ADMIN if specified
        if (role == null || (!Role.SUPER_ADMIN.name().equalsIgnoreCase(role) && !Role.CASHIER.name().equalsIgnoreCase(role))) {
            role = Role.CASHIER.name();
        } else {
            role = role.trim().toUpperCase();
        }

        if (password.length() < 6) {
            session.setAttribute("toastMessage", "Password must be at least 6 characters long.");
            session.setAttribute("toastType", "warning");
            return;
        }

        // Generate username derived from email
        String baseUsername = email.split("@")[0].replaceAll("[^a-zA-Z0-9_]", "").toLowerCase();
        if (baseUsername.isEmpty()) baseUsername = "cashier";
        String username = baseUsername;
        int suffix = 1;
        while (adminDAO.isUsernameExists(username, 0)) {
            username = baseUsername + (suffix++);
        }

        // Email uniqueness check
        if (adminDAO.isEmailExists(email, 0)) {
            session.setAttribute("toastMessage", "Email address '" + email + "' is already registered to another account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        // Phone uniqueness check
        if (phone != null && adminDAO.isPhoneExists(phone, 0)) {
            session.setAttribute("toastMessage", "Phone number '" + phone + "' is already in use.");
            session.setAttribute("toastType", "danger");
            return;
        }

        String passwordHash = PasswordHasher.hashPassword(password);
        Admin newAccount = new Admin(0, username, passwordHash, fullName, email, phone, role, "ACTIVE");

        int newId = adminDAO.insertWithGeneratedId(newAccount);
        if (newId > 0) {
            auditLogDAO.logAction(currentAdmin.getId(), "ACCOUNT_CREATED", "admins", newId, 
                "Super Admin '" + currentAdmin.getUsername() + "' created new " + role + " account: '" + email + "' (" + fullName + ")");

            session.setAttribute("toastMessage", role + " account for '" + fullName + "' (" + email + ") created successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to create account due to database error: " + adminDAO.getLastErrorMessage());
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleEditAccount(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

        if (idStr == null || fullName == null || email == null) {
            session.setAttribute("toastMessage", "Missing required fields for updating account.");
            session.setAttribute("toastType", "warning");
            return;
        }

        int id = Integer.parseInt(idStr);
        fullName = fullName.trim();
        email = email.trim().toLowerCase();
        phone = (phone != null && !phone.trim().isEmpty()) ? phone.trim() : null;

        Admin existing = adminDAO.getById(id);
        if (existing == null) {
            session.setAttribute("toastMessage", "Account not found.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (adminDAO.isEmailExists(email, id)) {
            session.setAttribute("toastMessage", "Email '" + email + "' is already taken by another account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (phone != null && adminDAO.isPhoneExists(phone, id)) {
            session.setAttribute("toastMessage", "Phone '" + phone + "' is already taken by another account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        boolean success = adminDAO.updateProfile(id, fullName, existing.getUsername(), email, phone);
        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "ACCOUNT_UPDATED", "admins", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' updated account details for: " + email);

            session.setAttribute("toastMessage", "Account details for '" + email + "' updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update account details.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleToggleStatus(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String newStatus = request.getParameter("status");

        if (idStr == null || newStatus == null) return;
        int id = Integer.parseInt(idStr);

        // Security Guard: Super Admin cannot deactivate self
        if (id == currentAdmin.getId()) {
            session.setAttribute("toastMessage", "Security Guard: You cannot deactivate your own Super Administrator account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Admin target = adminDAO.getById(id);
        if (target == null) return;

        boolean success = adminDAO.updateStatus(id, newStatus);
        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "STATUS_CHANGE", "admins", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' changed status of '" + target.getEmail() + "' to " + newStatus);

            session.setAttribute("toastMessage", "Account '" + target.getEmail() + "' status changed to " + newStatus + ".");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update account status.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleResetPassword(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (idStr == null || newPassword == null || confirmPassword == null) return;
        int id = Integer.parseInt(idStr);

        if (newPassword.length() < 6) {
            session.setAttribute("toastMessage", "Password must be at least 6 characters long.");
            session.setAttribute("toastType", "warning");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("toastMessage", "Password and Confirm Password do not match.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Admin target = adminDAO.getById(id);
        if (target == null) return;

        String passwordHash = PasswordHasher.hashPassword(newPassword);
        boolean success = adminDAO.updatePassword(id, passwordHash);

        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "PASSWORD_RESET_BY_SUPERADMIN", "admins", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' reset password for account '" + target.getEmail() + "' (" + target.getRole() + ")");

            session.setAttribute("toastMessage", "Password for '" + target.getEmail() + "' was reset successfully.");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to reset password.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleChangeRole(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        String newRole = request.getParameter("role");

        if (idStr == null || newRole == null) return;
        int id = Integer.parseInt(idStr);

        // Security Guard: Prevent demoting self if sole Super Admin
        if (id == currentAdmin.getId() && !Role.SUPER_ADMIN.name().equals(newRole)) {
            int superAdminCount = adminDAO.countByRole(Role.SUPER_ADMIN.name());
            if (superAdminCount <= 1) {
                session.setAttribute("toastMessage", "Security Guard: Cannot change your own role. The store requires at least one Super Administrator.");
                session.setAttribute("toastType", "danger");
                return;
            }
        }

        Admin target = adminDAO.getById(id);
        if (target == null) return;

        boolean success = adminDAO.updateRole(id, newRole);
        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "ROLE_CHANGE", "admins", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' changed role of '" + target.getEmail() + "' to " + newRole);

            session.setAttribute("toastMessage", "Role for '" + target.getEmail() + "' updated to " + newRole + ".");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update role.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleDeleteAccount(HttpServletRequest request, HttpSession session, Admin currentAdmin) {
        String idStr = request.getParameter("id");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);

        if (id == currentAdmin.getId()) {
            session.setAttribute("toastMessage", "Security Guard: You cannot delete your own Super Administrator account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        Admin target = adminDAO.getById(id);
        if (target == null) return;

        if (target.isSuperAdmin()) {
            int superAdminCount = adminDAO.countByRole(Role.SUPER_ADMIN.name());
            if (superAdminCount <= 1) {
                session.setAttribute("toastMessage", "Security Guard: Cannot delete the last remaining Super Administrator.");
                session.setAttribute("toastType", "danger");
                return;
            }
        }

        boolean success = adminDAO.delete(id);
        if (success) {
            auditLogDAO.logAction(currentAdmin.getId(), "ACCOUNT_DELETED", "admins", id, 
                "Super Admin '" + currentAdmin.getUsername() + "' deleted account '" + target.getEmail() + "' (" + target.getRole() + ")");

            session.setAttribute("toastMessage", "Account '" + target.getEmail() + "' deleted successfully.");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to delete account.");
            session.setAttribute("toastType", "danger");
        }
    }
}
