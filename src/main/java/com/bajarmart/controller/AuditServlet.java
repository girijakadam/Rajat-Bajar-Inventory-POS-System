package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.AuditLog;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller handling request routing for System Audit Logs and security activity monitoring.
 * Strictly restricted to SUPER_ADMIN.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "AuditServlet", urlPatterns = {"/audit"})
public class AuditServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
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

        // Extract query parameters for filtering
        String actionType = request.getParameter("actionType");
        String targetTable = request.getParameter("targetTable");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        // Retrieve filtered audit logs
        List<AuditLog> logs = auditLogDAO.filterLogs(actionType, targetTable, startDate, endDate);

        // Retrieve summary statistics
        int totalLogsCount = auditLogDAO.getTotalLogsCount();
        int insertCount = auditLogDAO.getInsertCount();
        int updateCount = auditLogDAO.getUpdateCount();
        int deleteCount = auditLogDAO.getDeleteCount();

        // Pass attributes to JSP
        request.setAttribute("logs", logs);
        request.setAttribute("totalLogsCount", totalLogsCount);
        request.setAttribute("insertCount", insertCount);
        request.setAttribute("updateCount", updateCount);
        request.setAttribute("deleteCount", deleteCount);

        request.setAttribute("selectedActionType", (actionType != null) ? actionType.trim() : "ALL");
        request.setAttribute("selectedTargetTable", (targetTable != null) ? targetTable.trim() : "ALL");
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);

        request.setAttribute("activePage", "audit");

        request.getRequestDispatcher("/WEB-INF/views/audit.jsp").forward(request, response);
    }
}
