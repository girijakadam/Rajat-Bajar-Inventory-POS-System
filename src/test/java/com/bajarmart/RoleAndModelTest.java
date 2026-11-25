package com.bajarmart;

import com.bajarmart.model.Admin;
import com.bajarmart.model.Customer;
import com.bajarmart.model.Role;
import com.bajarmart.model.SystemSetting;
import com.bajarmart.util.PasswordHasher;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying Role-Based Access Control logic, model helpers, and BCrypt security.
 */
public class RoleAndModelTest {

    @Test
    public void testRoleEnumeration() {
        assertEquals("SUPER_ADMIN", Role.SUPER_ADMIN.getCode());
        assertEquals("CASHIER", Role.CASHIER.getCode());

        assertEquals(Role.SUPER_ADMIN, Role.fromString("super_admin"));
        assertEquals(Role.CASHIER, Role.fromString("CASHIER"));
        // Backward compatibility check
        assertEquals(Role.CASHIER, Role.fromString("ADMIN"));
        assertNull(Role.fromString("INVALID_ROLE"));
    }

    @Test
    public void testAdminModelRoleHelpers() {
        Admin superAdmin = new Admin(1, "admin", "hash", "Super User", "demo.admin@rajatbajar.com", "9800000001", "SUPER_ADMIN", "ACTIVE");
        assertTrue(superAdmin.isSuperAdmin());
        assertFalse(superAdmin.isCashier());
        assertTrue(superAdmin.isActive());

        Admin cashierStaff = new Admin(2, "cashier1", "hash", "Cashier One", "demo.cashier@rajatbajar.com", "9800000002", "CASHIER", "ACTIVE");
        assertFalse(cashierStaff.isSuperAdmin());
        assertTrue(cashierStaff.isCashier());
        assertTrue(cashierStaff.isActive());
    }

    @Test
    public void testCustomerModel() {
        Customer c = new Customer(10, "John Doe", "9876543210", "john@example.com");
        assertEquals(10, c.getId());
        assertEquals("John Doe", c.getName());
        assertEquals("9876543210", c.getMobile());
        assertEquals("john@example.com", c.getEmail());
    }

    @Test
    public void testSystemSettingModel() {
        SystemSetting setting = new SystemSetting("store_name", "Rajat Bajar", "GENERAL", "Store Name");
        assertEquals("store_name", setting.getKey());
        assertEquals("Rajat Bajar", setting.getValue());
        assertEquals("GENERAL", setting.getGroup());
        assertEquals("Store Name", setting.getDescription());
    }

    @Test
    public void testBCryptPasswordHashing() {
        String adminRaw = "DemoAdmin@123";
        String adminHash = PasswordHasher.hashPassword(adminRaw);

        assertNotNull(adminHash);
        assertTrue(adminHash.startsWith("$2a$") || adminHash.startsWith("$2b$"));
        assertTrue(PasswordHasher.checkPassword(adminRaw, adminHash));
        assertFalse(PasswordHasher.checkPassword("WrongPassword", adminHash));

        String cashierRaw = "DemoCashier@123";
        String cashierHash = PasswordHasher.hashPassword(cashierRaw);
        assertTrue(PasswordHasher.checkPassword(cashierRaw, cashierHash));
        assertTrue(PasswordHasher.checkPassword("DemoCashier@123", "$2a$10$d3Q5f4vwreJk8GsJhXB0U.26s7m3YxrKLtuhPfBiY8DVRDDfvedpO"), "Hash in schema_update.sql must match DemoCashier@123");
    }
}
