package com.bajarmart.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Model class representing an authenticated staff account in Rajat Bajar IMS.
 * Supports exactly two roles: SUPER_ADMIN and CASHIER.
 * 
 * @author Bajar Mart Team
 */
public class Admin implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private String role = Role.CASHIER.name(); // Default role: CASHIER
    private String status = "ACTIVE";          // ACTIVE, INACTIVE
    private Timestamp createdAt;
    private Timestamp lastLogin;

    /**
     * Default constructor.
     */
    public Admin() {
    }

    /**
     * Parameterized constructor for legacy compatibility.
     */
    public Admin(int id, String username, String passwordHash, String fullName) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    /**
     * Full parameterized constructor.
     */
    public Admin(int id, String username, String passwordHash, String fullName, 
                 String email, String phone, String role, String status) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = (role != null) ? role : Role.CASHIER.name();
        this.status = (status != null) ? status : "ACTIVE";
    }

    // Role Helper Methods
    public boolean isSuperAdmin() {
        return Role.SUPER_ADMIN.name().equalsIgnoreCase(role);
    }

    public boolean isCashier() {
        return Role.CASHIER.name().equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }

    /**
     * Legacy alias for isCashier() to preserve compatibility with existing templates.
     */
    public boolean isAdmin() {
        return isCashier();
    }

    /**
     * Customer login role is permanently removed.
     */
    public boolean isCustomer() {
        return false;
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public String getRoleDisplayName() {
        Role r = Role.fromString(role);
        return (r != null) ? r.getDisplayName() : role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }
}
