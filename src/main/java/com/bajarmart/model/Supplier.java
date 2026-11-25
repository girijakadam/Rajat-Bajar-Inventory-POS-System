package com.bajarmart.model;

import java.io.Serializable;

/**
 * Model class representing a Supplier.
 * 
 * @author Bajar Mart Team
 */
public class Supplier implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;

    /**
     * Default constructor.
     */
    public Supplier() {
    }

    /**
     * Parameterized constructor.
     * 
     * @param id the supplier ID
     * @param name the supplier name
     * @param contactPerson the contact person
     * @param phone the phone number
     * @param email the email address
     * @param address the physical address
     */
    public Supplier(int id, String name, String contactPerson, String phone, String email, String address) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
