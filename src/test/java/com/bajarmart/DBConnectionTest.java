package com.bajarmart;

import com.bajarmart.util.DBConnection;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic JUnit verification to test database connection.
 */
public class DBConnectionTest {

    @Test
    public void testConnection() {
        System.out.println("Testing database connection...");
        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM categories")) {
                assertTrue(rs.next(), "Query should execute successfully");
                int count = rs.getInt(1);
                System.out.println("Connection successful! Total Categories: " + count);
                assertTrue(count >= 0, "Categories count should be non-negative");
            }
        } catch (Exception e) {
            System.err.println("Database connection test failed! Details: " + e.getMessage());
            fail("Failed to connect to database: " + e.getMessage());
        }
    }
}
