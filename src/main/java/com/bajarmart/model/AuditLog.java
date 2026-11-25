package com.bajarmart.model;

import java.sql.Timestamp;

/**
 * Model class representing an Audit Log record.
 * Captures administrative actions (INSERT, UPDATE, DELETE, LOGIN) for data traceability.
 * 
 * @author Bajar Mart Team
 */
public class AuditLog {

    private Integer id;
    private Integer adminId;
    private String adminName;
    private String actionType;  // INSERT, UPDATE, DELETE, LOGIN
    private String targetTable; // products, categories, suppliers, customers, sales, admins
    private int recordId;
    private String details;
    private Timestamp createdAt;

    public AuditLog() {
    }

    public AuditLog(Integer adminId, String actionType, String targetTable, int recordId, String details) {
        this.adminId = adminId;
        this.actionType = actionType;
        this.targetTable = targetTable;
        this.recordId = recordId;
        this.details = details;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getTargetTable() {
        return targetTable;
    }

    public void setTargetTable(String targetTable) {
        this.targetTable = targetTable;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
