package com.bajarmart.controller;

import com.bajarmart.dao.AdminDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Role;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Enterprise Server-Side Role-Based Access Control (RBAC) Filter for Rajat Bajar IMS.
 * 
 * Strict Enforcement:
 * 1. Public resources: Static assets (/assets/*), Login (/login, /index.jsp), Setup (/setup - only when no admin exists).
 * 2. SUPER_ADMIN: Complete unrestricted access across all administrative, product, inventory, cashier management, 
 *    settings, backup, and audit modules.
 * 3. CASHIER: Strictly restricted to POS billing (/sales), customer directory (/customers), dashboard overview (/dashboard),
 *    profile & password update (/profile), and logout.
 *    Any direct URL access to /products, /categories, /suppliers, /inventory, /accounts, /settings, /audit, /backup, or /reports
 *    is intercepted and returns HTTP 403 Forbidden with the access-denied page.
 *    Any unmapped / unknown URLs (e.g. typos or trailing characters) safely redirect to /dashboard.
 * 
 * @author Bajar Mart Team
 */
@WebFilter(filterName = "LoginFilter", urlPatterns = {"/*"})
public class LoginFilter implements Filter {

    private final AdminDAO adminDAO = new AdminDAO();

    // Routes permitted for CASHIER
    private static final Set<String> CASHIER_ALLOWED_PREFIXES = new HashSet<>(Arrays.asList(
        "/dashboard",
        "/sales",
        "/customers",
        "/profile",
        "/logout",
        "/access-denied"
    ));

    // Routes strictly reserved for SUPER_ADMIN
    private static final Set<String> SUPER_ADMIN_ONLY_PREFIXES = new HashSet<>(Arrays.asList(
        "/products",
        "/categories",
        "/suppliers",
        "/inventory",
        "/accounts",
        "/settings",
        "/audit",
        "/backup",
        "/reports"
    ));

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        if (path.isEmpty()) path = "/";

        // Prevent browser caching on authenticated pages
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);

        boolean isStaticResource = path.startsWith("/assets/");
        boolean isSetupRequest = path.equals("/setup");
        boolean isPublicAuth = path.equals("/login") || path.equals("/index.jsp") || 
                               path.equals("/") || path.equals("/access-denied") || path.equals("/forgot-password");

        // 1. First-Time Setup Guard: Only accessible when 0 admins exist in system
        int adminCount = adminDAO.getAdminCount();
        if (adminCount == 0 && adminDAO.getLastErrorMessage() == null) {
            if (!isSetupRequest && !isStaticResource) {
                httpResponse.sendRedirect(contextPath + "/setup");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // 2. Setup is locked once administrators exist
        if (isSetupRequest) {
            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        // Static resources can always pass through
        if (isStaticResource) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Check Authentication Status
        Admin currentUser = null;
        if (session != null && session.getAttribute("admin") instanceof Admin) {
            currentUser = (Admin) session.getAttribute("admin");
        }

        boolean isLoggedIn = (currentUser != null);

        // If authenticated user visits public login page or root, redirect to dashboard
        if (isLoggedIn && (path.equals("/login") || path.equals("/index.jsp") || path.equals("/"))) {
            httpResponse.sendRedirect(contextPath + "/dashboard");
            return;
        }

        // If not logged in and requesting a public auth route -> allow
        if (!isLoggedIn) {
            if (isPublicAuth) {
                chain.doFilter(request, response);
            } else {
                httpResponse.sendRedirect(contextPath + "/login");
            }
            return;
        }

        // 4. Authenticated User - Check Account Status
        if (!currentUser.isActive()) {
            session.invalidate();
            httpRequest.setAttribute("error", "Your account has been deactivated. Please contact the Super Administrator.");
            httpRequest.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // Ensure session role attribute is always synchronized with the authenticated user model
        if (session != null) {
            String normalizedRole = currentUser.isSuperAdmin() ? Role.SUPER_ADMIN.name() : Role.CASHIER.name();
            Object sessionRole = session.getAttribute("role");
            if (sessionRole == null || !normalizedRole.equalsIgnoreCase(sessionRole.toString())) {
                session.setAttribute("role", normalizedRole);
            }
        }

        // Direct access to /access-denied for authenticated users
        if (path.equals("/access-denied")) {
            httpRequest.getRequestDispatcher("/WEB-INF/views/access-denied.jsp").forward(request, response);
            return;
        }

        // 5. Server-Side Role-Based Authorization Checks (RBAC)
        String userRole = currentUser.getRole();
        if (userRole == null) userRole = Role.CASHIER.name();

        // 5A. SUPER_ADMIN: Unrestricted Full Access
        if (Role.SUPER_ADMIN.name().equalsIgnoreCase(userRole)) {
            chain.doFilter(request, response);
            return;
        }

        // 5B. CASHIER: Restricted to POS Billing & Permitted Operations
        if (Role.CASHIER.name().equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole)) {
            // Check if attempting to access a SUPER_ADMIN only route
            if (matchesAnyPrefix(path, SUPER_ADMIN_ONLY_PREFIXES)) {
                sendForbidden(httpRequest, httpResponse, 
                    "Super Administrator privileges are required to access this module (" + path + "). Cashier accounts are restricted to POS billing and cashier transactions.");
                return;
            }

            // Check if path is in allowed list for CASHIER
            if (matchesAnyPrefix(path, CASHIER_ALLOWED_PREFIXES) || path.equals("/index.jsp")) {
                chain.doFilter(request, response);
                return;
            }

            // If an unmapped or unknown path is requested (e.g. /**, typos, accidental markdown asterisks),
            // safely redirect Cashier to /dashboard instead of returning an error
            httpResponse.sendRedirect(contextPath + "/dashboard");
            return;
        }

        // Unknown role -> deny by default
        sendForbidden(httpRequest, httpResponse, "Access Denied: Unrecognized account role.");
    }

    private boolean matchesAnyPrefix(String path, Set<String> prefixes) {
        for (String prefix : prefixes) {
            if (path.equals(prefix) || path.startsWith(prefix + "/") || path.startsWith(prefix + "?")) {
                return true;
            }
        }
        return false;
    }

    private void sendForbidden(HttpServletRequest request, HttpServletResponse response, String message) 
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("errorMessage", message);
        request.setAttribute("requestedUri", request.getRequestURI());
        request.getRequestDispatcher("/WEB-INF/views/access-denied.jsp").forward(request, response);
    }

    @Override
    public void destroy() {
    }
}
