// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.room.Entity;
import androidx.room.Fts4;
import androidx.room.PrimaryKey;

/**
 * Room virtual FTS4 table for fast full-text search across recipe name, ingredients, and instructions.
 */
@Fts4(contentEntity = RecipeEntity.class)
@Entity(tableName = "recipes_fts")
public class RecipeFtsEntity {

    @PrimaryKey
    private int rowid;

    private String name;
    private String ingredients;
    private String instructions;

    public RecipeFtsEntity(int rowid, String name, String ingredients, String instructions) {
        this.rowid = rowid;
        this.name = name;
        this.ingredients = ingredients;
        this.instructions = instructions;
    }

    public int getRowid() {
        return rowid;
    }

    public void setRowid(int rowid) {
        this.rowid = rowid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
