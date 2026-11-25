package com.bajarmart.model;

import java.io.Serializable;
import java.sql.Date;

/**
 * Model class representing a Product.
 * 
 * @author Bajar Mart Team
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String barcode;
    private String name;
    private Integer categoryId;
    private String brand;
    private double purchasePrice;
    private double sellingPrice;
    private int quantity;
    private Date expiryDate;
    private Integer supplierId;
    private String description;

    // Joined display fields
    private String categoryName;
    private String supplierName;

    /**
     * Default constructor.
     */
    public Product() {
    }

    /**
     * Parameterized constructor without imagePath.
     */
    public Product(int id, String barcode, String name, Integer categoryId, String brand, 
                   double purchasePrice, double sellingPrice, int quantity, Date expiryDate, 
                   Integer supplierId, String description) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;
        this.categoryId = categoryId;
        this.brand = brand;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.supplierId = supplierId;
        this.description = description;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }
}
