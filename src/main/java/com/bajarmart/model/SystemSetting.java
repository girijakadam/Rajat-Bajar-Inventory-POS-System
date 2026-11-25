package com.bajarmart.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Model class representing application-level and privacy settings.
 * 
 * @author Bajar Mart Team
 */
public class SystemSetting implements Serializable {
    private static final long serialVersionUID = 1L;

    private String key;
    private String value;
    private String group;
    private String description;
    private Timestamp updatedAt;
    private Integer updatedBy;
    private String updatedByName;

    public SystemSetting() {
    }

    public SystemSetting(String key, String value, String group, String description) {
        this.key = key;
        this.value = value;
        this.group = group;
        this.description = description;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Integer updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }
}
