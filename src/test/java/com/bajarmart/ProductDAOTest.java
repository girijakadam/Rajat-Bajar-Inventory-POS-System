package com.bajarmart;

import com.bajarmart.dao.CategoryDAO;
import com.bajarmart.dao.ProductDAO;
import com.bajarmart.dao.SupplierDAO;
import com.bajarmart.model.Category;
import com.bajarmart.model.Product;
import com.bajarmart.model.Supplier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify ProductDAO CRUD functionality.
 * Runs against the development database.
 */
public class ProductDAOTest {

    private static ProductDAO productDAO;
    private static CategoryDAO categoryDAO;
    private static SupplierDAO supplierDAO;

    @BeforeAll
    public static void setUp() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        supplierDAO = new SupplierDAO();
    }

    @Test
    public void testProductCRUDAndLowStock() {
        String testBarcode = "999000111222";
        String testName = "Test Organic Honey 500g";
        String testBrand = "TestBrand";
        double testBuyPrice = 150.00;
        double testSellPrice = 200.00;
        int testQuantity = 5; // Low stock

        // 1. Ensure barcode doesn't exist
        assertFalse(productDAO.isBarcodeExists(testBarcode, 0), "Barcode should not exist initially");

        // Create temporary Category and Supplier to link
        Category cat = new Category(0, "Test Cat for Prod", "Temp Category");
        categoryDAO.insert(cat);
        List<Category> allCats = categoryDAO.getAll();
        int catId = allCats.stream().filter(c -> "Test Cat for Prod".equals(c.getName())).findFirst().get().getId();

        Supplier sup = new Supplier(0, "Test Sup for Prod", "Contact Person", "9998887776", "testsup@prod.com", "Test Address");
        supplierDAO.insert(sup);
        List<Supplier> allSups = supplierDAO.getAll();
        int supId = allSups.stream().filter(s -> "Test Sup for Prod".equals(s.getName())).findFirst().get().getId();

        // 2. Test Insert Product
        Product p = new Product(0, testBarcode, testName, catId, testBrand, testBuyPrice, testSellPrice, testQuantity, null, supId, "Organic honey jar");
        boolean insertResult = productDAO.insert(p);
        assertTrue(insertResult, "Product insertion should be successful");

        // 3. Test Retrieval of all products
        List<Product> allProducts = productDAO.getAll();
        assertNotNull(allProducts, "Products list should not be null");
        assertTrue(allProducts.size() > 0, "Products list should contain at least one element");
        
        Product insertedProd = allProducts.stream().filter(pr -> testBarcode.equals(pr.getBarcode())).findFirst().orElse(null);
        assertNotNull(insertedProd, "Inserted product should be found in list");
        int generatedId = insertedProd.getId();
        assertTrue(generatedId > 0, "Generated ID should be positive");
        assertEquals("Test Cat for Prod", insertedProd.getCategoryName(), "Category name should be joined correctly");
        assertEquals("Test Sup for Prod", insertedProd.getSupplierName(), "Supplier name should be joined correctly");

        // 4. Test Low Stock Filtering
        List<Product> lowStockProducts = productDAO.getLowStock();
        assertNotNull(lowStockProducts, "Low stock list should not be null");
        boolean containsInserted = lowStockProducts.stream().anyMatch(pr -> generatedId == pr.getId());
        assertTrue(containsInserted, "Product with quantity 5 should appear in low stock list");

        // 5. Test GetById
        Product fetchedProd = productDAO.getById(generatedId);
        assertNotNull(fetchedProd, "Should retrieve product by ID");
        assertEquals(testName, fetchedProd.getName());
        assertEquals(testBarcode, fetchedProd.getBarcode());

        // 6. Test Barcode Exists Validation
        assertTrue(productDAO.isBarcodeExists(testBarcode, 0), "Barcode should exist now");
        assertFalse(productDAO.isBarcodeExists(testBarcode, generatedId), "Barcode should not match when excluding its own ID");

        // 7. Test Update
        String updatedName = "Test Organic Honey 500g Updated";
        int updatedQty = 50; // No longer low stock
        fetchedProd.setName(updatedName);
        fetchedProd.setQuantity(updatedQty);

        boolean updateResult = productDAO.update(fetchedProd);
        assertTrue(updateResult, "Product update should succeed");

        Product verifiedUpdate = productDAO.getById(generatedId);
        assertEquals(updatedName, verifiedUpdate.getName());
        assertEquals(updatedQty, verifiedUpdate.getQuantity());

        // 8. Test Delete Product, Category, and Supplier
        assertTrue(productDAO.delete(generatedId), "Product deletion should succeed");
        assertNull(productDAO.getById(generatedId), "Deleted product should return null");

        // Cleanup temporary category and supplier
        categoryDAO.delete(catId);
        supplierDAO.delete(supId);
    }
}
