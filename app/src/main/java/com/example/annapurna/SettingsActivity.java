// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;

import com.example.annapurna.databinding.ActivitySettingsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

public class SettingsActivity extends BaseActivity {

    private RadioGroup rgAppearance;
    private RadioGroup rgThemes;
    private ExecutorService diskExecutor;
    private boolean pendingZipIncludeVideos = false;
    private ActivitySettingsBinding binding;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                NotificationPermissionHelper.onPermissionResult(this, Boolean.TRUE.equals(granted));
                // Optional: the launch-time reminder dialog still works if denied.
            });

    private final ActivityResultLauncher<String> createJsonLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), uri -> {
                if (uri != null) exportBackup(uri, false, false);
            });

    private final ActivityResultLauncher<String> createZipLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/zip"), uri -> {
                if (uri != null) exportBackup(uri, true, pendingZipIncludeVideos);
            });

    private final ActivityResultLauncher<String> pantryExpiryPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                boolean granted = Boolean.TRUE.equals(isGranted);
                NotificationPermissionHelper.onPermissionResult(this, granted);
                if (granted) {
                    diskExecutor.execute(
                            () -> PantryExpiryNotifier.checkAndNotify(getApplicationContext()));
                }
            });

    private final ActivityResultLauncher<String[]> openBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) importBackup(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        restoreScrollPosition(savedInstanceState);

        diskExecutor = ((AnnapurnaApp) getApplication()).getDiskIOExecutor();

        rgAppearance = binding.rgAppearance;
        rgThemes = binding.rgThemes;

        binding.btnBack.setOnClickListener(v -> finish());

        setSelectedLanguageRadio();
        setSelectedAppearanceRadio();
        setSelectedThemeRadio();


        binding.switchCookingMode.setChecked(ThemeHelper.isCookingModeEnabled(this));
        binding.switchCookingMode.setOnCheckedChangeListener((btn, isChecked) ->
                ThemeHelper.setCookingModeEnabled(this, isChecked)
        );

        binding.switchTranslateImports.setChecked(ThemeHelper.isTranslateImportsEnabled(this));
        binding.switchTranslateImports.setOnCheckedChangeListener((btn, isChecked) ->
                ThemeHelper.setTranslateImportsEnabled(this, isChecked)
        );

        binding.switchIncludeSourceLink.setChecked(
                ThemeHelper.isIncludeSourceLinkInTextShareEnabled(this));
        binding.switchIncludeSourceLink.setOnCheckedChangeListener((btn, isChecked) ->
                ThemeHelper.setIncludeSourceLinkInTextShareEnabled(this, isChecked));


        binding.switchPantryExpiryNotifications.setChecked(
                ThemeHelper.isPantryExpiryNotificationsEnabled(this));
        binding.switchPantryExpiryNotifications.setOnCheckedChangeListener((btn, isChecked) -> {
            ThemeHelper.setPantryExpiryNotificationsEnabled(this, isChecked);
            if (isChecked) {
                PantryExpiryNotifier.schedulePeriodicCheck(this);
                if (!NotificationPermissionHelper.isPermissionGranted(this)) {
                    NotificationPermissionHelper.requestIfNeeded(
                            this, pantryExpiryPermissionLauncher);
                } else {
                    diskExecutor.execute(
                            () -> PantryExpiryNotifier.checkAndNotify(getApplicationContext()));
                }
            } else {
                PantryExpiryNotifier.cancelPeriodicCheck(this);
            }
        });

        setUpBackupReminderControls();

        binding.btnExportJson.setOnClickListener(v -> showExportFormatDialog());
        binding.btnImportJson.setOnClickListener(v -> openBackupLauncher.launch(new String[]{
                "application/zip",
                "application/x-zip-compressed",
                "application/json",
                "application/octet-stream"
        }));
        binding.btnLoadSamples.setOnClickListener(v -> confirmLoadSampleRecipes());
        binding.btnShareQr.setOnClickListener(v -> QrCodeDialogHelper.showShareQrDialog(this));
        binding.btnClearData.setOnClickListener(v -> showSelectiveDeleteDialog());
        binding.btnAboutUs.setOnClickListener(v -> startActivity(new Intent(SettingsActivity.this, AboutActivity.class)));
        binding.btnCheckUpdates.setOnClickListener(v -> performUpdateCheck());
        binding.txtAppVersion.setText(getString(R.string.version_label, BuildConfig.VERSION_NAME));
        binding.txtAppVersion.setOnLongClickListener(v -> {
            showStorageBreakdownDialog();
            return true;
        });
    }

    private void showStorageBreakdownDialog() {
        diskExecutor.execute(() -> {
            ReliabilityAndStorageUtil.StorageBreakdown info =
                    ReliabilityAndStorageUtil.computeStorageBreakdown(this);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    new MaterialAlertDialogBuilder(this)
                            .setTitle(R.string.settings_storage_breakdown_title)
                            .setMessage(info.summaryText())
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                }
            });
        });
    }

    private void performUpdateCheck() {
        Toast.makeText(this, R.string.toast_checking_for_updates, Toast.LENGTH_SHORT).show();
        UpdateChecker.checkForUpdates(this, diskExecutor, new UpdateChecker.UpdateCheckCallback() {
            private boolean checkFailed;

            @Override
            public void onError(String message) {
                checkFailed = true;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    binding.txtUpdateStatus.setVisibility(android.view.View.GONE);
                    Toast.makeText(SettingsActivity.this,
                            R.string.toast_update_check_failed, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResult(boolean hasUpdate, String latestVersion, String downloadUrl) {
                // onError already reported the failure; the fallback result
                // that follows it must not claim the app is up to date.
                if (checkFailed) return;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (hasUpdate) {
                        String msg = getString(R.string.update_available_format, latestVersion);
                        binding.txtUpdateStatus.setVisibility(android.view.View.VISIBLE);
                        binding.txtUpdateStatus.setText(msg);
                        new MaterialAlertDialogBuilder(SettingsActivity.this)
                                .setTitle(R.string.update_available_dialog_title)
                                .setMessage(getString(R.string.update_available_dialog_msg, latestVersion))
                                .setPositiveButton(R.string.action_download_update, (dialog, which) -> {
                                    try {
                                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl)));
                                    } catch (Exception ignored) {
                                    }
                                })
                                .setNegativeButton(R.string.action_cancel, null)
                                .show();
                    } else {
                        binding.txtUpdateStatus.setVisibility(android.view.View.GONE);
                        Toast.makeText(SettingsActivity.this,
                                getString(R.string.toast_latest_version, BuildConfig.VERSION_NAME),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void saveCurrentScrollPosition() {
        if (binding != null && binding.scrollViewSettings != null) {
            int y = binding.scrollViewSettings.getScrollY();
            ThemeHelper.getPrefs(this).edit().putInt(ThemeHelper.KEY_SETTINGS_SCROLL_Y, y).apply();
        }
    }

    private void restoreScrollPosition(Bundle savedInstanceState) {
        int savedScrollY = 0;
        if (savedInstanceState != null) {
            savedScrollY = savedInstanceState.getInt(ThemeHelper.KEY_SETTINGS_SCROLL_Y, 0);
        }
        if (savedScrollY <= 0) {
            savedScrollY = ThemeHelper.getPrefs(this).getInt(ThemeHelper.KEY_SETTINGS_SCROLL_Y, 0);
        }
        if (savedScrollY > 0) {
            final int targetY = savedScrollY;
            ThemeHelper.getPrefs(this).edit().remove(ThemeHelper.KEY_SETTINGS_SCROLL_Y).apply();
            if (binding != null && binding.scrollViewSettings != null) {
                binding.scrollViewSettings.getViewTreeObserver().addOnGlobalLayoutListener(
                        new ViewTreeObserver.OnGlobalLayoutListener() {
                            @Override
                            public void onGlobalLayout() {
                                if (binding != null && binding.scrollViewSettings != null) {
                                    binding.scrollViewSettings.getViewTreeObserver()
                                            .removeOnGlobalLayoutListener(this);
                                    binding.scrollViewSettings.scrollTo(0, targetY);
                                }
                            }
                        });
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null && binding.scrollViewSettings != null) {
            outState.putInt(ThemeHelper.KEY_SETTINGS_SCROLL_Y, binding.scrollViewSettings.getScrollY());
        }
    }

    private final RadioGroup.OnCheckedChangeListener appearanceChangeListener = (group, checkedId) -> {
        int selectedMode = ThemeHelper.APPEARANCE_SYSTEM;
        if (checkedId == R.id.rbAppearanceLight) selectedMode = ThemeHelper.APPEARANCE_LIGHT;
        else if (checkedId == R.id.rbAppearanceDark) selectedMode = ThemeHelper.APPEARANCE_DARK;

        if (ThemeHelper.getSavedAppearance(this) != selectedMode) {
            saveCurrentScrollPosition();
            ThemeHelper.saveAppearance(this, selectedMode);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
        }
    };

    private final RadioGroup.OnCheckedChangeListener themeChangeListener = (group, checkedId) -> {
        String selectedTheme = ThemeHelper.THEME_KESAR;
        if (checkedId == R.id.rbTulsi) selectedTheme = ThemeHelper.THEME_TULSI;
        else if (checkedId == R.id.rbMitti) selectedTheme = ThemeHelper.THEME_MITTI;
        else if (checkedId == R.id.rbMasala) selectedTheme = ThemeHelper.THEME_MASALA;
        else if (checkedId == R.id.rbHaldi) selectedTheme = ThemeHelper.THEME_HALDI;

        String currentTheme = ThemeHelper.getSavedKitchenTheme(this);
        if (!currentTheme.equals(selectedTheme)) {
            saveCurrentScrollPosition();
            ThemeHelper.saveKitchenTheme(this, selectedTheme);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
            recreate();
        }
    };

    private final RadioGroup.OnCheckedChangeListener languageChangeListener = (group, checkedId) -> {
        String selected = LanguageHelper.LANGUAGE_SYSTEM;
        if (checkedId == R.id.rbLanguageHindi) selected = LanguageHelper.LANGUAGE_HINDI;
        else if (checkedId == R.id.rbLanguageMarathi) selected = LanguageHelper.LANGUAGE_MARATHI;
        else if (checkedId == R.id.rbLanguageGujarati) selected = LanguageHelper.LANGUAGE_GUJARATI;
        else if (checkedId == R.id.rbLanguageTamil) selected = LanguageHelper.LANGUAGE_TAMIL;
        else if (checkedId == R.id.rbLanguageBengali) selected = LanguageHelper.LANGUAGE_BENGALI;
        else if (checkedId == R.id.rbLanguageEnglish) selected = LanguageHelper.LANGUAGE_ENGLISH;
        if (!selected.equals(LanguageHelper.getSavedLanguage(this))) {
            saveCurrentScrollPosition();
            LanguageHelper.saveAndApplyLanguage(this, selected);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
        }
    };

    private void setRadioCheckedNoAnim(RadioGroup group, int targetId) {
        if (group == null) return;
        group.setOnCheckedChangeListener(null);
        for (int i = 0; i < group.getChildCount(); i++) {
            View v = group.getChildAt(i);
            if (v instanceof RadioButton) {
                RadioButton rb = (RadioButton) v;
                rb.jumpDrawablesToCurrentState();
                rb.setChecked(rb.getId() == targetId);
                rb.jumpDrawablesToCurrentState();
            }
        }
    }

    private void setSelectedLanguageRadio() {
        if (binding == null || binding.rgLanguage == null) return;
        String savedLanguage = LanguageHelper.getSavedLanguage(this);
        int activeId = R.id.rbLanguageSystem;
        if (LanguageHelper.LANGUAGE_HINDI.equals(savedLanguage)) activeId = R.id.rbLanguageHindi;
        else if (LanguageHelper.LANGUAGE_MARATHI.equals(savedLanguage)) activeId = R.id.rbLanguageMarathi;
        else if (LanguageHelper.LANGUAGE_GUJARATI.equals(savedLanguage)) activeId = R.id.rbLanguageGujarati;
        else if (LanguageHelper.LANGUAGE_TAMIL.equals(savedLanguage)) activeId = R.id.rbLanguageTamil;
        else if (LanguageHelper.LANGUAGE_BENGALI.equals(savedLanguage)) activeId = R.id.rbLanguageBengali;
        else if (LanguageHelper.LANGUAGE_ENGLISH.equals(savedLanguage)) activeId = R.id.rbLanguageEnglish;
        setRadioCheckedNoAnim(binding.rgLanguage, activeId);
        binding.rgLanguage.setOnCheckedChangeListener(languageChangeListener);
    }

    private void setSelectedAppearanceRadio() {
        if (rgAppearance == null) return;
        int mode = ThemeHelper.getSavedAppearance(this);
        int activeId = R.id.rbAppearanceSystem;
        if (mode == ThemeHelper.APPEARANCE_LIGHT) activeId = R.id.rbAppearanceLight;
        else if (mode == ThemeHelper.APPEARANCE_DARK) activeId = R.id.rbAppearanceDark;
        setRadioCheckedNoAnim(rgAppearance, activeId);
        rgAppearance.setOnCheckedChangeListener(appearanceChangeListener);
    }

    private void setSelectedThemeRadio() {
        if (rgThemes == null) return;
        String theme = ThemeHelper.getSavedKitchenTheme(this);

        int activeRadioId = R.id.rbKesar;
        if (ThemeHelper.THEME_TULSI.equals(theme)) activeRadioId = R.id.rbTulsi;
        else if (ThemeHelper.THEME_MITTI.equals(theme)) activeRadioId = R.id.rbMitti;
        else if (ThemeHelper.THEME_MASALA.equals(theme)) activeRadioId = R.id.rbMasala;
        else if (ThemeHelper.THEME_HALDI.equals(theme)) activeRadioId = R.id.rbHaldi;

        setRadioCheckedNoAnim(rgThemes, activeRadioId);
        rgThemes.setOnCheckedChangeListener(themeChangeListener);
    }

    // App-scoped peer identity: a random UUID persisted in private
    // preferences, instead of the hardware identifier (HardwareIds).
    // It resets on uninstall/data-clear and identifies no hardware.
    private String getOrCreatePeerDeviceId() {
        SharedPreferences prefs = getSharedPreferences("peer_identity", Context.MODE_PRIVATE);
        String id = prefs.getString("peer_device_id", null);
        if (id == null || id.trim().isEmpty()) {
            id = UUID.randomUUID().toString();
            prefs.edit().putString("peer_device_id", id).apply();
        }
        return id;
    }

    private void showPeerToPeerTransferDialog() { diskExecutor.execute(() -> { int recipeCount = AppDatabase.getInstance(getApplicationContext()).recipeDao().getAllRecipesList().size(); String deviceName = Build.MODEL == null || Build.MODEL.trim().isEmpty() ? getString(R.string.app_name) : Build.MODEL.trim(); String deviceId = getOrCreatePeerDeviceId(); String payload = ThemeHelper.formatPeerToPeerTransferPayload(deviceName, deviceId == null ? "" : deviceId, recipeCount); runOnUiThread(() -> { if (isFinishing() || isDestroyed()) return; new MaterialAlertDialogBuilder(this).setTitle(R.string.p2p_beam_dialog_title).setMessage(getString(R.string.p2p_beam_dialog_message_format, payload)).setPositiveButton(android.R.string.ok, null).show(); }); }); } private void confirmLoadSampleRecipes() {
        new MaterialAlertDialogBuilder(this)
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
            List<RecipeEntity> starters = SampleRecipeSeeder.createStarterRecipes(
                    LanguageHelper.effectiveAppLanguageCode(this));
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
                new MaterialAlertDialogBuilder(this)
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
                MediaStorageCleanupUtil.cleanupOrphanedLocalMedia(getApplicationContext());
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

    private void setUpBackupReminderControls() {
        BackupReminderHelper.ensureBaseline(this, System.currentTimeMillis());
        boolean enabled = BackupReminderHelper.isEnabled(this);
        binding.switchBackupReminder.setChecked(enabled);
        setSelectedBackupReminderIntervalRadio();
        updateBackupReminderControlsEnabled(enabled);
        updateLastBackupText();

        binding.switchBackupReminder.setOnCheckedChangeListener((btn, isChecked) -> {
            BackupReminderHelper.setEnabled(this, isChecked);
            updateBackupReminderControlsEnabled(isChecked);
            if (isChecked) requestNotificationPermissionIfNeeded();
        });
        binding.rgBackupReminderInterval.setOnCheckedChangeListener((group, checkedId) -> {
            int days = BackupReminderHelper.DEFAULT_INTERVAL_DAYS;
            if (checkedId == R.id.rbBackupReminder7) days = 7;
            else if (checkedId == R.id.rbBackupReminder14) days = 14;
            else if (checkedId == R.id.rbBackupReminder90) days = 90;
            if (BackupReminderHelper.getIntervalDays(this) != days) {
                BackupReminderHelper.setIntervalDays(this, days);
            }
        });
    }

    private void setSelectedBackupReminderIntervalRadio() {
        int days = BackupReminderHelper.getIntervalDays(this);
        int activeId = R.id.rbBackupReminder30;
        if (days == 7) activeId = R.id.rbBackupReminder7;
        else if (days == 14) activeId = R.id.rbBackupReminder14;
        else if (days == 90) activeId = R.id.rbBackupReminder90;
        binding.rgBackupReminderInterval.check(activeId);
    }

    private void updateBackupReminderControlsEnabled(boolean enabled) {
        for (int i = 0; i < binding.rgBackupReminderInterval.getChildCount(); i++) {
            binding.rgBackupReminderInterval.getChildAt(i).setEnabled(enabled);
        }
    }

    private void updateLastBackupText() {
        long lastBackupAt = BackupReminderHelper.getLastBackupAtMs(this);
        if (lastBackupAt > 0L) {
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM, LanguageHelper.effectiveLocale(this)).format(new Date(lastBackupAt));
            binding.txtLastBackup.setText(getString(R.string.settings_backup_last_on, date));
        } else {
            binding.txtLastBackup.setText(R.string.settings_backup_last_never);
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        NotificationPermissionHelper.requestIfNeeded(this, notificationPermissionLauncher);
    }

    private void showExportFormatDialog() {
        String[] options = new String[]{
                getString(R.string.option_export_zip),
                getString(R.string.option_export_zip_with_videos),
                getString(R.string.option_export_json)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_export_format_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        pendingZipIncludeVideos = false;
                        createZipLauncher.launch("Annapurna_Backup.zip");
                    } else if (which == 1) {
                        pendingZipIncludeVideos = true;
                        createZipLauncher.launch("Annapurna_Backup_With_Videos.zip");
                    } else {
                        createJsonLauncher.launch("Annapurna_Backup.json");
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void exportBackup(Uri uri, boolean asZip, boolean includeVideos) {
        diskExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            BackupHelper.BackupBundle bundle = new BackupHelper.BackupBundle();
            bundle.recipes.addAll(db.recipeDao().getAllRecipesList());
            bundle.mealPlans.addAll(db.mealPlanDao().getAllMealPlansList());
            bundle.groceryItems.addAll(db.groceryDao().getAllGroceryItemsList());
            PantryStockAlerts stockAlerts = new PantryStockAlerts(this);
            for (PantryItemEntity item : db.pantryDao().getAllPantryItemsList()) {
                bundle.pantryItems.add(item);
                String limit = stockAlerts.threshold(item.getId());
                if (!limit.isEmpty()) bundle.stockThresholds.put(item, limit);
            }
            bundle.labels.addAll(db.recipeLabelDao().getAllLabelsList());
            Map<Integer, String> labelNamesById = new HashMap<>();
            for (RecipeLabelEntity label : bundle.labels) labelNamesById.put(label.getId(), label.getName());
            Map<Integer, List<String>> namesByRecipe = new HashMap<>();
            for (RecipeLabelCrossRef ref : db.recipeLabelDao().getAllCrossRefsList()) {
                String n = labelNamesById.get(ref.getLabelId());
                if (n != null) namesByRecipe.computeIfAbsent(ref.getRecipeId(), k -> new ArrayList<>()).add(n);
            }
            for (RecipeEntity recipe : bundle.recipes) {
                recipe.setLabelNames(namesByRecipe.getOrDefault(recipe.getId(), new ArrayList<>()));
            }

            boolean success = asZip
                    ? BackupHelper.exportFullBackupToZip(getApplicationContext(), uri, bundle, includeVideos)
                    : BackupHelper.exportFullBackupToJson(getApplicationContext(), uri, bundle);
            if (success) {
                BackupReminderHelper.recordSuccessfulBackup(
                        getApplicationContext(), System.currentTimeMillis());
            }
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    if (success) updateLastBackupText();
                    Toast.makeText(this,
                            success ? R.string.toast_export_success : R.string.toast_export_failed,
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void importBackup(Uri uri) {
        diskExecutor.execute(() -> {
            BackupHelper.BackupBundle bundle = BackupHelper.importFullBackup(getApplicationContext(), uri);
            // The ZIP reader rolls back its own files. Never sweep existing
            // media or start database writes when decoding fails.
            if (bundle.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        new MaterialAlertDialogBuilder(this)
                                .setTitle(R.string.dialog_import_failed_title)
                                .setMessage(R.string.dialog_import_failed_message)
                                .setPositiveButton(R.string.btn_close, null)
                                .show();
                    }
                });
                return;
            }

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<PantryItemEntity> insertedPantry = new ArrayList<>();
            Set<Integer> liveIds = new HashSet<>();
            int[] counts = new int[2]; // [uniqueNew, skippedDuplicates]

            db.runInTransaction(() -> {
                List<RecipeEntity> existingRecipes = db.recipeDao().getAllRecipesList();
                List<RecipeEntity> uniqueNew = BackupHelper.deduplicateNewRecipes(existingRecipes, bundle.recipes);
                counts[0] = uniqueNew.size();
                counts[1] = bundle.recipes.size() - uniqueNew.size();

                Map<String, Integer> recipeIdsByName = new HashMap<>();
                for (RecipeEntity existing : existingRecipes) {
                    if (existing.getName() != null) {
                        recipeIdsByName.put(existing.getName().trim().toLowerCase(Locale.ROOT), existing.getId());
                    }
                }
                for (RecipeEntity recipe : uniqueNew) {
                    long newId = db.recipeDao().insertRecipe(recipe);
                    recipe.setId((int) newId);
                    if (recipe.getName() != null) {
                        recipeIdsByName.put(recipe.getName().trim().toLowerCase(Locale.ROOT), (int) newId);
                    }
                }

                Map<String, Integer> recipeIdsByKey = new HashMap<>();
                for (RecipeEntity existing : existingRecipes) {
                    recipeIdsByKey.put(BackupHelper.recipeDedupKeyForRestore(existing), existing.getId());
                }
                for (RecipeEntity recipe : uniqueNew) {
                    recipeIdsByKey.put(BackupHelper.recipeDedupKeyForRestore(recipe), recipe.getId());
                }
                for (RecipeLabelEntity label : bundle.labels) {
                    ensureLabel(db, label.getName());
                }
                for (RecipeEntity recipe : bundle.recipes) {
                    Integer targetId = recipeIdsByKey.get(BackupHelper.recipeDedupKeyForRestore(recipe));
                    if (targetId == null) continue;
                    List<RecipeLabelCrossRef> refs = new ArrayList<>();
                    for (String labelName : RecipeLabelUtil.normalizeNames(recipe.getLabelNames())) {
                        int labelId = ensureLabel(db, labelName);
                        if (labelId > 0) refs.add(new RecipeLabelCrossRef(targetId, labelId));
                    }
                    if (!refs.isEmpty()) db.recipeLabelDao().insertCrossRefs(refs);
                }

                MediaStorageCleanupUtil.cleanupOrphanedLocalMedia(getApplicationContext());

                for (MealPlanEntity plan : bundle.mealPlans) {
                    MealPlanEntity existingSlot = db.mealPlanDao().getMealPlan(
                            plan.getWeekStartDate(), plan.getDayOfWeek(), plan.getMealType());
                    if (existingSlot == null) {
                        String nameKey = plan.getRecipeName() != null ? plan.getRecipeName().trim().toLowerCase(Locale.ROOT) : "";
                        Integer mappedId = recipeIdsByName.get(nameKey);
                        if (mappedId != null) {
                            plan.setRecipeId(mappedId);
                        } else {
                            plan.setRecipeId(0);
                        }
                        db.mealPlanDao().insertOrUpdateMealPlan(plan);
                    }
                }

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

                Set<String> existingPantry = new HashSet<>();
                for (PantryItemEntity p : db.pantryDao().getAllPantryItemsList()) {
                    liveIds.add(p.getId());
                    if (p.getName() != null) existingPantry.add(p.getName().trim().toLowerCase(Locale.ROOT));
                }
                for (PantryItemEntity p : bundle.pantryItems) {
                    String key = p.getName() != null ? p.getName().trim().toLowerCase(Locale.ROOT) : "";
                    if (!key.isEmpty() && existingPantry.add(key)) {
                        p.setId((int) db.pantryDao().insertPantryItem(p));
                        liveIds.add(p.getId());
                        insertedPantry.add(p);
                    }
                }
            });

            runOnUiThread(() -> {
                PantryStockAlerts alerts = new PantryStockAlerts(getApplicationContext());
                alerts.removeOrphans(liveIds);
                for (PantryItemEntity item : insertedPantry) {
                    alerts.restore(item, bundle.stockThresholds.get(item));
                }
            });

            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());

            final int importedCount = counts[0];
            final int skippedDuplicates = counts[1];
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    String msg = getResources().getQuantityString(
                            R.plurals.toast_import_summary_plurals, importedCount, importedCount, skippedDuplicates);
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private static int ensureLabel(AppDatabase db, String rawName) {
        String name = RecipeLabelUtil.normalizeName(rawName);
        if (name.isEmpty()) return -1;
        RecipeLabelEntity existing = db.recipeLabelDao().getLabelByName(name);
        if (existing != null) return existing.getId();
        long id = db.recipeLabelDao().insertLabel(new RecipeLabelEntity(name));
        if (id > 0) return (int) id;
        RecipeLabelEntity raced = db.recipeLabelDao().getLabelByName(name);
        return raced != null ? raced.getId() : -1;
    }
}
