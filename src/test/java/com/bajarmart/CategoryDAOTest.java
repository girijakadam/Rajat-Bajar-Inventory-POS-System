package com.bajarmart;

import com.bajarmart.dao.CategoryDAO;
import com.bajarmart.model.Category;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify CategoryDAO CRUD functionality.
 * Runs against the development database.
 */
public class CategoryDAOTest {

    private static CategoryDAO categoryDAO;

    @BeforeAll
    public static void setUp() {
        categoryDAO = new CategoryDAO();
    }

    @Test
    public void testCategoryCRUDAndValidation() {
        String testName = "Test Category Alpha";
        String testDesc = "This is a temporary category for testing.";
        
        // 1. Ensure name doesn't exist
        assertFalse(categoryDAO.isNameExists(testName, 0), "Test category name should not exist initially");

        // 2. Test Insert
        Category cat = new Category();
        cat.setName(testName);
        cat.setDescription(testDesc);
        boolean insertResult = categoryDAO.insert(cat);
        assertTrue(insertResult, "Category insertion should be successful");

        // 3. Test Retrieval of all categories
        List<Category> allCategories = categoryDAO.getAll();
        assertNotNull(allCategories, "Categories list should not be null");
        assertTrue(allCategories.size() > 0, "Categories list should contain at least one element");
        
        // Find our inserted category to get its generated ID
        Category insertedCat = null;
        for (Category c : allCategories) {
            if (testName.equals(c.getName())) {
                insertedCat = c;
                break;
            }
        }
        
        assertNotNull(insertedCat, "Inserted category should be found in the list");
        int generatedId = insertedCat.getId();
        assertTrue(generatedId > 0, "Generated ID should be positive");
        assertEquals(testDesc, insertedCat.getDescription(), "Description should match");

        // 4. Test GetById
        Category fetchedCat = categoryDAO.getById(generatedId);
        assertNotNull(fetchedCat, "Should be able to retrieve category by ID");
        assertEquals(testName, fetchedCat.getName(), "Name should match");
        assertEquals(testDesc, fetchedCat.getDescription(), "Description should match");

        // 5. Test Name Exists validation
        assertTrue(categoryDAO.isNameExists(testName, 0), "Name should exist now");
        assertFalse(categoryDAO.isNameExists(testName, generatedId), "Name should not exist when excluding its own ID");

        // 6. Test Update
        String updatedName = "Test Category Alpha Updated";
        String updatedDesc = "Updated description.";
        Category updateTarget = new Category(generatedId, updatedName, updatedDesc);
        
        boolean updateResult = categoryDAO.update(updateTarget);
        assertTrue(updateResult, "Category update should be successful");

        Category verifiedUpdate = categoryDAO.getById(generatedId);
        assertEquals(updatedName, verifiedUpdate.getName(), "Updated name should match");
        assertEquals(updatedDesc, verifiedUpdate.getDescription(), "Updated description should match");

        // 7. Test Delete
        boolean deleteResult = categoryDAO.delete(generatedId);
        assertTrue(deleteResult, "Category deletion should be successful");

        // Verify it was deleted
        Category deletedCat = categoryDAO.getById(generatedId);
        assertNull(deletedCat, "Deleted category should return null when retrieved");
    }
}
