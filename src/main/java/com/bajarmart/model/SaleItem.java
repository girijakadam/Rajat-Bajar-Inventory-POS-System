package com.bajarmart.model;

import java.io.Serializable;

/**
 * Model class representing an individual item within a Sale transaction.
 * 
 * @author Bajar Mart Team
 */
public class SaleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int saleId;
    private Integer productId;
    private int quantity;
    private double sellingPrice;

    // Joined display fields
    private String productName;
    private String barcode;

    public SaleItem() {
    }

    public SaleItem(int id, int saleId, Integer productId, int quantity, double sellingPrice) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.quantity = quantity;
        this.sellingPrice = sellingPrice;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public double getSubtotal() {
        return quantity * sellingPrice;
    }
}
