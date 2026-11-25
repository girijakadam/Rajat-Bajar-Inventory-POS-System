package com.bajarmart.model;

import java.io.Serializable;

/**
 * Model class representing a Product Category.
 * 
 * @author Bajar Mart Team
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String description;

    /**
     * Default constructor.
     */
    public Category() {
    }

    /**
     * Parameterized constructor.
     * 
     * @param id the category id
     * @param name the name of the category
     * @param description the description of the category
     */
    public Category(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
