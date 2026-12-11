// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "pantry_items")
public class PantryItemEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String quantity;
    private boolean isAvailable;

    public PantryItemEntity() {
        this.isAvailable = true;
    }

    @Ignore
    public PantryItemEntity(String name, String quantity) {
        this.name = name;
        this.quantity = quantity;
        this.isAvailable = true;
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

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
