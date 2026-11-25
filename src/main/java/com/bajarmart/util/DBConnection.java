package com.bajarmart.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class to manage database connections.
 * Loads credentials from db.properties on classpath and provides SQL connections.
 * 
 * @author Bajar Mart Team
 */
public class DBConnection {
    
    private static final Properties properties = new Properties();

    static {
        // 1. First load from db.properties if present on classpath
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            } else {
                System.out.println("INFO: db.properties not found on classpath, relying on System Properties or Environment Variables.");
            }
        } catch (IOException ex) {
            System.err.println("WARNING: Failed to load db.properties: " + ex.getMessage());
        }

        // 2. Override with Environment Variables if defined
        overrideFromEnv("DB_DRIVER", "db.driver");
        overrideFromEnv("DB_URL", "db.url");
        overrideFromEnv("DB_USERNAME", "db.username");
        overrideFromEnv("DB_PASSWORD", "db.password");

        // 3. Override with System Properties if defined
        overrideFromSystemProperty("db.driver");
        overrideFromSystemProperty("db.url");
        overrideFromSystemProperty("db.username");
        overrideFromSystemProperty("db.password");

        // Validate that we have the necessary properties
        if (properties.getProperty("db.driver") == null ||
            properties.getProperty("db.url") == null ||
            properties.getProperty("db.username") == null) {
            System.err.println("CRITICAL: Database configuration is incomplete. Ensure db.properties is configured or environment variables/system properties are set.");
            throw new RuntimeException("Incomplete database configuration");
        }

        try {
            // Load and register the JDBC Driver
            Class.forName(properties.getProperty("db.driver"));
            System.out.println("Database Driver registered successfully.");
        } catch (ClassNotFoundException ex) {
            System.err.println("CRITICAL: MySQL Database Driver not found: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    private static void overrideFromEnv(String envKey, String propKey) {
        String value = System.getenv(envKey);
        if (value != null && !value.trim().isEmpty()) {
            properties.setProperty(propKey, value.trim());
        }
    }

    private static void overrideFromSystemProperty(String propKey) {
        String value = System.getProperty(propKey);
        if (value != null && !value.trim().isEmpty()) {
            properties.setProperty(propKey, value.trim());
        }
    }

    /**
     * Private constructor to prevent instantiation.
     */
    private DBConnection() {
        // Utility Class
    }

    /**
     * Obtains a new connection to the MySQL database.
     * 
     * @return a Connection object
     * @throws SQLException if database access fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            properties.getProperty("db.url"),
            properties.getProperty("db.username"),
            properties.getProperty("db.password")
        );
    }
}
