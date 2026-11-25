package com.bajarmart;

import com.bajarmart.dao.SupplierDAO;
import com.bajarmart.model.Supplier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify SupplierDAO CRUD functionality.
 * Runs against the development database.
 */
public class SupplierDAOTest {

    private static SupplierDAO supplierDAO;

    @BeforeAll
    public static void setUp() {
        supplierDAO = new SupplierDAO();
    }

    @Test
    public void testSupplierCRUDAndValidation() {
        String testName = "Test Supplier Alpha";
        String testContact = "Jane Doe";
        String testPhone = "1234567890";
        String testEmail = "testalpha@example.com";
        String testAddress = "123 Test Street, Test City";
        
        // 1. Ensure email or phone doesn't exist
        assertFalse(supplierDAO.isEmailOrPhoneExists(testEmail, testPhone, 0), "Test supplier email or phone should not exist initially");

        // 2. Test Insert
        Supplier sup = new Supplier(0, testName, testContact, testPhone, testEmail, testAddress);
        boolean insertResult = supplierDAO.insert(sup);
        assertTrue(insertResult, "Supplier insertion should be successful");

        // 3. Test Retrieval of all suppliers
        List<Supplier> allSuppliers = supplierDAO.getAll();
        assertNotNull(allSuppliers, "Suppliers list should not be null");
        assertTrue(allSuppliers.size() > 0, "Suppliers list should contain at least one element");
        
        // Find our inserted supplier to get its generated ID
        Supplier insertedSup = null;
        for (Supplier s : allSuppliers) {
            if (testName.equals(s.getName())) {
                insertedSup = s;
                break;
            }
        }
        
        assertNotNull(insertedSup, "Inserted supplier should be found in the list");
        int generatedId = insertedSup.getId();
        assertTrue(generatedId > 0, "Generated ID should be positive");
        assertEquals(testContact, insertedSup.getContactPerson(), "Contact person should match");
        assertEquals(testPhone, insertedSup.getPhone(), "Phone should match");
        assertEquals(testEmail, insertedSup.getEmail(), "Email should match");
        assertEquals(testAddress, insertedSup.getAddress(), "Address should match");

        // 4. Test GetById
        Supplier fetchedSup = supplierDAO.getById(generatedId);
        assertNotNull(fetchedSup, "Should be able to retrieve supplier by ID");
        assertEquals(testName, fetchedSup.getName(), "Name should match");
        assertEquals(testContact, fetchedSup.getContactPerson(), "Contact person should match");

        // 5. Test Email or Phone Exists validation
        assertTrue(supplierDAO.isEmailOrPhoneExists(testEmail, testPhone, 0), "Email and phone should exist now");
        assertFalse(supplierDAO.isEmailOrPhoneExists(testEmail, testPhone, generatedId), "Email and phone should not match when excluding its own ID");

        // 6. Test Update
        String updatedName = "Test Supplier Alpha Updated";
        String updatedContact = "John Doe";
        String updatedPhone = "0987654321";
        String updatedEmail = "testalphaupdated@example.com";
        String updatedAddress = "456 Updated Lane, Update Town";
        
        Supplier updateTarget = new Supplier(generatedId, updatedName, updatedContact, updatedPhone, updatedEmail, updatedAddress);
        
        boolean updateResult = supplierDAO.update(updateTarget);
        assertTrue(updateResult, "Supplier update should be successful");

        Supplier verifiedUpdate = supplierDAO.getById(generatedId);
        assertEquals(updatedName, verifiedUpdate.getName(), "Updated name should match");
        assertEquals(updatedContact, verifiedUpdate.getContactPerson(), "Updated contact should match");
        assertEquals(updatedPhone, verifiedUpdate.getPhone(), "Updated phone should match");
        assertEquals(updatedEmail, verifiedUpdate.getEmail(), "Updated email should match");
        assertEquals(updatedAddress, verifiedUpdate.getAddress(), "Updated address should match");

        // 7. Test Delete
        boolean deleteResult = supplierDAO.delete(generatedId);
        assertTrue(deleteResult, "Supplier deletion should be successful");

        // Verify it was deleted
        Supplier deletedSup = supplierDAO.getById(generatedId);
        assertNull(deletedSup, "Deleted supplier should return null when retrieved");
    }
}
