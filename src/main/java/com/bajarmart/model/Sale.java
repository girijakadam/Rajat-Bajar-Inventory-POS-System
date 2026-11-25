package com.bajarmart.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a POS Sale transaction.
 * 
 * @author Bajar Mart Team
 */
public class Sale implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String invoiceNumber;
    private Timestamp saleDate;
    private double discount;
    private double gst;
    private double totalAmount;
    private String paymentMode;
    private Integer customerId;
    private Integer cashierId;

    // Joined display fields
    private String customerName;
    private String customerMobile;
    private String cashierName;

    // List of items in this invoice
    private List<SaleItem> items = new ArrayList<>();

    public Sale() {
    }

    public Sale(int id, String invoiceNumber, Timestamp saleDate, double discount, double gst, 
                double totalAmount, String paymentMode, Integer customerId, Integer cashierId) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.saleDate = saleDate;
        this.discount = discount;
        this.gst = gst;
        this.totalAmount = totalAmount;
        this.paymentMode = paymentMode;
        this.customerId = customerId;
        this.cashierId = cashierId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Timestamp getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Timestamp saleDate) {
        this.saleDate = saleDate;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double gst) {
        this.gst = gst;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getCashierId() {
        return cashierId;
    }

    public void setCashierId(Integer cashierId) {
        this.cashierId = cashierId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public void setCustomerMobile(String customerMobile) {
        this.customerMobile = customerMobile;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }
}
