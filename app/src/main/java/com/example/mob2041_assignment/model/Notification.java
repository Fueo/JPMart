package com.example.mob2041_assignment.model;

import java.io.Serializable;

public class Notification implements Serializable {
    private int id, type, seen;
    private String entityKey, createAt;

    public Notification(int id, int type, String entityKey, String createAt) {
        this.id = id;
        this.type = type;
        this.entityKey = entityKey;
        this.createAt = createAt;
    }

    public Notification(int type, String entityKey, String createAt) {
        this.type = type;
        this.entityKey = entityKey;
        this.createAt = createAt;
    }

    public Notification() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getEntityKey() {
        return entityKey;
    }

    public void setEntityKey(String entityKey) {
        this.entityKey = entityKey;
    }

    public String getCreateAt() {
        return createAt;
    }

    public void setCreateAt(String createAt) {
        this.createAt = createAt;
    }

    public int getSeen() { return seen; }

    public void setSeen(int seen) { this.seen = seen; }
}
