package com.tabish.leettrack.model;

import java.util.Date;

public class User {

    private String id;   // username
    private Boolean isActive;
    private Date createdAt;
    private Date lastSyncedAt;

    // getters and setters

    public String getId() {
        return id;
    }

    public Date getLastSyncedAt() {
        return lastSyncedAt;
    }

    public Date getCreatedAt() { return createdAt; }

    public Boolean isActive() { return  isActive; }

    public void setId(String id) {
        this.id = id;
    }

    public void setLastSyncedAt(Date lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public void setIsActive(Boolean isActive){ this.isActive = isActive; }
}