// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "grocery_items", indices = {@Index(value = {"isPurchased"})})
public class GroceryItemEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String source; // e.g. "Paneer Tikka", "Weekly Plan", "Manual"
    private boolean isPurchased;
    private long timestamp;

    public GroceryItemEntity() {
        this.timestamp = System.currentTimeMillis();
    }

    @Ignore
    public GroceryItemEntity(String name, String source) {
        this.name = name;
        this.source = source;
        this.isPurchased = false;
        this.timestamp = System.currentTimeMillis();
    }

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

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public boolean isPurchased() {
        return isPurchased;
    }

    public void setPurchased(boolean purchased) {
        isPurchased = purchased;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
