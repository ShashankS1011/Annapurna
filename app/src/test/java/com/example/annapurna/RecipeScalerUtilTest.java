package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RecipeScalerUtilTest {

    @Test
    public void testScaleIntegerAndDecimalIngredients() {
        assertEquals("4 cups Rice", RecipeScalerUtil.scaleIngredientLine("2 cups Rice", 2, 4));
        assertEquals("1 cup Rice", RecipeScalerUtil.scaleIngredientLine("2 cups Rice".replace("cups", "cup"), 2, 1));
        assertEquals("3 tbsp Ghee", RecipeScalerUtil.scaleIngredientLine("1.5 tbsp Ghee", 2, 4));
        assertEquals("100g Paneer", RecipeScalerUtil.scaleIngredientLine("200g Paneer", 2, 1));
    }

    @Test
    public void testScaleFractionsAndMixedFractions() {
        assertEquals("1 tsp Salt", RecipeScalerUtil.scaleIngredientLine("1/2 tsp Salt", 2, 4));
        assertEquals("3 cups Water", RecipeScalerUtil.scaleIngredientLine("1 1/2 cups Water", 2, 4));
        assertEquals("0.25 tsp Turmeric", RecipeScalerUtil.scaleIngredientLine("1/2 tsp Turmeric", 2, 1));
    }

    @Test
    public void testNonNumericIngredientRemainsUnchanged() {
        assertEquals("Salt to taste", RecipeScalerUtil.scaleIngredientLine("Salt to taste", 2, 6));
        assertEquals("", RecipeScalerUtil.scaleIngredientLine("   ", 2, 6));
    }

    @Test
    public void testScaleNutritionValues() {
        assertEquals("500", RecipeScalerUtil.scaleNutritionValue("250", 2, 4));
        assertEquals("125", RecipeScalerUtil.scaleNutritionValue("250", 2, 1));
        assertEquals("12.5", RecipeScalerUtil.scaleNutritionValue("25", 2, 1));
        assertEquals("N/A", RecipeScalerUtil.scaleNutritionValue("N/A", 2, 4));
    }

    @Test
    public void testMatchesPantryItemUsesWordBoundaries() {
        assertTrue(RecipeScalerUtil.matchesPantryItem("1 tbsp Olive Oil", "oil"));
        assertTrue(RecipeScalerUtil.matchesPantryItem("1/2 tsp Sea Salt", "Salt"));
        assertFalse(RecipeScalerUtil.matchesPantryItem("2 Boiled Eggs", "oil"));
        assertFalse(RecipeScalerUtil.matchesPantryItem("1 cup Basmati Rice", "ic"));
        assertFalse(RecipeScalerUtil.matchesPantryItem(null, "salt"));
        assertFalse(RecipeScalerUtil.matchesPantryItem("Salt", " "));
    }
}
