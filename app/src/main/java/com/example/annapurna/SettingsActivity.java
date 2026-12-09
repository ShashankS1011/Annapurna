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
import java.util.List;
import java.util.concurrent.ExecutorService;

public class SettingsActivity extends BaseActivity {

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
        rgThemes = findViewById(R.id.rgThemes);
        SwitchMaterial switchCookingMode = findViewById(R.id.switchCookingMode);
        MaterialButton btnExportJson = findViewById(R.id.btnExportJson);
        MaterialButton btnImportJson = findViewById(R.id.btnImportJson);
        MaterialButton btnClearData = findViewById(R.id.btnClearData);
        MaterialButton btnAboutUs = findViewById(R.id.btnAboutUs);

        btnBack.setOnClickListener(v -> finish());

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
                recreate();
            }
        });

        switchCookingMode.setChecked(ThemeHelper.isCookingModeEnabled(this));
        switchCookingMode.setOnCheckedChangeListener((btn, isChecked) ->
                ThemeHelper.setCookingModeEnabled(this, isChecked)
        );

        btnExportJson.setOnClickListener(v -> createJsonLauncher.launch("Annapurna_Recipes_Backup.json"));
        btnImportJson.setOnClickListener(v -> openJsonLauncher.launch(new String[]{"application/json"}));
        btnClearData.setOnClickListener(v -> showSelectiveDeleteDialog());
        btnAboutUs.setOnClickListener(v -> startActivity(new Intent(SettingsActivity.this, AboutActivity.class)));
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
                db.recipeDao().deleteRecipesByIds(recipeIds);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this,
                                getString(R.string.toast_recipes_deleted_count, recipeIds.size()),
                                Toast.LENGTH_SHORT).show();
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
            List<RecipeEntity> recipes = db.recipeDao().getAllRecipesList();
            boolean success = BackupHelper.exportRecipesToJson(getApplicationContext(), uri, recipes);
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
            List<RecipeEntity> imported = BackupHelper.importRecipesFromJson(getApplicationContext(), uri);
            if (imported.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_import_empty_or_failed, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            for (RecipeEntity recipe : imported) {
                db.recipeDao().insertRecipe(recipe);
            }
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            getString(R.string.toast_import_success_count, imported.size()),
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
