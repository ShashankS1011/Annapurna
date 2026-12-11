// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "meal_plans")
public class MealPlanEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String dayOfWeek; // "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    private String mealType;  // "Breakfast", "Lunch", "Snacks", "Dinner"
    private int recipeId;
    private String recipeName;

    public MealPlanEntity() {
    }

    @Ignore
    public MealPlanEntity(String dayOfWeek, String mealType, int recipeId, String recipeName) {
        this.dayOfWeek = dayOfWeek;
        this.mealType = mealType;
        this.recipeId = recipeId;
        this.recipeName = recipeName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }
}
