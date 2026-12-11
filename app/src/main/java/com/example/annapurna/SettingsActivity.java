// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class SettingsActivity extends BaseActivity {

    private RadioGroup rgAppearance;
    private RadioGroup rgThemes;
    private ExecutorService diskExecutor;

    private final ActivityResultLauncher<String> createJsonLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), uri -> {
                if (uri != null) exportRecipesToJson(uri);
            });

    private final ActivityResultLauncher<String[]> openJsonLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) importRecipesFromJson(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        diskExecutor = ((AnnapurnaApp) getApplication()).getDiskIOExecutor();

        ImageView btnBack = findViewById(R.id.btnBack);
        rgAppearance = findViewById(R.id.rgAppearance);
        rgThemes = findViewById(R.id.rgThemes);
        SwitchMaterial switchCookingMode = findViewById(R.id.switchCookingMode);
        MaterialButton btnExportJson = findViewById(R.id.btnExportJson);
        MaterialButton btnImportJson = findViewById(R.id.btnImportJson);
        MaterialButton btnLoadSamples = findViewById(R.id.btnLoadSamples);
        MaterialButton btnClearData = findViewById(R.id.btnClearData);
        MaterialButton btnAboutUs = findViewById(R.id.btnAboutUs);

        btnBack.setOnClickListener(v -> finish());

        setSelectedAppearanceRadio();
        if (rgAppearance != null) {
            rgAppearance.setOnCheckedChangeListener((group, checkedId) -> {
                int selectedMode = ThemeHelper.APPEARANCE_SYSTEM;
                if (checkedId == R.id.rbAppearanceLight) selectedMode = ThemeHelper.APPEARANCE_LIGHT;
                else if (checkedId == R.id.rbAppearanceDark) selectedMode = ThemeHelper.APPEARANCE_DARK;

                if (ThemeHelper.getSavedAppearance(this) != selectedMode) {
                    ThemeHelper.saveAppearance(this, selectedMode);
                    TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
                }
            });
        }

        setSelectedThemeRadio();

        rgThemes.setOnCheckedChangeListener((group, checkedId) -> {
            String selectedTheme = ThemeHelper.THEME_KESAR;

            if (checkedId == R.id.rbTulsi) selectedTheme = ThemeHelper.THEME_TULSI;
            else if (checkedId == R.id.rbMitti) selectedTheme = ThemeHelper.THEME_MITTI;
            else if (checkedId == R.id.rbMasala) selectedTheme = ThemeHelper.THEME_MASALA;
            else if (checkedId == R.id.rbHaldi) selectedTheme = ThemeHelper.THEME_HALDI;

            String currentTheme = ThemeHelper.getSavedKitchenTheme(this);
            if (!currentTheme.equals(selectedTheme)) {
                ThemeHelper.saveKitchenTheme(this, selectedTheme);
                TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
                recreate();
            }
        });

        switchCookingMode.setChecked(ThemeHelper.isCookingModeEnabled(this));
        switchCookingMode.setOnCheckedChangeListener((btn, isChecked) ->
                ThemeHelper.setCookingModeEnabled(this, isChecked)
        );

        btnExportJson.setOnClickListener(v -> createJsonLauncher.launch("Annapurna_Backup.json"));
        btnImportJson.setOnClickListener(v -> openJsonLauncher.launch(new String[]{"application/json"}));
        btnLoadSamples.setOnClickListener(v -> confirmLoadSampleRecipes());
        btnClearData.setOnClickListener(v -> showSelectiveDeleteDialog());
        btnAboutUs.setOnClickListener(v -> startActivity(new Intent(SettingsActivity.this, AboutActivity.class)));
    }

    private void setSelectedAppearanceRadio() {
        if (rgAppearance == null) return;
        int mode = ThemeHelper.getSavedAppearance(this);
        int activeId = R.id.rbAppearanceSystem;
        if (mode == ThemeHelper.APPEARANCE_LIGHT) activeId = R.id.rbAppearanceLight;
        else if (mode == ThemeHelper.APPEARANCE_DARK) activeId = R.id.rbAppearanceDark;
        rgAppearance.check(activeId);
    }

    private void setSelectedThemeRadio() {
        String theme = ThemeHelper.getSavedKitchenTheme(this);

        int activeRadioId = R.id.rbKesar;
        if (ThemeHelper.THEME_TULSI.equals(theme)) activeRadioId = R.id.rbTulsi;
        else if (ThemeHelper.THEME_MITTI.equals(theme)) activeRadioId = R.id.rbMitti;
        else if (ThemeHelper.THEME_MASALA.equals(theme)) activeRadioId = R.id.rbMasala;
        else if (ThemeHelper.THEME_HALDI.equals(theme)) activeRadioId = R.id.rbHaldi;

        rgThemes.check(activeRadioId);
    }

    private void confirmLoadSampleRecipes() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_load_samples_title)
                .setMessage(R.string.dialog_load_samples_message)
                .setPositiveButton(R.string.action_load_recipes, (dialog, which) -> loadSampleRecipes())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void loadSampleRecipes() {
        diskExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<RecipeEntity> existing = db.recipeDao().getAllRecipesList();
            List<RecipeEntity> starters = SampleRecipeSeeder.createStarterRecipes();
            List<RecipeEntity> unique = BackupHelper.deduplicateNewRecipes(existing, starters);

            for (RecipeEntity recipe : unique) {
                db.recipeDao().insertRecipe(recipe);
            }
            if (!unique.isEmpty()) {
                TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
            }

            final int added = unique.size();
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    if (added == 0) {
                        Toast.makeText(this, R.string.toast_sample_recipes_already_exist, Toast.LENGTH_SHORT).show();
                    } else {
                        String msg = getResources().getQuantityString(
                                R.plurals.toast_sample_recipes_loaded_plurals, added, added);
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }

    private void showSelectiveDeleteDialog() {
        diskExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<RecipeEntity> recipeList = db.recipeDao().getAllRecipesList();

            if (recipeList == null || recipeList.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_no_recipes_to_delete, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            String[] recipeTitles = new String[recipeList.size()];
            boolean[] checkedItems = new boolean[recipeList.size()];

            for (int i = 0; i < recipeList.size(); i++) {
                recipeTitles[i] = recipeList.get(i).getName();
                checkedItems[i] = false;
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_delete_selected_title)
                        .setMultiChoiceItems(recipeTitles, checkedItems, (dialog, which, isChecked) ->
                                checkedItems[which] = isChecked)
                        .setPositiveButton(R.string.action_delete_selected, (dialog, which) -> {
                            List<Integer> idsToDelete = new ArrayList<>();
                            for (int i = 0; i < checkedItems.length; i++) {
                                if (checkedItems[i]) {
                                    idsToDelete.add(recipeList.get(i).getId());
                                }
                            }
                            if (!idsToDelete.isEmpty()) {
                                deleteSelectedRecipes(idsToDelete);
                            } else {
                                Toast.makeText(this, R.string.toast_no_recipes_selected, Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton(R.string.action_cancel, null)
                        .show();
            });
        });
    }

    private void deleteSelectedRecipes(List<Integer> recipeIds) {
        diskExecutor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                db.mealPlanDao().deleteMealPlansByRecipeIds(recipeIds);
                db.recipeDao().deleteRecipesByIds(recipeIds);
                TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        String msg = getResources().getQuantityString(
                                R.plurals.toast_recipes_deleted_plurals, recipeIds.size(), recipeIds.size());
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_delete_recipes_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void exportRecipesToJson(Uri uri) {
        diskExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            BackupHelper.BackupBundle bundle = new BackupHelper.BackupBundle();
            bundle.recipes.addAll(db.recipeDao().getAllRecipesList());
            bundle.mealPlans.addAll(db.mealPlanDao().getAllMealPlansList());
            bundle.groceryItems.addAll(db.groceryDao().getAllGroceryItemsList());
            bundle.pantryItems.addAll(db.pantryDao().getAllPantryItemsList());

            boolean success = BackupHelper.exportFullBackupToJson(getApplicationContext(), uri, bundle);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            success ? R.string.toast_export_success : R.string.toast_export_failed,
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void importRecipesFromJson(Uri uri) {
        diskExecutor.execute(() -> {
            BackupHelper.BackupBundle bundle = BackupHelper.importFullBackupFromJson(getApplicationContext(), uri);
            if (bundle.recipes.isEmpty() && bundle.mealPlans.isEmpty()
                    && bundle.groceryItems.isEmpty() && bundle.pantryItems.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_import_empty_or_failed, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<RecipeEntity> existingRecipes = db.recipeDao().getAllRecipesList();
            List<RecipeEntity> uniqueNew = BackupHelper.deduplicateNewRecipes(existingRecipes, bundle.recipes);
            int skippedDuplicates = bundle.recipes.size() - uniqueNew.size();

            Map<String, Integer> recipeIdsByName = new HashMap<>();
            for (RecipeEntity existing : existingRecipes) {
                if (existing.getName() != null) {
                    recipeIdsByName.put(existing.getName().trim().toLowerCase(Locale.ROOT), existing.getId());
                }
            }
            for (RecipeEntity recipe : uniqueNew) {
                long newId = db.recipeDao().insertRecipe(recipe);
                if (recipe.getName() != null) {
                    recipeIdsByName.put(recipe.getName().trim().toLowerCase(Locale.ROOT), (int) newId);
                }
            }

            // Restore meal plans (remapping recipeId by name when present)
            for (MealPlanEntity plan : bundle.mealPlans) {
                MealPlanEntity existingSlot = db.mealPlanDao().getMealPlan(plan.getDayOfWeek(), plan.getMealType());
                if (existingSlot == null) {
                    String nameKey = plan.getRecipeName() != null ? plan.getRecipeName().trim().toLowerCase(Locale.ROOT) : "";
                    Integer mappedId = recipeIdsByName.get(nameKey);
                    if (mappedId != null) {
                        plan.setRecipeId(mappedId);
                    }
                    db.mealPlanDao().insertOrUpdateMealPlan(plan);
                }
            }

            // Restore grocery items (avoid duplicates)
            Set<String> existingGrocery = new HashSet<>();
            for (GroceryItemEntity g : db.groceryDao().getAllGroceryItemsList()) {
                if (g.getName() != null) existingGrocery.add(g.getName().trim().toLowerCase(Locale.ROOT));
            }
            List<GroceryItemEntity> newGrocery = new ArrayList<>();
            for (GroceryItemEntity g : bundle.groceryItems) {
                String key = g.getName() != null ? g.getName().trim().toLowerCase(Locale.ROOT) : "";
                if (!key.isEmpty() && existingGrocery.add(key)) {
                    newGrocery.add(g);
                }
            }
            if (!newGrocery.isEmpty()) {
                db.groceryDao().insertGroceryItems(newGrocery);
            }

            // Restore pantry items (avoid duplicates)
            Set<String> existingPantry = new HashSet<>();
            for (PantryItemEntity p : db.pantryDao().getAllPantryItemsList()) {
                if (p.getName() != null) existingPantry.add(p.getName().trim().toLowerCase(Locale.ROOT));
            }
            for (PantryItemEntity p : bundle.pantryItems) {
                String key = p.getName() != null ? p.getName().trim().toLowerCase(Locale.ROOT) : "";
                if (!key.isEmpty() && existingPantry.add(key)) {
                    db.pantryDao().insertPantryItem(p);
                }
            }

            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());

            final int importedCount = uniqueNew.size();
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    String msg = getResources().getQuantityString(
                            R.plurals.toast_import_summary_plurals, importedCount, importedCount, skippedDuplicates);
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
