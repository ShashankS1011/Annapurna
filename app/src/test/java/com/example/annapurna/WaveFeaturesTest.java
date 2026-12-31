// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class WaveFeaturesTest {

    @Test
    public void kitchenFeatureHelpersParseStepTimersFractionsAllergensAndMultiTimers() {
        assertEquals(Arrays.asList(10, 25),
                KitchenFeatureHelpers.parseStepTimersMinutes("Simmer 10 mins, then bake 25 minutes."));
        assertEquals("1 1/3", KitchenFeatureHelpers.formatKitchenFraction(1.33333));
        assertEquals("1/2", KitchenFeatureHelpers.formatKitchenFraction(0.5));
        assertEquals("3", KitchenFeatureHelpers.formatKitchenFraction(3.0));

        List<String> allergens = KitchenFeatureHelpers.detectAllergens("200g paneer, 2 tbsp peanuts, 1 cup wheat flour, eggless cake");
        assertTrue(allergens.contains("Dairy"));
        assertTrue(allergens.contains("Peanuts"));
        assertTrue(allergens.contains("Gluten"));
        assertFalse(allergens.contains("Eggs"));

        KitchenFeatureHelpers.MultiTimerManager mgr = new KitchenFeatureHelpers.MultiTimerManager();
        assertTrue(mgr.startTimer("rice", "Rice", 15, 0L));
        assertTrue(mgr.startTimer("dal", "Dal", 20, 0L));
        assertTrue(mgr.startTimer("tadka", "Tadka", 5, 0L));
        assertFalse(mgr.startTimer("extra", "Extra", 2, 0L));
        assertEquals(1, mgr.popFinished(6 * 60_000L).size());
        assertEquals(2, mgr.getTimers().size());

        Context context = RuntimeEnvironment.getApplication();
        KitchenFeatureHelpers.savePreferredServings(context, 42, 6);
        assertEquals(6, KitchenFeatureHelpers.getPreferredServings(context, 42, 2));
        Set<Integer> checks = new HashSet<>(Arrays.asList(0, 2));
        KitchenFeatureHelpers.saveCheckedIngredients(context, 42, checks);
        assertEquals(checks, KitchenFeatureHelpers.loadCheckedIngredients(context, 42));
    }

    @Test
    public void encryptedBackupRoundTripSucceedsAndRejectsWrongPassphrase() throws Exception {
        String payload = "{\"recipes\":[{\"name\":\"Masala Chai\"}]}";
        char[] pass = "mySecretPass".toCharArray();
        String enc = EncryptedBackupUtil.encryptUtf8(payload, pass);
        assertTrue(EncryptedBackupUtil.isEncryptedPayload(enc));
        assertEquals(payload, EncryptedBackupUtil.decryptUtf8(enc, "mySecretPass".toCharArray()));

        boolean threw = false;
        try {
            EncryptedBackupUtil.decryptUtf8(enc, "wrongPass".toCharArray());
        } catch (Exception e) {
            threw = true;
        }
        assertTrue(threw);
    }

    @Test
    public void fuzzySearchAndSavedPresetsWork() {
        assertTrue(SmartCollectionsAndFuzzySearch.fuzzyMatches("Shahi Paneer Masala", "paner"));
        assertTrue(SmartCollectionsAndFuzzySearch.fuzzyMatches("Hyderabadi Biryani", "biriyani"));
        assertFalse(SmartCollectionsAndFuzzySearch.fuzzyMatches("Palak Soup", "jalebi"));

        Context context = RuntimeEnvironment.getApplication();
        SmartCollectionsAndFuzzySearch.savePreset(context,
                new SmartCollectionsAndFuzzySearch.SavedPreset("High Protein Meals", RecipeFilterHelper.CATEGORY_HIGH_PROTEIN, "", RecipeFilterHelper.SORT_QUICKEST));
        assertEquals("High Protein Meals", SmartCollectionsAndFuzzySearch.loadPresets(context).get(0).name);
        SmartCollectionsAndFuzzySearch.deletePreset(context, "High Protein Meals");
        assertTrue(SmartCollectionsAndFuzzySearch.loadPresets(context).isEmpty());
    }

    @Test
    public void groceryMergeAndAisleFormattingWork() {
        assertEquals("450g", GroceryMergeAndAisleHelper.mergeQuantityLabels("200g", "250g"));
        assertEquals("1 1/2 cup", GroceryMergeAndAisleHelper.mergeQuantityLabels("1 cup", "1/2 cup"));
        GroceryItemEntity i1 = new GroceryItemEntity("200g Paneer", "Curry");
        GroceryItemEntity i2 = new GroceryItemEntity("2 Onions", "Curry");
        i2.setPurchased(true);
        String formatted = GroceryMergeAndAisleHelper.formatGroceryListByAisle(
                Arrays.asList(i1, i2), Arrays.asList("Dairy", "Produce"), true);
        assertTrue(formatted.indexOf("Dairy:") < formatted.indexOf("Produce:"));
        assertTrue(formatted.contains("[ ] 200g Paneer"));
        assertTrue(formatted.contains("[x] 2 Onions"));
    }

    @Test
    public void mealPlannerTotalsAndScopeFilteringWork() {
        RecipeEntity r1 = new RecipeEntity("Oats", "Chef", "Breakfast", "");
        r1.setId(1);
        r1.setCalories("350");
        r1.setProtein("20");
        r1.setCarbs("45");
        r1.setFats("8");
        r1.setFiber("6");
        Map<Integer, RecipeEntity> map = new HashMap<>();
        map.put(1, r1);

        MealPlanEntity mon = new MealPlanEntity("Monday", "Breakfast", 1, "Oats");
        MealPlanEntity wed = new MealPlanEntity("Wednesday", "Breakfast", 1, "Oats");
        MealPlanEntity fri = new MealPlanEntity("Friday", "Breakfast", 1, "Oats");
        List<MealPlanEntity> all = Arrays.asList(mon, wed, fri);

        assertEquals(1, MealPlannerNutritionHelper.filterByScope(all, MealPlannerNutritionHelper.SCOPE_TODAY, "Monday").size());
        assertEquals(2, MealPlannerNutritionHelper.filterByScope(all, MealPlannerNutritionHelper.SCOPE_NEXT_3_DAYS, "Monday").size());
        assertEquals(3, MealPlannerNutritionHelper.filterByScope(all, MealPlannerNutritionHelper.SCOPE_WEEK, "Monday").size());
        MealPlannerNutritionHelper.NutritionTotals totals = MealPlannerNutritionHelper.computeTotals(all, map);
        assertEquals(1050.0, totals.calories, 0.01);
        assertEquals(60.0, totals.protein, 0.01);
    }

    @Test
    public void recipePrintHtmlAndBackupDiagnosticsFormatCleanly() {
        RecipeEntity recipe = new RecipeEntity("Dal Tadka", "Mom", "Main Course", "");
        recipe.setIngredients("1 cup dal\n2 tbsp ghee");
        recipe.setInstructions("Boil dal.\nAdd tadka.");
        recipe.setCalories("320");
        String html = RecipePrintHelper.buildPrintableHtml(recipe, 4);
        assertTrue(html.contains("Dal Tadka"));
        assertTrue(html.contains("Servings: 4"));
        assertTrue(html.contains("Contains: Dairy"));

        String preview = BackupDiagnosticsHelper.formatRestorePreview(42, 18, 6, 9, 3);
        assertTrue(preview.contains("42 recipes"));
        assertTrue(preview.contains("3 duplicates skipped"));

        Context context = RuntimeEnvironment.getApplication();
        String status = BackupDiagnosticsHelper.formatReminderStatusLine(context, 0L, true);
        assertTrue(status.contains("Last backup: Never"));

        // Safe no-op in unmocked JVM tests
        AppLog.warn("Test", "Smoke check", new RuntimeException("ok"));
        assertTrue(Collections.singletonList(status).size() == 1);
    }
}
