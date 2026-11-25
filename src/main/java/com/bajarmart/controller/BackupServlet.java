package com.bajarmart.controller;

import com.bajarmart.dao.AuditLogDAO;

import com.bajarmart.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import java.util.Map;

/**
 * Controller handling Database Backup export (.sql generation) and SQL Script Restoration.
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "BackupServlet", urlPatterns = {"/backup", "/backup/export"})
@MultipartConfig
public class BackupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private static final String[] TABLES = {
        "categories", "suppliers", "customers", "products", 
        "admins", "inventory_logs", "audit_logs", "sales", "sale_items"
    };

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        com.bajarmart.model.Admin currentAdmin = (session != null) ? (com.bajarmart.model.Admin) session.getAttribute("admin") : null;
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Administrator privileges required.");
            return;
        }

        String path = request.getServletPath();
        if ("/backup/export".equals(path) || "export".equalsIgnoreCase(request.getParameter("action"))) {
            handleExportSqlBackup(request, response);
            auditLogDAO.logAction(currentAdmin.getId(), "DATABASE_BACKUP_EXPORT", "database", 0, 
                "Super Admin '" + currentAdmin.getUsername() + "' exported complete database SQL backup.");
            return;
        }

        // Fetch statistics for each database table
        Map<String, Integer> tableCounts = new HashMap<>();
        try (Connection conn = DBConnection.getConnection()) {
            for (String table : TABLES) {
                String sql = "SELECT COUNT(*) FROM " + table;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) {
                        tableCounts.put(table, rs.getInt(1));
                    }
                } catch (SQLException ignored) {
                    tableCounts.put(table, 0);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in BackupServlet.doGet: " + e.getMessage());
        }

        request.setAttribute("tableCounts", tableCounts);
        request.setAttribute("activePage", "backup");

        request.getRequestDispatcher("/WEB-INF/views/backup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        com.bajarmart.model.Admin currentAdmin = (session != null) ? (com.bajarmart.model.Admin) session.getAttribute("admin") : null;
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Unauthorized: Super Administrator privileges required.");
            return;
        }

        Integer adminId = currentAdmin.getId();

        try {
            Part filePart = request.getPart("sqlFile");
            if (filePart == null || filePart.getSize() == 0) {
                session.setAttribute("toastMessage", "Please select a valid SQL script file to restore.");
                session.setAttribute("toastType", "warning");
                response.sendRedirect(request.getContextPath() + "/backup");
                return;
            }

            StringBuilder sqlStatements = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().startsWith("--") && !line.trim().startsWith("/*") && !line.trim().isEmpty()) {
                        sqlStatements.append(line).append("\n");
                    }
                }
            }

            String[] queries = sqlStatements.toString().split(";");
            int executedCount = 0;

            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                conn.setAutoCommit(false);
                for (String q : queries) {
                    String trimmed = q.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                        executedCount++;
                    }
                }
                conn.commit();

                auditLogDAO.logAction(adminId, "UPDATE", "database", 0, "Restored database from uploaded SQL file. Executed " + executedCount + " statements.");

                session.setAttribute("toastMessage", "Database restored successfully! Executed " + executedCount + " SQL statements.");
                session.setAttribute("toastType", "success");
            } catch (SQLException e) {
                System.err.println("SQL Error during restore: " + e.getMessage());
                session.setAttribute("toastMessage", "Failed to restore database script: " + e.getMessage());
                session.setAttribute("toastType", "danger");
            }
        } catch (Exception e) {
            System.err.println("Error in BackupServlet doPost: " + e.getMessage());
            session.setAttribute("toastMessage", "An unexpected error occurred during database restoration.");
            session.setAttribute("toastType", "danger");
        }

        response.sendRedirect(request.getContextPath() + "/backup");
    }

    private void handleExportSqlBackup(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String filename = "rajat_bajar_backup_" + sdf.format(new Date()) + ".sql";

        response.setContentType("application/sql");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        StringBuilder dump = new StringBuilder();
        dump.append("-- ============================================================\n");
        dump.append("-- RAJAT BAJAR SUPERMARKET DATABASE BACKUP DUMP\n");
        dump.append("-- Generated: ").append(new Date()).append("\n");
        dump.append("-- ============================================================\n\n");
        dump.append("USE rajat_bajar;\n\n");

        try (Connection conn = DBConnection.getConnection()) {
            for (String table : TABLES) {
                dump.append("-- Data dump for table `").append(table).append("` --\n");
                String selectSql = "SELECT * FROM " + table;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(selectSql)) {

                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();

                    while (rs.next()) {
                        dump.append("INSERT INTO `").append(table).append("` VALUES (");
                        for (int i = 1; i <= colCount; i++) {
                            Object val = rs.getObject(i);
                            if (val == null) {
                                dump.append("NULL");
                            } else if (val instanceof Number) {
                                dump.append(val);
                            } else {
                                String strVal = val.toString().replace("'", "''");
                                dump.append("'").append(strVal).append("'");
                            }
                            if (i < colCount) dump.append(", ");
                        }
                        dump.append(");\n");
                    }
                    dump.append("\n");
                } catch (SQLException e) {
                    dump.append("-- Error dumping table ").append(table).append(": ").append(e.getMessage()).append("\n\n");
                }
            }
        } catch (SQLException e) {
            dump.append("-- Global Database Connection Error: ").append(e.getMessage()).append("\n");
        }

        try (OutputStream out = response.getOutputStream()) {
            out.write(dump.toString().getBytes("UTF-8"));
            out.flush();
        }
    }
}
