// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BackupHelperTest {

    @Test
    public void testRoundTripSerializationPreservesAllFields() throws Exception {
        RecipeEntity recipe = new RecipeEntity("Dal Tadka", "Dadi", "Main Course", "https://youtu.be/abc123");
        recipe.setIngredients("1 cup Toor Dal\n1 tsp Turmeric");
        recipe.setInstructions("1. Boil dal.\n2. Add tadka.");
        recipe.setPrepTimeMinutes(10);
        recipe.setCookTimeMinutes(25);
        recipe.setServings(4);
        recipe.setDifficulty("Easy");
        recipe.setCalories("220");
        recipe.setProtein("11");
        recipe.setCarbs("32");
        recipe.setFats("5");
        recipe.setSecretTip("Use pure cow ghee for tadka");
        recipe.setFavorite(true);
        recipe.setVideoSource(LinkParserUtil.SOURCE_YOUTUBE);

        BackupHelper.BackupBundle bundle = new BackupHelper.BackupBundle();
        bundle.recipes.add(recipe);
        bundle.mealPlans.add(new MealPlanEntity("Monday", "Dinner", 1, "Dal Tadka"));
        bundle.groceryItems.add(new GroceryItemEntity("1 cup Toor Dal", "Dal Tadka"));
        bundle.pantryItems.add(new PantryItemEntity("Turmeric", "100g"));

        String json = BackupHelper.serializeBackupBundleToJsonString(bundle);
        BackupHelper.BackupBundle restored = BackupHelper.parseBackupBundleFromJsonString(json);

        assertEquals(1, restored.recipes.size());
        RecipeEntity out = restored.recipes.get(0);
        assertEquals("Dal Tadka", out.getName());
        assertEquals("Dadi", out.getChef());
        assertEquals(4, out.getServings());
        assertEquals("1 cup Toor Dal\n1 tsp Turmeric", out.getIngredients());
        assertEquals("1. Boil dal.\n2. Add tadka.", out.getInstructions());
        assertEquals(10, out.getPrepTimeMinutes());
        assertEquals(25, out.getCookTimeMinutes());
        assertEquals("Easy", out.getDifficulty());
        assertEquals("220", out.getCalories());
        assertTrue(out.isFavorite());

        assertEquals(1, restored.mealPlans.size());
        assertEquals("Monday", restored.mealPlans.get(0).getDayOfWeek());
        assertEquals("Dal Tadka", restored.mealPlans.get(0).getRecipeName());

        assertEquals(1, restored.groceryItems.size());
        assertEquals("1 cup Toor Dal", restored.groceryItems.get(0).getName());

        assertEquals(1, restored.pantryItems.size());
        assertEquals("Turmeric", restored.pantryItems.get(0).getName());
        assertEquals("100g", restored.pantryItems.get(0).getQuantity());
    }

    @Test
    public void testDeduplicateNewRecipes() {
        RecipeEntity existing = new RecipeEntity("Poha", "Mom", "Breakfast", "");
        RecipeEntity duplicate = new RecipeEntity(" poha ", "mom", "Breakfast", "");
        RecipeEntity brandNew = new RecipeEntity("Upma", "Mom", "Breakfast", "");

        List<RecipeEntity> deduped = BackupHelper.deduplicateNewRecipes(
                Collections.singletonList(existing),
                Arrays.asList(duplicate, brandNew)
        );
        assertEquals(1, deduped.size());
        assertEquals("Upma", deduped.get(0).getName());
    }

    @Test
    public void testLegacyArrayBackupCompatibility() throws Exception {
        String legacyJson = "[{\"name\":\"Poha\",\"chef\":\"Mom\",\"category\":\"Breakfast\",\"videoPath\":\"\"}]";
        List<RecipeEntity> restored = BackupHelper.parseRecipesFromJsonString(legacyJson);
        assertEquals(1, restored.size());
        assertEquals("Poha", restored.get(0).getName());
        assertEquals("Mom", restored.get(0).getChef());
        assertEquals(2, restored.get(0).getServings());
    }
}
