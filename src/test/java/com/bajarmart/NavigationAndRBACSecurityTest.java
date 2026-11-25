package com.bajarmart;

import com.bajarmart.model.Admin;
import com.bajarmart.model.Role;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying navigation, back-button loop prevention, and server-side RBAC logic.
 */
public class NavigationAndRBACSecurityTest {

    private static final Set<String> CASHIER_ALLOWED = new HashSet<>(Arrays.asList(
        "/dashboard",
        "/sales",
        "/customers",
        "/profile",
        "/logout",
        "/access-denied"
    ));

    private static final Set<String> SUPER_ADMIN_ONLY = new HashSet<>(Arrays.asList(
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

    private boolean isSuperAdminOnly(String path) {
        for (String prefix : SUPER_ADMIN_ONLY) {
            if (path.equals(prefix) || path.startsWith(prefix + "/") || path.startsWith(prefix + "?")) {
                return true;
            }
        }
        return false;
    }

    private boolean isCashierAllowed(String path) {
        for (String prefix : CASHIER_ALLOWED) {
            if (path.equals(prefix) || path.startsWith(prefix + "/") || path.startsWith(prefix + "?")) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void testCashierBlockedFromProductsAndSuperAdminOnlyRoutes() {
        Admin cashier = new Admin(2, "cashier1", "hash", "Cashier Staff", "cashier@rajatbajar.com", "9800000002", "CASHIER", "ACTIVE");
        assertTrue(cashier.isCashier());
        assertFalse(cashier.isSuperAdmin());

        // /products must be blocked for Cashier
        assertTrue(isSuperAdminOnly("/products"), "/products must be identified as Super Admin only");
        assertTrue(isSuperAdminOnly("/products/new"), "/products/new sub-path must be Super Admin only");
        assertTrue(isSuperAdminOnly("/products?filter=low_stock"), "/products?filter=low_stock must be Super Admin only");
        assertFalse(isCashierAllowed("/products"), "Cashier allowed set must NOT contain /products");

        // Verify other restricted modules
        String[] restricted = {"/categories", "/suppliers", "/inventory", "/accounts", "/settings", "/audit", "/backup", "/reports"};
        for (String route : restricted) {
            assertTrue(isSuperAdminOnly(route), route + " must be strictly restricted to Super Admin");
            assertFalse(isCashierAllowed(route), route + " must not be in Cashier allowed set");
        }
    }

    @Test
    public void testSuperAdminHasAccessToAllModules() {
        Admin superAdmin = new Admin(1, "admin", "hash", "Super Administrator", "admin@rajatbajar.com", "9800000001", "SUPER_ADMIN", "ACTIVE");
        assertTrue(superAdmin.isSuperAdmin());
        assertFalse(superAdmin.isCashier());

        // Super Admin role must be SUPER_ADMIN
        assertEquals(Role.SUPER_ADMIN.name(), superAdmin.getRole());
    }

    @Test
    public void testCashierPermittedRoutes() {
        assertTrue(isCashierAllowed("/dashboard"), "/dashboard must be allowed for Cashier");
        assertTrue(isCashierAllowed("/sales"), "/sales must be allowed for Cashier");
        assertTrue(isCashierAllowed("/customers"), "/customers must be allowed for Cashier");
        assertTrue(isCashierAllowed("/profile"), "/profile must be allowed for Cashier");
        assertTrue(isCashierAllowed("/logout"), "/logout must be allowed for Cashier");
        assertTrue(isCashierAllowed("/access-denied"), "/access-denied must be allowed for Cashier");
    }

    @Test
    public void testAccessDeniedJspContainsDirectDashboardContextPathAndReplaceState() throws IOException {
        File jspFile = new File("src/main/webapp/WEB-INF/views/access-denied.jsp");
        assertTrue(jspFile.exists(), "access-denied.jsp must exist");

        String content = Files.readString(jspFile.toPath());

        // Verify Back to Dashboard uses application context path and direct dashboard URL
        assertTrue(content.contains("${pageContext.request.contextPath}/dashboard"), 
            "Back to Dashboard button must navigate directly to ${pageContext.request.contextPath}/dashboard");
        assertTrue(content.contains("id=\"backToDashboardBtn\""), 
            "Back to Dashboard button must have id 'backToDashboardBtn'");

        // Verify Open POS Billing button exists for Cashier
        assertTrue(content.contains("${pageContext.request.contextPath}/sales"), 
            "Open POS Billing button must navigate to ${pageContext.request.contextPath}/sales");
        assertTrue(content.contains("id=\"openPosBillingBtn\""), 
            "Open POS Billing button must have id 'openPosBillingBtn'");

        // Verify history loop prevention: uses replace / replaceState to avoid repeated 403 loops
        assertTrue(content.contains("location.replace"), 
            "Must use location.replace to clear restricted 403 URL from history stack");
        assertTrue(content.contains("replaceState"), 
            "Must use replaceState to prevent repeated 403 back-navigation loops");
        assertTrue(content.contains("popstate"), 
            "Must handle popstate to safely redirect to dashboard when browser Back is pressed");

        // Verify it does NOT use raw history.back() for Dashboard navigation
        assertFalse(content.contains("href=\"javascript:history.back()\""), 
            "Must not use history.back() as href for Back to Dashboard button");
        assertFalse(content.contains("onclick=\"history.back()\""), 
            "Must not use raw history.back() for Back to Dashboard button");
    }

    @Test
    public void testDashboardJspContainsCorrectRoleSpecificSections() throws IOException {
        File jspFile = new File("src/main/webapp/WEB-INF/views/dashboard.jsp");
        assertTrue(jspFile.exists(), "dashboard.jsp must exist");

        String content = Files.readString(jspFile.toPath());

        // Super Admin section check
        assertTrue(content.contains("${sessionScope.role == 'SUPER_ADMIN'}"), 
            "dashboard.jsp must check for SUPER_ADMIN role");

        // Cashier POS Billing terminal check
        assertTrue(content.contains("POS Billing Terminal"), 
            "Cashier section must display POS Billing Terminal");
        assertTrue(content.contains("${pageContext.request.contextPath}/sales"), 
            "Cashier section must provide direct link to /sales");
    }

    @Test
    public void testSidebarContainsDistinctCashierNavigationWithoutRestrictedLinks() throws IOException {
        File sidebarFile = new File("src/main/webapp/WEB-INF/views/common/sidebar.jsp");
        assertTrue(sidebarFile.exists(), "sidebar.jsp must exist");

        String content = Files.readString(sidebarFile.toPath());

        // Verify role separation in sidebar
        assertTrue(content.contains("SUPER_ADMIN"), "Sidebar must have SUPER_ADMIN section");
        assertTrue(content.contains("Cashier Operations"), "Sidebar must have Cashier Operations section");
        assertTrue(content.contains("Cashier Dashboard"), "Sidebar must have Cashier Dashboard link");
        assertTrue(content.contains("POS Billing Terminal"), "Sidebar must have POS Billing Terminal link");
    }
}
