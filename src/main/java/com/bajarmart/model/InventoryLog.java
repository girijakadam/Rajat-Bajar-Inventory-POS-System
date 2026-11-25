package com.bajarmart.model;

import java.sql.Timestamp;

/**
 * Model class representing an Inventory Log entry.
 * Tracks stock movements including STOCK_IN, STOCK_OUT, SALE, and ADJUSTMENT.
 * 
 * @author Bajar Mart Team
 */
public class InventoryLog {

    private Integer id;
    private Integer productId;
    private String productName;
    private String productBarcode;
    private int quantityChanged;
    private String type; // STOCK_IN, STOCK_OUT, SALE, ADJUSTMENT
    private String remarks;
    private Timestamp createdAt;

    public InventoryLog() {
    }

    public InventoryLog(Integer productId, int quantityChanged, String type, String remarks) {
        this.productId = productId;
        this.quantityChanged = quantityChanged;
        this.type = type;
        this.remarks = remarks;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductBarcode() {
        return productBarcode;
    }

    public void setProductBarcode(String productBarcode) {
        this.productBarcode = productBarcode;
    }

    public int getQuantityChanged() {
        return quantityChanged;
    }

    public void setQuantityChanged(int quantityChanged) {
        this.quantityChanged = quantityChanged;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
