package com.bajarmart;

import com.bajarmart.dao.AuditLogDAO;
import com.bajarmart.model.AuditLog;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify AuditLogDAO functionality.
 * 
 * @author Rajat Bajar Team
 */
public class AuditLogDAOTest {

    private static AuditLogDAO auditLogDAO;

    @BeforeAll
    public static void setUp() {
        auditLogDAO = new AuditLogDAO();
    }

    @Test
    public void testAuditLogOperations() {
        // 1. Test Audit Log insertion
        boolean logged = auditLogDAO.logAction(1, "INSERT", "test_table", 999, "Automated unit test audit log entry.");
        assertTrue(logged, "Audit log insertion should be successful");

        // 2. Test Retrieval
        List<AuditLog> allLogs = auditLogDAO.getAll();
        assertNotNull(allLogs, "Audit logs list should not be null");
        assertTrue(allLogs.size() > 0, "Audit logs list should contain at least one entry");

        // 3. Test Filter
        List<AuditLog> filtered = auditLogDAO.filterLogs("INSERT", "test_table", null, null);
        assertNotNull(filtered, "Filtered audit logs should not be null");

        // 4. Test Counters
        int totalLogs = auditLogDAO.getTotalLogsCount();
        assertTrue(totalLogs > 0, "Total logs count should be positive");
    }
}
