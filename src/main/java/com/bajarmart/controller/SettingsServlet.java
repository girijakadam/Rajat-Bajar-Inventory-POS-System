package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.dao.SettingsDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.SystemSetting;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Super Administrator Controller for Application, Security & Privacy Settings.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "SettingsServlet", urlPatterns = {"/settings"})
public class SettingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;

        // Backend Authorization Guard: Super Admin Only
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Administrator privileges required.");
            return;
        }

        List<SystemSetting> settingsList = settingsDAO.getAll();
        Map<String, String> settingsMap = settingsDAO.getSettingsMap();

        request.setAttribute("settingsList", settingsList);
        request.setAttribute("settings", settingsMap);
        request.setAttribute("activePage", "settings");

        request.getRequestDispatcher("/WEB-INF/views/settings.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin currentAdmin = (session != null) ? (Admin) session.getAttribute("admin") : null;

        // Backend Authorization Guard: Super Admin Only
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Unauthorized action.");
            return;
        }

        String action = request.getParameter("action");
        if ("saveSettings".equalsIgnoreCase(action)) {
            Map<String, String> updates = new HashMap<>();

            // Store Info
            updates.put("store_name", request.getParameter("store_name"));
            updates.put("store_address", request.getParameter("store_address"));
            updates.put("store_phone", request.getParameter("store_phone"));
            updates.put("store_email", request.getParameter("store_email"));
            updates.put("store_gst_number", request.getParameter("store_gst_number"));

            // Financial & Taxes
            updates.put("default_gst_rate", request.getParameter("default_gst_rate"));
            updates.put("currency_symbol", request.getParameter("currency_symbol"));

            // Security & Privacy Settings
            String allowReg = request.getParameter("allow_customer_registration");
            updates.put("allow_customer_registration", (allowReg != null && "true".equalsIgnoreCase(allowReg)) ? "true" : "false");

            updates.put("session_timeout_minutes", request.getParameter("session_timeout_minutes"));
            updates.put("password_min_length", request.getParameter("password_min_length"));

            boolean success = settingsDAO.updateMultiple(updates, currentAdmin.getId());
            if (success) {
                auditLogDAO.logAction(currentAdmin.getId(), "SETTINGS_UPDATED", "system_settings", 0, 
                    "Super Admin '" + currentAdmin.getUsername() + "' updated application and privacy settings.");

                session.setAttribute("toastMessage", "System & Privacy Settings saved successfully!");
                session.setAttribute("toastType", "success");
            } else {
                session.setAttribute("toastMessage", "Failed to update system settings.");
                session.setAttribute("toastType", "danger");
            }
        }

        response.sendRedirect(request.getContextPath() + "/settings");
    }
}
