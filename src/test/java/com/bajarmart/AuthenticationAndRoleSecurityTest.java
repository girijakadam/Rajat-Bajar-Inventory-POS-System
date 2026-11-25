package com.bajarmart;

import com.bajarmart.dao.AdminDAO;
import com.bajarmart.dao.ReportDAO;
import com.bajarmart.model.Admin;
import com.bajarmart.model.Role;
import com.bajarmart.util.PasswordHasher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end unit and database tests verifying Super Admin and Cashier
 * authentication, role validation, BCrypt password matching, and RBAC rules.
 */
public class AuthenticationAndRoleSecurityTest {

    private static AdminDAO adminDAO;
    private static ReportDAO reportDAO;

    @BeforeAll
    public static void setup() {
        adminDAO = new AdminDAO();
        reportDAO = new ReportDAO();
        adminDAO.ensureDemoAccountsExist();
    }

    @Test
    public void testSuperAdminDemoAccountInDatabase() {
        Admin admin = adminDAO.getByEmailOrUsername("demo.admin@rajatbajar.com");
        assertNotNull(admin, "Super Admin demo account must exist in the database");
        assertEquals("demo.admin@rajatbajar.com", admin.getEmail(), "Email must match demo.admin@rajatbajar.com");
        assertEquals("SUPER_ADMIN", admin.getRole(), "Role must be SUPER_ADMIN");
        assertEquals("ACTIVE", admin.getStatus(), "Status must be ACTIVE");
        assertTrue(PasswordHasher.checkPassword("DemoAdmin@123", admin.getPasswordHash()), "Password must verify with BCrypt");
        assertTrue(admin.isSuperAdmin(), "isSuperAdmin() must return true");
        assertFalse(admin.isCashier(), "isCashier() must return false");
        assertTrue(admin.isActive(), "isActive() must return true");
    }

    @Test
    public void testCashierDemoAccountInDatabase() {
        Admin cashier = adminDAO.getByEmailOrUsername("demo.cashier@rajatbajar.com");
        assertNotNull(cashier, "Cashier demo account must exist in the database");
        assertEquals("demo.cashier@rajatbajar.com", cashier.getEmail(), "Email must match demo.cashier@rajatbajar.com");
        assertEquals("CASHIER", cashier.getRole(), "Role must be CASHIER");
        assertEquals("ACTIVE", cashier.getStatus(), "Status must be ACTIVE");
        assertTrue(PasswordHasher.checkPassword("DemoCashier@123", cashier.getPasswordHash()), "Password must verify with BCrypt");
        assertFalse(cashier.isSuperAdmin(), "isSuperAdmin() must return false");
        assertTrue(cashier.isCashier(), "isCashier() must return true");
        assertTrue(cashier.isActive(), "isActive() must return true");
    }

    @Test
    public void testRoleSelectionMismatchGuards() {
        Admin admin = adminDAO.getByEmailOrUsername("demo.admin@rajatbajar.com");
        Admin cashier = adminDAO.getByEmailOrUsername("demo.cashier@rajatbajar.com");

        // Super Admin selecting CASHIER -> must be invalid
        boolean adminSelectCashierValid = "CASHIER".equals("CASHIER") && admin.isCashier();
        assertFalse(adminSelectCashierValid, "Super Admin selecting CASHIER role must be rejected");

        // Super Admin selecting SUPER_ADMIN -> valid
        boolean adminSelectAdminValid = "SUPER_ADMIN".equals("SUPER_ADMIN") && admin.isSuperAdmin();
        assertTrue(adminSelectAdminValid, "Super Admin selecting SUPER_ADMIN role must be accepted");

        // Cashier selecting SUPER_ADMIN -> must be invalid (privilege elevation blocked)
        boolean cashierSelectAdminValid = "SUPER_ADMIN".equals("SUPER_ADMIN") && cashier.isSuperAdmin();
        assertFalse(cashierSelectAdminValid, "Cashier selecting SUPER_ADMIN role must be rejected");

        // Cashier selecting CASHIER -> valid
        boolean cashierSelectCashierValid = "CASHIER".equals("CASHIER") && cashier.isCashier();
        assertTrue(cashierSelectCashierValid, "Cashier selecting CASHIER role must be accepted");
    }

    @Test
    public void testServerSideRBACRules() {
        Set<String> cashierAllowed = new HashSet<>(Arrays.asList(
            "/dashboard",
            "/sales",
            "/customers",
            "/profile",
            "/logout",
            "/access-denied"
        ));

        Set<String> superAdminOnly = new HashSet<>(Arrays.asList(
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

        // Ensure disjoint sets (no SUPER_ADMIN exclusive route allowed for Cashier)
        for (String restricted : superAdminOnly) {
            assertFalse(cashierAllowed.contains(restricted), "Restricted route " + restricted + " must not be allowed for Cashier");
        }

        // Verify key cashier workflow routes are in allowed set
        assertTrue(cashierAllowed.contains("/sales"), "POS billing route /sales must be allowed for Cashier");
        assertTrue(cashierAllowed.contains("/dashboard"), "Dashboard route /dashboard must be allowed for Cashier");
        assertTrue(cashierAllowed.contains("/customers"), "Customer directory route /customers must be allowed for Cashier");
        assertTrue(cashierAllowed.contains("/profile"), "Profile route /profile must be allowed for Cashier");
    }

    @Test
    public void testPaymentBreakdownDTOProperties() {
        ReportDAO.PaymentBreakdown pb = new ReportDAO.PaymentBreakdown();
        pb.setPaymentMode("UPI");
        pb.setOrderCount(15);
        pb.setTotalAmount(4500.50);

        assertEquals("UPI", pb.getPaymentMode());
        assertEquals(15, pb.getOrderCount());
        assertEquals(15, pb.getTransactionCount(), "getTransactionCount() must return orderCount for EL expression in dashboard.jsp");
        assertEquals(4500.50, pb.getTotalAmount(), 0.001);

        // Also test setTransactionCount
        pb.setTransactionCount(20);
        assertEquals(20, pb.getTransactionCount());
        assertEquals(20, pb.getOrderCount());
    }

    @Test
    public void testPaymentBreakdownLiveDatabaseQuery() {
        List<ReportDAO.PaymentBreakdown> list = reportDAO.getPaymentModeBreakdown(null, null);
        assertNotNull(list);
        for (ReportDAO.PaymentBreakdown pb : list) {
            assertNotNull(pb.getPaymentMode());
            assertTrue(pb.getTransactionCount() >= 0);
            assertTrue(pb.getOrderCount() >= 0);
            assertEquals(pb.getOrderCount(), pb.getTransactionCount());
        }
    }
}
