package com.bajarmart;

import com.bajarmart.dao.InventoryLogDAO;
import com.bajarmart.model.InventoryLog;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify InventoryLogDAO functionality.
 * 
 * @author Rajat Bajar Team
 */
public class InventoryLogDAOTest {

    private static InventoryLogDAO inventoryLogDAO;

    @BeforeAll
    public static void setUp() {
        inventoryLogDAO = new InventoryLogDAO();
    }

    @Test
    public void testInventoryLogRetrievalAndFiltering() {
        List<InventoryLog> allLogs = inventoryLogDAO.getAll();
        assertNotNull(allLogs, "Inventory logs list should not be null");

        int totalCount = inventoryLogDAO.getTotalMovementsCount();
        assertTrue(totalCount >= 0, "Total movements count should be non-negative");

        int stockInCount = inventoryLogDAO.getTotalStockInCount();
        assertTrue(stockInCount >= 0, "Stock in count should be non-negative");

        int stockOutCount = inventoryLogDAO.getTotalStockOutCount();
        assertTrue(stockOutCount >= 0, "Stock out count should be non-negative");

        int adjustmentCount = inventoryLogDAO.getTotalAdjustmentCount();
        assertTrue(adjustmentCount >= 0, "Adjustment count should be non-negative");

        List<InventoryLog> filtered = inventoryLogDAO.filterLogs(null, "STOCK_IN", null, null);
        assertNotNull(filtered, "Filtered logs should not be null");
    }
}
