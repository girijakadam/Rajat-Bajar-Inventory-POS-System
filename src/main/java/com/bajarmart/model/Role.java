package com.bajarmart.model;

/**
 * Enumeration representing the EXACT TWO user roles in the Rajat Bajar IMS:
 * 
 * - SUPER_ADMIN: Unrestricted access to all application modules (Dashboard overview, products CRUD,
 *   price management, stock/inventory logs, categories, suppliers, POS billing & invoices,
 *   sales analytics & reports, cashier account management, audit logs, system & privacy settings,
 *   and database backup/restore).
 * - CASHIER: Restricted strictly to POS billing, customer invoicing, product checkout, permitted
 *   discounts, recording customer details, selecting Cash/UPI/Card payment modes, printing invoices,
 *   viewing permitted billing history, and self profile password updates.
 * 
 * @author Bajar Mart Team
 */
public enum Role {
    SUPER_ADMIN("SUPER_ADMIN", "Super Admin"),
    CASHIER("CASHIER", "Cashier");

    private final String code;
    private final String displayName;

    Role(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        for (Role r : Role.values()) {
            if (r.code.equalsIgnoreCase(trimmed) || r.name().equalsIgnoreCase(trimmed)) {
                return r;
            }
        }
        // Backward compatibility: map legacy "ADMIN" to CASHIER
        if ("ADMIN".equalsIgnoreCase(trimmed)) {
            return CASHIER;
        }
        return null;
    }
}
