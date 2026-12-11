// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MealPlannerAndGroceryTest {

    @Test
    public void testGroceryItemEntityCreation() {
        GroceryItemEntity item = new GroceryItemEntity("Paneer 200g", "Paneer Tikka");
        assertEquals("Paneer 200g", item.getName());
        assertEquals("Paneer Tikka", item.getSource());
        assertFalse(item.isPurchased());
        assertTrue(item.getTimestamp() > 0);

        item.setPurchased(true);
        assertTrue(item.isPurchased());
    }

    @Test
    public void testMealPlanEntityCreation() {
        MealPlanEntity plan = new MealPlanEntity("Monday", "Breakfast", 10, "Poha");
        assertEquals("Monday", plan.getDayOfWeek());
        assertEquals("Breakfast", plan.getMealType());
        assertEquals(10, plan.getRecipeId());
        assertEquals("Poha", plan.getRecipeName());
    }

    @Test
    public void testPantryItemEntityCreation() {
        PantryItemEntity pantry = new PantryItemEntity("Turmeric", "100g");
        assertEquals("Turmeric", pantry.getName());
        assertEquals("100g", pantry.getQuantity());
        assertTrue(pantry.isAvailable());

        pantry.setAvailable(false);
        assertFalse(pantry.isAvailable());
    }
}
