package com.bajarmart.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Security utility class for hashing and verifying passwords using BCrypt.
 * Protects database credentials from plaintext exposures.
 * 
 * @author Bajar Mart Team
 */
public class PasswordHasher {

    /**
     * Generates a BCrypt hash for a plain text password.
     * 
     * @param password the plain text password to hash
     * @return the BCrypt hash string
     */
    public static String hashPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    /**
     * Verifies if the plain text password matches the stored BCrypt hash.
     * Supports backward-compatible plaintext check for legacy seeded databases.
     * 
     * @param password       the plain text password to verify
     * @param hashedPassword the stored BCrypt hash
     * @return true if it matches, false otherwise
     */
    public static boolean checkPassword(String password, String hashedPassword) {
        if (password == null || hashedPassword == null) {
            return false;
        }
        try {
            if (hashedPassword.startsWith("$2a$") || hashedPassword.startsWith("$2b$") || hashedPassword.startsWith("$2y$")) {
                return BCrypt.checkpw(password, hashedPassword);
            } else {
                // Fallback for legacy plain text entries in pre-migration database
                return password.equals(hashedPassword);
            }
        } catch (Exception e) {
            return password.equals(hashedPassword);
        }
    }
}
