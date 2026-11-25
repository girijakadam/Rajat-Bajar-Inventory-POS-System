package com.bajarmart.controller;

import com.bajarmart.dao.AdminDAO;
import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.util.PasswordHasher;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller handling Admin Profile updates and BCrypt Password Changes.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AdminDAO adminDAO = new AdminDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Object adminObj = session.getAttribute("admin");

        if (!(adminObj instanceof Admin)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Admin sessionAdmin = (Admin) adminObj;
        Admin currentAdmin = adminDAO.getById(sessionAdmin.getId());

        request.setAttribute("admin", (currentAdmin != null) ? currentAdmin : sessionAdmin);
        request.setAttribute("activePage", "profile");

        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Object adminObj = session.getAttribute("admin");

        if (!(adminObj instanceof Admin)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Admin admin = (Admin) adminObj;
        String action = request.getParameter("action");

        if ("updateProfile".equalsIgnoreCase(action)) {
            handleUpdateProfile(request, session, admin);
        } else if ("changePassword".equalsIgnoreCase(action)) {
            handleChangePassword(request, session, admin);
        } else {
            session.setAttribute("toastMessage", "Invalid profile action.");
            session.setAttribute("toastType", "warning");
        }

        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpSession session, Admin admin) {
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

        if (fullName == null || fullName.trim().isEmpty() || username == null || username.trim().isEmpty()) {
            session.setAttribute("toastMessage", "Full name and username are required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        fullName = fullName.trim();
        username = username.trim().toLowerCase();
        email = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : null;
        phone = (phone != null && !phone.trim().isEmpty()) ? phone.trim() : null;

        if (adminDAO.isUsernameExists(username, admin.getId())) {
            session.setAttribute("toastMessage", "Username '" + username + "' is already taken by another account.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (email != null && adminDAO.isEmailExists(email, admin.getId())) {
            session.setAttribute("toastMessage", "Email address '" + email + "' is already in use.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (phone != null && adminDAO.isPhoneExists(phone, admin.getId())) {
            session.setAttribute("toastMessage", "Phone number '" + phone + "' is already in use.");
            session.setAttribute("toastType", "danger");
            return;
        }

        boolean success = adminDAO.updateProfile(admin.getId(), fullName, username, email, phone);
        if (success) {
            admin.setFullName(fullName);
            admin.setUsername(username);
            admin.setEmail(email);
            admin.setPhone(phone);
            session.setAttribute("admin", admin);
            session.setAttribute("fullName", fullName);
            session.setAttribute("username", username);

            auditLogDAO.logAction(admin.getId(), "PROFILE_UPDATED", "admins", admin.getId(), 
                "Updated profile details. Name: '" + fullName + "', Username: '" + username + "', Email: '" + email + "'");

            session.setAttribute("toastMessage", "Profile information updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update profile details.");
            session.setAttribute("toastType", "danger");
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpSession session, Admin admin) {
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || currentPassword.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            session.setAttribute("toastMessage", "All password fields are required.");
            session.setAttribute("toastType", "warning");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("toastMessage", "New password and confirm password do not match.");
            session.setAttribute("toastType", "danger");
            return;
        }

        if (newPassword.length() < 6) {
            session.setAttribute("toastMessage", "New password must be at least 6 characters long.");
            session.setAttribute("toastType", "warning");
            return;
        }

        // Fetch fresh admin details to verify password
        Admin freshAdmin = adminDAO.getById(admin.getId());
        if (freshAdmin == null || !PasswordHasher.checkPassword(currentPassword, freshAdmin.getPasswordHash())) {
            session.setAttribute("toastMessage", "Current password entered is incorrect.");
            session.setAttribute("toastType", "danger");
            return;
        }

        String newPasswordHash = PasswordHasher.hashPassword(newPassword);
        boolean success = adminDAO.updatePassword(admin.getId(), newPasswordHash);

        if (success) {
            freshAdmin.setPasswordHash(newPasswordHash);
            session.setAttribute("admin", freshAdmin);

            auditLogDAO.logAction(admin.getId(), "PASSWORD_CHANGE", "admins", admin.getId(), "Changed account password successfully.");

            session.setAttribute("toastMessage", "Password updated successfully!");
            session.setAttribute("toastType", "success");
        } else {
            session.setAttribute("toastMessage", "Failed to update password.");
            session.setAttribute("toastType", "danger");
        }
    }
}
