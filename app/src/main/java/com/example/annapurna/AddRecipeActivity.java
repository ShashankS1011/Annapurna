// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.annapurna.databinding.ActivityAddRecipeBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.util.List;
import java.util.Objects;

public class AddRecipeActivity extends BaseActivity {

    public static final String EXTRA_RECIPE_ID = "RECIPE_ID";

    private static final String[] CATEGORY_KEYS = new String[]{
            "Main Course", "Breakfast", "Snacks", "Sweets", "Beverages", "Side Dish", "General"
    };
    private static final String[] DIFFICULTY_KEYS = new String[]{
            "Easy", "Medium", "Hard"
    };

    private ActivityAddRecipeBinding binding;

    // Data State
    private RecipeViewModel recipeViewModel;
    private AddRecipeViewModel addRecipeViewModel;
    private RecipeEntity existingRecipe;
    private int recipeId = -1;
    private String selectedVideoPath = "";
    private String currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
    private String generatedThumbnailUrl = "";
    private String initialSnapshot = "";
    private final Handler autoImportHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingAutoImportRunnable;
    private String lastAutoImportedUrl = "";
    private boolean isPopulatingExistingRecipe = false;
    private boolean labelsLoaded = false;
    private volatile boolean isCopyingLocalVideo = false;
    private volatile boolean isCopyingLocalPhoto = false;
    private int localVideoCopyGeneration = 0;
    private int localPhotoCopyGeneration = 0;
    private boolean isCurrentlyImporting = false;
    // Schema v11 metadata carried through rotation and saved cleanly on saveRecipe()
    private String metaFiber = "";
    private String metaSugar = "";
    private String metaSodium = "";
    private String metaSaturatedFat = "";
    private String metaServingWeightGrams = "";
    private String metaNutritionSource = "";
    private String metaSourceLanguage = "";
    private String metaOriginalName = "";
    private String metaOriginalIngredients = "";
    private String metaOriginalInstructions = "";
    private String metaCookware = "";
    private String metaDietaryTags = "";
    private String metaYieldText = "";
    private int metaIntroSkipSeconds = 0;

    private final ActivityResultLauncher<Intent> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri photoUri = result.getData().getData();
                    if (photoUri != null) {
                        boolean persistGranted = true;
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    photoUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            persistGranted = false;
                        }

                        generatedThumbnailUrl = photoUri.toString();
                        binding.txtSelectedPhotoPath.setText(R.string.saving_local_photo);
                        binding.txtSelectedPhotoPath.setVisibility(View.VISIBLE);
                        if (selectedVideoPath.isEmpty()) {
                            binding.txtPreviewBadge.setText(R.string.media_badge_photo);
                            binding.imgPreviewPlayIcon.setVisibility(View.GONE);
                        } else {
                            binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
                        }
                        binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(photoUri).into(binding.imgVideoPreview);

                        persistLocalPhotoCopy(photoUri, persistGranted);
                    }
                }
            });

    private final ActivityResultLauncher<Intent> videoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri videoUri = result.getData().getData();
                    if (videoUri != null) {
                        boolean persistGranted = true;
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    videoUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            persistGranted = false;
                        }

                        selectedVideoPath = videoUri.toString();
                        currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
                        if (!hasCustomLocalPhoto()) {
                            generatedThumbnailUrl = "";
                        }

                        binding.editVideoUrl.setText("");
                        binding.txtDetectedSource.setText(getString(R.string.source_local_video));
                        binding.txtSelectedVideoPath.setText(R.string.saving_local_video);
                        binding.txtSelectedVideoPath.setVisibility(View.VISIBLE);

                        binding.txtPreviewBadge.setText(R.string.media_badge_local);
                        binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
                        binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(hasCustomLocalPhoto() ? Uri.parse(generatedThumbnailUrl) : videoUri)
                                .into(binding.imgVideoPreview);

                        persistLocalVideoCopy(videoUri, persistGranted);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddRecipeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupImportButton();
        setupCategorySpinner();
        setupDifficultySpinner();
        setupMediaInputListeners();
        AddRecipeDialogHelper.attachQuickUnitChipsBar(this, binding.editIngredients);

        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        addRecipeViewModel = new ViewModelProvider(this).get(AddRecipeViewModel.class);
        observeImportViewModel();
        setupChefSuggestions();

        if (getIntent() != null) {
            recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);
            if (recipeId == -1) {
                recipeId = getIntent().getIntExtra("EXTRA_RECIPE_ID", -1);
            }
        }

        if (recipeId != -1) {
            binding.txtAddRecipeTitle.setText(R.string.title_edit_recipe);
            binding.btnSaveRecipe.setText(R.string.action_update_recipe);
            loadExistingRecipe(recipeId);
        } else {
            binding.editServings.setText(String.valueOf(RecipeScalerUtil.DEFAULT_BASE_SERVINGS));
            handleIncomingSharedText(getIntent());
            maybeOfferDraftRecovery(getIntent());
            initialSnapshot = captureFormSnapshot();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                attemptExitWithUnsavedCheck();
            }
        });
        binding.btnBack.setOnClickListener(v -> attemptExitWithUnsavedCheck());
        binding.btnSaveRecipe.setOnClickListener(v -> saveRecipe());
        binding.btnToggleOptionalDetails.setOnClickListener(v -> {
            boolean show = binding.layoutOptionalDetails.getVisibility() != View.VISIBLE;
            binding.layoutOptionalDetails.setVisibility(show ? View.VISIBLE : View.GONE);
            updateOptionalDetailsLabel();
        });
        binding.btnPasteVideoUrl.setOnClickListener(v -> pasteUrlFromClipboard());
        refreshPasteUrlTint();
        attachPolishWatchers();
        updateOptionalDetailsLabel();

        if (savedInstanceState != null) {
            selectedVideoPath = savedInstanceState.getString("STATE_VIDEO_PATH", "");
            currentVideoSource = savedInstanceState.getString("STATE_VIDEO_SOURCE", LinkParserUtil.SOURCE_LOCAL);
            generatedThumbnailUrl = savedInstanceState.getString("STATE_THUMBNAIL_URL", "");
            metaCookware = savedInstanceState.getString("STATE_META_COOKWARE", "");
            metaDietaryTags = savedInstanceState.getString("STATE_META_DIETARY_TAGS", "");
            metaYieldText = savedInstanceState.getString("STATE_META_YIELD_TEXT", "");
            metaIntroSkipSeconds = savedInstanceState.getInt("STATE_META_INTRO_SKIP", 0);
            metaFiber = savedInstanceState.getString("STATE_META_FIBER", "");
            metaSugar = savedInstanceState.getString("STATE_META_SUGAR", "");
            metaSodium = savedInstanceState.getString("STATE_META_SODIUM", "");
            metaSaturatedFat = savedInstanceState.getString("STATE_META_SATURATED_FAT", "");
            metaServingWeightGrams = savedInstanceState.getString("STATE_META_SERVING_WEIGHT", "");
            metaNutritionSource = savedInstanceState.getString("STATE_META_NUTRITION_SOURCE", "");
            metaSourceLanguage = savedInstanceState.getString("STATE_META_SOURCE_LANG", "");
            metaOriginalName = savedInstanceState.getString("STATE_META_ORIGINAL_NAME", "");
            metaOriginalIngredients = savedInstanceState.getString("STATE_META_ORIGINAL_ING", "");
            metaOriginalInstructions = savedInstanceState.getString("STATE_META_ORIGINAL_INST", "");
            labelsLoaded = savedInstanceState.getBoolean("STATE_LABELS_LOADED", false);
            updateVideoPreviewUi();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("STATE_VIDEO_PATH", selectedVideoPath);
        outState.putString("STATE_VIDEO_SOURCE", currentVideoSource);
        outState.putString("STATE_THUMBNAIL_URL", generatedThumbnailUrl);
        outState.putString("STATE_META_COOKWARE", metaCookware);
        outState.putString("STATE_META_DIETARY_TAGS", metaDietaryTags);
        outState.putString("STATE_META_YIELD_TEXT", metaYieldText);
        outState.putInt("STATE_META_INTRO_SKIP", metaIntroSkipSeconds);
        outState.putString("STATE_META_FIBER", metaFiber);
        outState.putString("STATE_META_SUGAR", metaSugar);
        outState.putString("STATE_META_SODIUM", metaSodium);
        outState.putString("STATE_META_SATURATED_FAT", metaSaturatedFat);
        outState.putString("STATE_META_SERVING_WEIGHT", metaServingWeightGrams);
        outState.putString("STATE_META_NUTRITION_SOURCE", metaNutritionSource);
        outState.putString("STATE_META_SOURCE_LANG", metaSourceLanguage);
        outState.putString("STATE_META_ORIGINAL_NAME", metaOriginalName);
        outState.putString("STATE_META_ORIGINAL_ING", metaOriginalIngredients);
        outState.putString("STATE_META_ORIGINAL_INST", metaOriginalInstructions);
        outState.putBoolean("STATE_LABELS_LOADED", labelsLoaded);
    }

    private void updateVideoPreviewUi() {
        if (binding == null) return;
        if (selectedVideoPath != null && !selectedVideoPath.trim().isEmpty()) {
            binding.txtSelectedVideoPath.setText(R.string.label_video_selected);
            binding.txtSelectedVideoPath.setVisibility(View.VISIBLE);
            try {
                com.bumptech.glide.Glide.with(this).load(android.net.Uri.parse(selectedVideoPath)).into(binding.imgVideoPreview);
            } catch (Exception ignored) {}
        } else if (generatedThumbnailUrl != null && !generatedThumbnailUrl.trim().isEmpty()) {
            try {
                com.bumptech.glide.Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
            } catch (Exception ignored) {}
        }
    }

    private void attachPolishWatchers() {
        TextWatcher liveWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                updateUnsavedIndicator();
                updateLineCounters();
                updateOptionalDetailsLabel();
            }
        };
        binding.editRecipeName.addTextChangedListener(liveWatcher);
        binding.editChefName.addTextChangedListener(liveWatcher);
        binding.editIngredients.addTextChangedListener(liveWatcher);
        binding.editInstructions.addTextChangedListener(liveWatcher);
        binding.editSecretTip.addTextChangedListener(liveWatcher);
        binding.editOccasion.addTextChangedListener(liveWatcher);
        binding.editNotes.addTextChangedListener(liveWatcher);
        updateLineCounters();
    }

    private void updateUnsavedIndicator() {
        boolean dirty = initialSnapshot != null && !Objects.equals(captureFormSnapshot(), initialSnapshot);
        binding.viewUnsavedDot.setVisibility(dirty ? View.VISIBLE : View.GONE);
    }

    private void updateLineCounters() {
        int ingCount = UiPolishHelper.countNonEmptyLines(safeText(binding.editIngredients));
        if (ingCount > 0) {
            binding.txtIngredientsCountHelper.setText(getString(R.string.add_recipe_ingredients_count, ingCount));
            binding.txtIngredientsCountHelper.setVisibility(View.VISIBLE);
        } else {
            binding.txtIngredientsCountHelper.setVisibility(View.GONE);
        }
        int stepCount = UiPolishHelper.countNonEmptyLines(safeText(binding.editInstructions));
        if (stepCount > 0) {
            binding.txtStepsCountHelper.setText(getString(R.string.add_recipe_steps_count, stepCount));
            binding.txtStepsCountHelper.setVisibility(View.VISIBLE);
        } else {
            binding.txtStepsCountHelper.setVisibility(View.GONE);
        }
    }

    private void updateOptionalDetailsLabel() {
        int filled = 0;
        if (!safeText(binding.editSecretTip).isEmpty()) filled++;
        if (!safeText(binding.editOccasion).isEmpty()) filled++;
        if (!safeText(binding.editNotes).isEmpty()) filled++;
        binding.btnToggleOptionalDetails.setText(filled > 0
                ? getString(R.string.add_recipe_optional_filled, filled)
                : getString(R.string.section_special_touches));
    }

    private void refreshPasteUrlTint() {
        android.content.ClipboardManager cm =
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        boolean hasUrl = false;
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            hasUrl = clip != null && UiPolishHelper.isValidHttpUrl(clip.toString());
        }
        binding.btnPasteVideoUrl.setImageTintList(android.content.res.ColorStateList.valueOf(
                ThemeHelper.resolveColorAttr(this, hasUrl ? R.attr.kitchenPrimary : R.attr.kitchenTextSecondary)));
    }

    private void pasteUrlFromClipboard() {
        android.content.ClipboardManager cm =
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if (clip != null && !clip.toString().trim().isEmpty()) {
                String pasted = LinkParserUtil.extractUrl(clip.toString().trim());
                binding.editVideoUrl.setText(pasted.isEmpty() ? clip.toString().trim() : pasted);
                UiPolishHelper.performGentleHaptic(binding.btnPasteVideoUrl);
                return;
            }
        }
        Toast.makeText(this, R.string.toast_invalid_web_url, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingSharedText(intent);
    }

    private boolean hasCustomLocalPhoto() {
        return generatedThumbnailUrl != null
                && (generatedThumbnailUrl.startsWith("file://") || generatedThumbnailUrl.startsWith("content://"));
    }

    private void setupMediaInputListeners() {
        binding.btnSelectPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            photoPickerLauncher.launch(intent);
        });

        binding.btnSelectVideo.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("video/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            videoPickerLauncher.launch(intent);
        });

        // Attach watcher BEFORE handleIncomingSharedText/loadExistingRecipe so shared links sync immediately
        binding.editVideoUrl.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                processEnteredUrl(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.btnClearVideo.setOnClickListener(v -> clearAttachedMedia());
        binding.cardPreviewContainer.setOnClickListener(v -> previewSelectedMedia());
    }

    private void previewSelectedMedia() {
        if (selectedVideoPath == null || selectedVideoPath.trim().isEmpty()) return;
        try {
            Uri uri = Uri.parse(selectedVideoPath);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            if ("file".equalsIgnoreCase(uri.getScheme()) && uri.getPath() != null) {
                File f = new File(uri.getPath());
                if (!f.exists()) {
                    Toast.makeText(this, R.string.toast_local_video_access_error, Toast.LENGTH_SHORT).show();
                    return;
                }
                Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
                intent.setDataAndType(contentUri, "video/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else if ("content".equalsIgnoreCase(uri.getScheme())) {
                intent.setDataAndType(uri, "video/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                intent.setData(uri);
            }
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.toast_video_saved_ready, Toast.LENGTH_SHORT).show();
        }
    }

    private void persistLocalPhotoCopy(Uri sourceUri, boolean persistGranted) {
        final int copyGen = ++localPhotoCopyGeneration;
        isCopyingLocalPhoto = true;
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            final String finalCopiedUri = LocalMediaStorageHelper.copyUriToPrivateMediaFile(
                    getApplicationContext(),
                    sourceUri,
                    MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS,
                    "photo_",
                    ".jpg",
                    LocalMediaStorageHelper.MAX_LOCAL_PHOTO_COPY_BYTES
            );
            runOnUiThread(() -> {
                if (copyGen != localPhotoCopyGeneration) return;
                isCopyingLocalPhoto = false;
                if (isFinishing() || isDestroyed()) return;
                if (finalCopiedUri != null) {
                    generatedThumbnailUrl = finalCopiedUri;
                    binding.txtSelectedPhotoPath.setText(R.string.label_photo_attached);
                    binding.txtSelectedPhotoPath.setVisibility(View.VISIBLE);
                    Toast.makeText(this, R.string.toast_photo_saved_ready, Toast.LENGTH_SHORT).show();
                } else if (persistGranted) {
                    binding.txtSelectedPhotoPath.setText(R.string.label_photo_attached);
                    binding.txtSelectedPhotoPath.setVisibility(View.VISIBLE);
                } else {
                    generatedThumbnailUrl = "";
                    binding.txtSelectedPhotoPath.setVisibility(View.GONE);
                    if (selectedVideoPath.isEmpty()) {
                        binding.cardPreviewContainer.setVisibility(View.GONE);
                    }
                    Toast.makeText(this, R.string.toast_local_photo_access_error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void persistLocalVideoCopy(Uri sourceUri, boolean persistGranted) {
        final int copyGen = ++localVideoCopyGeneration;
        isCopyingLocalVideo = true;
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            final String finalCopiedUri = LocalMediaStorageHelper.copyUriToPrivateMediaFile(
                    getApplicationContext(),
                    sourceUri,
                    MediaStorageCleanupUtil.DIR_RECIPE_VIDEOS,
                    "vid_",
                    ".mp4",
                    LocalMediaStorageHelper.MAX_LOCAL_VIDEO_COPY_BYTES
            );
            runOnUiThread(() -> {
                if (copyGen != localVideoCopyGeneration) return;
                isCopyingLocalVideo = false;
                if (isFinishing() || isDestroyed()) return;
                if (!LinkParserUtil.SOURCE_LOCAL.equals(currentVideoSource)) return;
                if (finalCopiedUri != null) {
                    selectedVideoPath = finalCopiedUri;
                    binding.txtSelectedVideoPath.setText(R.string.label_video_selected);
                    Toast.makeText(this, R.string.toast_video_saved_ready, Toast.LENGTH_SHORT).show();
                } else if (persistGranted) {
                    binding.txtSelectedVideoPath.setText(R.string.label_video_selected);
                } else {
                    clearAttachedMedia();
                    Toast.makeText(this, R.string.toast_local_video_access_error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void clearAttachedMedia() {
        localVideoCopyGeneration++;
        localPhotoCopyGeneration++;
        isCopyingLocalVideo = false;
        isCopyingLocalPhoto = false;
        if (pendingAutoImportRunnable != null) {
            autoImportHandler.removeCallbacks(pendingAutoImportRunnable);
            pendingAutoImportRunnable = null;
        }
        lastAutoImportedUrl = "";
        selectedVideoPath = "";
        currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
        generatedThumbnailUrl = "";
        binding.editVideoUrl.setText("");
        binding.txtDetectedSource.setText("");
        binding.txtSelectedVideoPath.setVisibility(View.GONE);
        binding.txtSelectedPhotoPath.setVisibility(View.GONE);
        Glide.with(this).clear(binding.imgVideoPreview);
        binding.imgVideoPreview.setImageDrawable(null);
        binding.cardPreviewContainer.setVisibility(View.GONE);
    }

    private void setupImportButton() {
        binding.btnImportWebUrl.setOnClickListener(v -> {
            if (isCurrentlyImporting) {
                if (addRecipeViewModel != null) addRecipeViewModel.cancelActiveImport();
                setImportingUi(false);
                return;
            }
            if (pendingAutoImportRunnable != null) {
                autoImportHandler.removeCallbacks(pendingAutoImportRunnable);
                pendingAutoImportRunnable = null;
            }
            String urlText = binding.editVideoUrl.getText() != null
                    ? binding.editVideoUrl.getText().toString()
                    : "";
            List<String> urls = LinkParserUtil.extractAllUrls(urlText);
            if (urls.size() > 1) {
                showMultiUrlPicker(urls, false);
                return;
            }
            importRecipeFromWebUrl(urlText, false);
        });
        binding.btnImportWebUrl.setOnLongClickListener(v -> {
            showImportToolsDialog();
            return true;
        });
    }

    private void showMultiUrlPicker(List<String> urls, boolean isShareFlow) {
        AddRecipeDialogHelper.showMultiUrlPicker(this, urls, selected -> {
            if (isShareFlow) {
                showShareQuickSaveSheet(selected);
            } else {
                binding.editVideoUrl.setText(selected);
                importRecipeFromWebUrl(selected, false);
            }
        });
    }

    private void showImportToolsDialog() {
        ImportToolsDialogHelper.showToolsMenu(this, new ImportToolsDialogHelper.ImportCallbacks() {
            @Override public String getIngredientsText() { return safeText(binding.editIngredients); }
            @Override public String getInstructionsText() { return safeText(binding.editInstructions); }
            @Override public int getServings() {
                int s = parseNonNegativeInt(binding.editServings);
                return s > 0 ? s : RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
            }
            @Override public String getCurrentUrl() {
                String raw = safeText(binding.editVideoUrl);
                return LinkParserUtil.normalizeWebUrl(raw);
            }
            @Override public void onApplyEstimatedMacros(String kcal, String protein, String carbs,
                                                         String fats, String fiber, String sodium,
                                                         String provenance) {
                if (!kcal.isEmpty()) binding.nutritionSection.editCalories.setText(kcal);
                if (!protein.isEmpty()) binding.nutritionSection.editProtein.setText(protein);
                if (!carbs.isEmpty()) binding.nutritionSection.editCarbs.setText(carbs);
                if (!fats.isEmpty()) binding.nutritionSection.editFats.setText(fats);
                metaFiber = fiber;
                metaSodium = sodium;
                metaNutritionSource = provenance;
            }
            @Override public void onImportUrlRequested(String url) {
                binding.editVideoUrl.setText(url);
                importRecipeFromWebUrl(url, false);
            }
            @Override public void onTranslateAgainRequested() {
                triggerManualRetranslate();
            }
            @Override public void onAssistedHtmlExtracted(String html, String url) {
                WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);
                parsed.sourceUrl = url;
                applyImportedRecipe(parsed, LinkParserUtil.detectSource(url), false, "");
            }
            @Override public void onOpenRecipeRequested(int recipeId) {
                ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
                    RecipeEntity existing = AppDatabase.getInstance(AddRecipeActivity.this)
                            .recipeDao().getRecipeByIdDirect(recipeId);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (existing == null) {
                            Toast.makeText(AddRecipeActivity.this,
                                    R.string.import_tools_history_missing_recipe,
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Intent detail = new Intent(AddRecipeActivity.this, RecipeDetailActivity.class);
                            detail.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipeId);
                            startActivity(detail);
                        }
                    });
                });
            }
            @Override public void onUndoImportRequested(int recipeId, String title) {
                ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
                    AppDatabase.getInstance(AddRecipeActivity.this)
                            .recipeDao().deleteRecipesByIds(java.util.Collections.singletonList(recipeId));
                    ImportHistoryStore.remove(AddRecipeActivity.this, recipeId);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(AddRecipeActivity.this,
                                getString(R.string.import_tools_history_undone, title),
                                Toast.LENGTH_SHORT).show();
                    });
                });
            }
        });
    }

    private void triggerManualRetranslate() {
        WebRecipeParserUtil.ParsedWebRecipe draft = new WebRecipeParserUtil.ParsedWebRecipe();
        draft.name = safeText(binding.editRecipeName);
        draft.ingredients = safeText(binding.editIngredients);
        draft.instructions = safeText(binding.editInstructions);
        draft.notes = safeText(binding.editNotes);
        if (draft.name.isEmpty() && draft.ingredients.isEmpty() && draft.instructions.isEmpty()) {
            return;
        }
        setImportingUi(true);
        String targetLang = LanguageHelper.effectiveAppLanguageCode(this);
        String header = getString(R.string.import_original_text_header);
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            try (MlKitMetadataTranslator translator = new MlKitMetadataTranslator()) {
                ImportTranslationUtil.translateIfNeeded(draft, true, translator, header, targetLang);
            } catch (Exception ignored) {
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                setImportingUi(false);
                if (!draft.name.isEmpty()) binding.editRecipeName.setText(draft.name);
                if (!draft.ingredients.isEmpty()) binding.editIngredients.setText(draft.ingredients);
                if (!draft.instructions.isEmpty()) binding.editInstructions.setText(draft.instructions);
                if (!draft.notes.isEmpty()) binding.editNotes.setText(draft.notes);
                if (!draft.sourceLanguage.isEmpty()) {
                    metaSourceLanguage = draft.sourceLanguage;
                    if (!draft.originalName.isEmpty()) metaOriginalName = draft.originalName;
                    if (!draft.originalIngredients.isEmpty()) metaOriginalIngredients = draft.originalIngredients;
                    if (!draft.originalInstructions.isEmpty()) metaOriginalInstructions = draft.originalInstructions;
                }
                Toast.makeText(this, draft.translationTruncated
                    ? R.string.toast_translation_completed_truncated
                    : R.string.toast_translation_updated,
                    Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void observeImportViewModel() {
        addRecipeViewModel.getImportingState().observe(this, importing ->
                setImportingUi(Boolean.TRUE.equals(importing)));
        addRecipeViewModel.getImportOutcome().observe(this, outcome -> {
            if (outcome == null) return;
            addRecipeViewModel.clearImportOutcome();
            if (outcome.failed || outcome.parsed == null) {
                if (!outcome.isAutoTrigger) {
                    Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
                }
                return;
            }
            applyImportedRecipe(outcome.parsed, outcome.source, outcome.isAutoTrigger, outcome.localThumbnailUri);
        });
    }

    private void setupCategorySpinner() {
        String[] localizedCategories = new String[]{
                getString(R.string.cat_main_course),
                getString(R.string.cat_breakfast),
                getString(R.string.cat_snacks),
                getString(R.string.cat_sweets),
                getString(R.string.cat_beverages),
                getString(R.string.cat_side_dish),
                getString(R.string.cat_general)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, localizedCategories);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void setupDifficultySpinner() {
        String[] localizedLevels = new String[]{
                getString(R.string.diff_easy),
                getString(R.string.diff_medium),
                getString(R.string.diff_hard)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, localizedLevels);
        binding.spinnerDifficulty.setAdapter(adapter);
    }

    private void loadExistingRecipe(int id) {
        recipeViewModel.getLabelsForRecipe(id).observe(this, labels -> {
            if (!labelsLoaded) {
                labelsLoaded = true;
                List<String> names = new java.util.ArrayList<>();
                if (labels != null) {
                    for (RecipeLabelEntity label : labels) names.add(label.getName());
                }
                binding.editLabels.setText(RecipeLabelUtil.formatLabelInput(names));
                initialSnapshot = captureFormSnapshot();
            }
        });
        recipeViewModel.getRecipeById(id).observe(this, recipe -> {
            if (recipe != null && existingRecipe == null) {
                existingRecipe = recipe;
                binding.editRecipeName.setText(recipe.getName());
                binding.editChefName.setText(recipe.getChef());
                binding.editSecretTip.setText(recipe.getSecretTip());
                binding.editOccasion.setText(recipe.getOccasion());
                binding.editNotes.setText(recipe.getCookingNotes());

                binding.editIngredients.setText(recipe.getIngredients());
                binding.editInstructions.setText(recipe.getInstructions());
                if (recipe.getPrepTimeMinutes() > 0) {
                    binding.editPrepTime.setText(String.valueOf(recipe.getPrepTimeMinutes()));
                }
                if (recipe.getCookTimeMinutes() > 0) {
                    binding.editCookTime.setText(String.valueOf(recipe.getCookTimeMinutes()));
                }
                binding.editServings.setText(String.valueOf(recipe.getServings()));

                binding.nutritionSection.editCalories.setText(recipe.getCalories());
                binding.nutritionSection.editProtein.setText(recipe.getProtein());
                binding.nutritionSection.editCarbs.setText(recipe.getCarbs());
                binding.nutritionSection.editFats.setText(recipe.getFats());
                metaFiber = recipe.getFiber() != null ? recipe.getFiber() : "";
                metaSugar = recipe.getSugar() != null ? recipe.getSugar() : "";
                metaSodium = recipe.getSodium() != null ? recipe.getSodium() : "";
                metaSaturatedFat = recipe.getSaturatedFat() != null ? recipe.getSaturatedFat() : "";
                metaServingWeightGrams = recipe.getServingWeightGrams() != null ? recipe.getServingWeightGrams() : "";
                metaNutritionSource = recipe.getNutritionSource() != null ? recipe.getNutritionSource() : "";
                metaSourceLanguage = recipe.getSourceLanguage() != null ? recipe.getSourceLanguage() : "";
                metaOriginalName = recipe.getOriginalName() != null ? recipe.getOriginalName() : "";
                metaOriginalIngredients = recipe.getOriginalIngredients() != null ? recipe.getOriginalIngredients() : "";
                metaOriginalInstructions = recipe.getOriginalInstructions() != null ? recipe.getOriginalInstructions() : "";
                metaCookware = recipe.getCookware() != null ? recipe.getCookware() : "";
                metaDietaryTags = recipe.getDietaryTags() != null ? recipe.getDietaryTags() : "";
                metaYieldText = recipe.getYieldText() != null ? recipe.getYieldText() : "";
                metaIntroSkipSeconds = recipe.getIntroSkipSeconds();

                selectCategorySpinnerByKey(normalizeCategoryForSpinner(recipe.getCategory()));
                selectDifficultySpinnerByKey(recipe.getDifficulty());

                generatedThumbnailUrl = recipe.getThumbnailUrl() != null ? recipe.getThumbnailUrl() : "";

                if (recipe.getVideoPath() != null && !recipe.getVideoPath().isEmpty()) {
                    if (LinkParserUtil.SOURCE_LOCAL.equalsIgnoreCase(recipe.getVideoSource())
                            && !recipe.getVideoPath().startsWith("http")) {
                        selectedVideoPath = recipe.getVideoPath();
                        currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
                        binding.txtDetectedSource.setText(getString(R.string.source_local_video));
                        binding.txtSelectedVideoPath.setText(R.string.label_video_selected);
                        binding.txtSelectedVideoPath.setVisibility(View.VISIBLE);
                        binding.txtPreviewBadge.setText(R.string.media_badge_local);
                        binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
                        binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(Uri.parse(selectedVideoPath)).into(binding.imgVideoPreview);
                    } else {
                        isPopulatingExistingRecipe = true;
                        lastAutoImportedUrl = LinkParserUtil.normalizeWebUrl(recipe.getVideoPath());
                        binding.editVideoUrl.setText(recipe.getVideoPath());
                        isPopulatingExistingRecipe = false;
                    }
                } else if (!generatedThumbnailUrl.isEmpty()) {
                    if (hasCustomLocalPhoto()) {
                        binding.txtSelectedPhotoPath.setText(R.string.label_photo_attached);
                        binding.txtSelectedPhotoPath.setVisibility(View.VISIBLE);
                    }
                    binding.txtPreviewBadge.setText(R.string.media_badge_photo);
                    binding.imgPreviewPlayIcon.setVisibility(View.GONE);
                    binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                    Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
                }
                initialSnapshot = captureFormSnapshot();
            }
        });
    }

    private void setupChefSuggestions() {
        if (recipeViewModel == null) return;
        recipeViewModel.getUniqueChefs().observe(this, (List<String> chefs) -> {
            if (chefs == null || chefs.isEmpty()) return;
            ArrayAdapter<String> chefAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    chefs
            );
            binding.editChefName.setAdapter(chefAdapter);
        });
    }

    private String captureFormSnapshot() {
        return safeText(binding.editRecipeName) + "|" + safeText(binding.editChefName) + "|"
                + safeText(binding.editIngredients) + "|" + safeText(binding.editInstructions) + "|"
                + safeText(binding.editSecretTip) + "|" + safeText(binding.editOccasion) + "|"
                + safeText(binding.editNotes) + "|" + safeText(binding.editVideoUrl) + "|"
                + selectedVideoPath + "|" + generatedThumbnailUrl + "|" + safeText(binding.editLabels);
    }

    private void attemptExitWithUnsavedCheck() {
        String current = captureFormSnapshot();
        if (Objects.equals(current, initialSnapshot)) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_discard_title)
                .setMessage(R.string.dialog_discard_message)
                .setPositiveButton(R.string.action_discard, (d, w) -> finish())
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    private void selectCategorySpinnerByKey(String categoryKey) {
        for (int i = 0; i < CATEGORY_KEYS.length; i++) {
            if (CATEGORY_KEYS[i].equalsIgnoreCase(categoryKey)) {
                binding.spinnerCategory.setSelection(i);
                return;
            }
        }
    }

    private void selectDifficultySpinnerByKey(String difficultyKey) {
        if (difficultyKey == null) return;
        for (int i = 0; i < DIFFICULTY_KEYS.length; i++) {
            if (DIFFICULTY_KEYS[i].equalsIgnoreCase(difficultyKey)) {
                binding.spinnerDifficulty.setSelection(i);
                return;
            }
        }
    }

    private String normalizeCategoryForSpinner(String category) {
        if (category == null) return "Main Course";
        if ("Dessert".equalsIgnoreCase(category)) return "Sweets";
        if ("Beverage".equalsIgnoreCase(category)) return "Beverages";
        return category;
    }

    private void handleIncomingSharedText(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())) return;
        String type = intent.getType() != null ? intent.getType() : "";

        // Handle shared offline files (.html, .txt, .url) via EXTRA_STREAM.
        Uri streamUri = androidx.core.content.IntentCompat.getParcelableExtra(
                intent, Intent.EXTRA_STREAM, Uri.class);
        if (streamUri != null && (type.contains("html") || type.contains("octet-stream")
                || intent.getStringExtra(Intent.EXTRA_TEXT) == null)) {
            ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
                SharedFileImportHelper.SharedFileResult fileRes =
                        SharedFileImportHelper.parseSharedFile(this, streamUri, type);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (!fileRes.extractedUrl.isEmpty()) {
                        showShareQuickSaveSheet(fileRes.extractedUrl);
                    } else if (fileRes.parsedRecipe != null) {
                        applyImportedRecipe(fileRes.parsedRecipe,
                                LinkParserUtil.SOURCE_LOCAL, false, "");
                    }
                });
            });
            return;
        }

        if ("text/plain".equals(type)) {
            String rawShared = intent.getStringExtra(Intent.EXTRA_TEXT);
            String sharedText = ReliabilityAndStorageUtil.sanitizeIncomingShareText(rawShared);
            if (!sharedText.isEmpty()) {
                if (LinkParserUtil.isUnsupportedSocialUrl(sharedText)) {
                    binding.editVideoUrl.setText(LinkParserUtil.extractUrl(sharedText));
                    return;
                }
                java.util.List<String> allUrls = LinkParserUtil.extractAllUrls(sharedText);
                if (allUrls.size() >= 2) {
                    showMultiUrlPicker(allUrls, true);
                } else {
                    String extractedUrl = LinkParserUtil.normalizeWebUrl(sharedText);
                    if (extractedUrl.startsWith("https://") || extractedUrl.startsWith("http://")) {
                        showShareQuickSaveSheet(extractedUrl);
                    } else {
                        // Treat plain multi-line OCR/recipe text directly via OcrImportHelper.
                        WebRecipeParserUtil.ParsedWebRecipe ocrParsed =
                                OcrImportHelper.toParsedRecipe(sharedText);
                        if (ocrParsed.hasRichDetails) {
                            applyImportedRecipe(ocrParsed, LinkParserUtil.SOURCE_LOCAL, false, "");
                        } else {
                            binding.editVideoUrl.setText(extractedUrl);
                        }
                    }
                }
            }
        }
    }

    private void showShareQuickSaveSheet(String extractedUrl) {
        AddRecipeDialogHelper.showShareQuickSaveSheet(this, extractedUrl,
                new AddRecipeDialogHelper.ShareActionCallback() {
                    @Override public void onImportNow(String url) {
                        lastAutoImportedUrl = url;
                        binding.editVideoUrl.setText(url);
                        importRecipeFromWebUrl(url, true);
                    }
                    @Override public void onQueueSaved(String url) {
                        finish();
                    }
                    @Override public void onOpenForm(String url) {
                        lastAutoImportedUrl = url;
                        binding.editVideoUrl.setText(url);
                    }
                });
    }

    private void processEnteredUrl(String rawText) {
        if (pendingAutoImportRunnable != null) {
            autoImportHandler.removeCallbacks(pendingAutoImportRunnable);
            pendingAutoImportRunnable = null;
        }
        if (rawText == null || rawText.trim().isEmpty()) {
            if (LinkParserUtil.SOURCE_LOCAL.equals(currentVideoSource)
                    && !selectedVideoPath.isEmpty()
                    && !selectedVideoPath.startsWith("http")) {
                binding.txtDetectedSource.setText(getString(R.string.source_local_video));
                binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
            } else if (hasCustomLocalPhoto()) {
                binding.txtDetectedSource.setText("");
                selectedVideoPath = "";
                currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
                binding.txtPreviewBadge.setText(R.string.media_badge_photo);
                binding.imgPreviewPlayIcon.setVisibility(View.GONE);
                binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
            } else {
                binding.txtDetectedSource.setText("");
                binding.cardPreviewContainer.setVisibility(View.GONE);
                selectedVideoPath = "";
                generatedThumbnailUrl = "";
                currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
            }
            return;
        }

        binding.txtSelectedVideoPath.setVisibility(View.GONE);

        if (LinkParserUtil.isUnsupportedSocialUrl(rawText)) {
            currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
            selectedVideoPath = "";
            if (!hasCustomLocalPhoto()) {
                generatedThumbnailUrl = "";
                binding.cardPreviewContainer.setVisibility(View.GONE);
            }
            binding.txtDetectedSource.setText(getString(R.string.error_unsupported_social_link));
            return;
        }

        String cleanUrl = LinkParserUtil.normalizeWebUrl(rawText);
        String detectedSource = LinkParserUtil.detectSource(cleanUrl);
        String previousVideoPath = selectedVideoPath;

        currentVideoSource = detectedSource;
        selectedVideoPath = cleanUrl;
        if (!isPopulatingExistingRecipe && !cleanUrl.equals(previousVideoPath) && !hasCustomLocalPhoto()) {
            generatedThumbnailUrl = "";
        }

        if (LinkParserUtil.SOURCE_YOUTUBE.equals(detectedSource)) {
            binding.txtDetectedSource.setText(getString(R.string.source_youtube_detected));
            binding.txtPreviewBadge.setText(R.string.media_badge_youtube);
            binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
            String ytId = LinkParserUtil.extractYouTubeId(cleanUrl);
            String thumb = LinkParserUtil.getYouTubeThumbnailUrl(ytId);
            if (thumb != null && !hasCustomLocalPhoto()) {
                generatedThumbnailUrl = thumb;
            }
            binding.cardPreviewContainer.setVisibility(View.VISIBLE);
            if (generatedThumbnailUrl != null && !generatedThumbnailUrl.isEmpty()) {
                Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
            } else {
                Glide.with(this).clear(binding.imgVideoPreview);
                binding.imgVideoPreview.setImageDrawable(null);
            }
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equals(detectedSource)) {
            showExternalLinkPreview(R.string.source_instagram_detected, R.string.media_badge_instagram);
        } else if (LinkParserUtil.SOURCE_TIKTOK.equals(detectedSource)) {
            showExternalLinkPreview(R.string.source_tiktok_detected, R.string.media_badge_tiktok);
        } else if (LinkParserUtil.SOURCE_FACEBOOK.equals(detectedSource)) {
            showExternalLinkPreview(R.string.source_facebook_detected, R.string.media_badge_facebook);
        } else if (LinkParserUtil.SOURCE_X.equals(detectedSource)) {
            showExternalLinkPreview(R.string.source_x_detected, R.string.media_badge_x);
        } else if (LinkParserUtil.SOURCE_PINTEREST.equals(detectedSource)) {
            showExternalLinkPreview(R.string.source_pinterest_detected, R.string.media_badge_pinterest);
        } else {
            binding.txtDetectedSource.setText(getString(R.string.source_external_web));
            binding.txtPreviewBadge.setText(R.string.media_badge_web);
            binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
            if (generatedThumbnailUrl != null && !generatedThumbnailUrl.isEmpty()) {
                binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
            } else {
                binding.cardPreviewContainer.setVisibility(View.GONE);
            }
        }

        if (!isPopulatingExistingRecipe
                && !cleanUrl.equals(lastAutoImportedUrl)
                && isCompleteImportableUrl(cleanUrl, detectedSource)) {
            pendingAutoImportRunnable = () -> {
                if (!isFinishing() && !isDestroyed()) {
                    lastAutoImportedUrl = cleanUrl;
                    importRecipeFromWebUrl(cleanUrl, true);
                }
            };
            autoImportHandler.postDelayed(pendingAutoImportRunnable, 450L);
        }
    }

    private void showExternalLinkPreview(int sourceRes, int badgeRes) {
        binding.txtDetectedSource.setText(getString(sourceRes));
        binding.txtPreviewBadge.setText(badgeRes);
        binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
        binding.cardPreviewContainer.setVisibility(View.VISIBLE);
        if (generatedThumbnailUrl != null && !generatedThumbnailUrl.isEmpty()) {
            Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
        } else {
            Glide.with(this).clear(binding.imgVideoPreview);
            binding.imgVideoPreview.setImageDrawable(null);
        }
    }

    private boolean isCompleteImportableUrl(String cleanUrl, String detectedSource) {
        if (cleanUrl == null || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return false;
        }
        if (LinkParserUtil.SOURCE_YOUTUBE.equals(detectedSource)) {
            return LinkParserUtil.isValidYouTubeVideoUrl(cleanUrl);
        }
        if (LinkParserUtil.SOURCE_INSTAGRAM.equals(detectedSource)) {
            return LinkParserUtil.isValidInstagramPostUrl(cleanUrl);
        }
        int schemeEnd = cleanUrl.indexOf("://");
        int pathStart = cleanUrl.indexOf('/', schemeEnd + 3);
        return pathStart > 0 && pathStart < cleanUrl.length() - 2;
    }

    private int parseNonNegativeInt(TextInputEditText field) {
        if (field == null || field.getText() == null) return 0;
        String text = field.getText().toString().trim();
        if (text.isEmpty()) return 0;
        try {
            return Math.max(0, Integer.parseInt(text));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String safeText(EditText field) {
        return field != null && field.getText() != null ? field.getText().toString().trim() : "";
    }

    private void saveRecipe() {
        if (isCopyingLocalVideo) {
            Toast.makeText(this, R.string.saving_local_video, Toast.LENGTH_SHORT).show();
            return;
        }
        if (isCopyingLocalPhoto) {
            Toast.makeText(this, R.string.saving_local_photo, Toast.LENGTH_SHORT).show();
            return;
        }
        String name = safeText(binding.editRecipeName);
        String chef = safeText(binding.editChefName);
        int catIdx = binding.spinnerCategory.getSelectedItemPosition();
        String category = (catIdx >= 0 && catIdx < CATEGORY_KEYS.length) ? CATEGORY_KEYS[catIdx] : "General";

        int diffIdx = binding.spinnerDifficulty.getSelectedItemPosition();
        String difficulty = (diffIdx >= 0 && diffIdx < DIFFICULTY_KEYS.length) ? DIFFICULTY_KEYS[diffIdx] : "Easy";

        if (name.isEmpty()) {
            binding.editRecipeName.setError(getString(R.string.error_recipe_title_required));
            binding.editRecipeName.requestFocus();
            return;
        }

        if (chef.isEmpty()) {
            binding.editChefName.setError(getString(R.string.error_chef_required));
            binding.editChefName.requestFocus();
            return;
        }

        // Always re-sync typed/shared URL right before persisting so links are never lost
        String typedUrl = safeText(binding.editVideoUrl);
        if (LinkParserUtil.isUnsupportedSocialUrl(typedUrl)) {
            binding.editVideoUrl.setError(getString(R.string.error_unsupported_social_link));
            binding.editVideoUrl.requestFocus();
            return;
        }
        if (!typedUrl.isEmpty()) {
            String normalizedUrl = LinkParserUtil.normalizeWebUrl(typedUrl);
            selectedVideoPath = normalizedUrl;
            currentVideoSource = LinkParserUtil.detectSource(normalizedUrl);
            if (LinkParserUtil.SOURCE_YOUTUBE.equals(currentVideoSource)
                    && (generatedThumbnailUrl == null || generatedThumbnailUrl.isEmpty())) {
                String ytThumb = LinkParserUtil.getYouTubeThumbnailUrl(LinkParserUtil.extractYouTubeId(normalizedUrl));
                if (ytThumb != null) {
                    generatedThumbnailUrl = ytThumb;
                }
            }
        }

        int parsedServings = parseNonNegativeInt(binding.editServings);
        if (parsedServings <= 0) {
            parsedServings = RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
        }

        RecipeEntity recipe = existingRecipe != null ? existingRecipe : new RecipeEntity();
        recipe.setName(name);
        recipe.setChef(chef);
        recipe.setCategory(category);
        recipe.setDifficulty(difficulty);
        recipe.setPrepTimeMinutes(parseNonNegativeInt(binding.editPrepTime));
        recipe.setCookTimeMinutes(parseNonNegativeInt(binding.editCookTime));
        recipe.setServings(parsedServings);

        recipe.setIngredients(safeText(binding.editIngredients));
        recipe.setInstructions(safeText(binding.editInstructions));

        recipe.setSecretTip(safeText(binding.editSecretTip));
        recipe.setOccasion(safeText(binding.editOccasion));
        recipe.setCookingNotes(safeText(binding.editNotes));

        recipe.setCalories(safeText(binding.nutritionSection.editCalories));
        recipe.setProtein(safeText(binding.nutritionSection.editProtein));
        recipe.setCarbs(safeText(binding.nutritionSection.editCarbs));
        recipe.setFats(safeText(binding.nutritionSection.editFats));
        recipe.setFiber(metaFiber);
        recipe.setSugar(metaSugar);
        recipe.setSodium(metaSodium);
        recipe.setSaturatedFat(metaSaturatedFat);
        recipe.setServingWeightGrams(metaServingWeightGrams);
        recipe.setNutritionSource(metaNutritionSource);
        recipe.setSourceLanguage(metaSourceLanguage);
        recipe.setOriginalName(metaOriginalName);
        recipe.setOriginalIngredients(metaOriginalIngredients);
        recipe.setOriginalInstructions(metaOriginalInstructions);
        recipe.setCookware(metaCookware);
        recipe.setDietaryTags(metaDietaryTags);
        recipe.setYieldText(metaYieldText);
        recipe.setIntroSkipSeconds(metaIntroSkipSeconds);

        recipe.setVideoPath(selectedVideoPath);
        recipe.setVideoSource(currentVideoSource);
        recipe.setThumbnailUrl(generatedThumbnailUrl);

        List<String> labelNames = RecipeLabelUtil.parseLabelInput(safeText(binding.editLabels));
        if (existingRecipe != null) {
            ReliabilityAndStorageUtil.clearDraft(this);
            if (!labelsLoaded) {
                recipeViewModel.updateRecipe(recipe);
            } else {
                recipeViewModel.updateWithLabels(recipe, labelNames);
            }
            Toast.makeText(this, R.string.toast_recipe_updated, Toast.LENGTH_SHORT).show();
            finish();
        } else if (getApplication() instanceof AnnapurnaApp) {
            ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
                List<RecipeEntity> all = AppDatabase.getInstance(getApplicationContext())
                        .recipeDao().getAllRecipesList();
                List<RecipeCraftMediaAndDiffUtil.DuplicateCandidate> dupes =
                        RecipeCraftMediaAndDiffUtil.findNearDuplicates(recipe, all, 0.60);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    ReliabilityAndStorageUtil.clearDraft(this);
                    if (dupes.isEmpty()) {
                        recipeViewModel.insertWithLabels(recipe, labelNames);
                        Toast.makeText(this, R.string.toast_recipe_saved, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        AddRecipeDialogHelper.showNearDuplicateConfirmDialog(this, dupes, () -> {
                            ReliabilityAndStorageUtil.clearDraft(this);
                            recipeViewModel.insertWithLabels(recipe, labelNames);
                            Toast.makeText(this, R.string.toast_recipe_saved, Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                });
            });
        } else {
            ReliabilityAndStorageUtil.clearDraft(this);
            recipeViewModel.insertWithLabels(recipe, labelNames);
            Toast.makeText(this, R.string.toast_recipe_saved, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setImportingUi(boolean importing) {
        isCurrentlyImporting = importing;
        binding.progressImport.setVisibility(importing ? View.VISIBLE : View.GONE);
        binding.txtImportStatus.setVisibility(importing ? View.VISIBLE : View.GONE);
        if (importing) {
            binding.txtImportStatus.setText(UiPolishHelper.formatImportStageLabel(this, 1));
        }
        binding.btnImportWebUrl.setEnabled(true);
        binding.btnImportWebUrl.setText(importing
                ? getString(android.R.string.cancel)
                : getString(R.string.action_import_web_recipe));
    }

    private void importRecipeFromWebUrl(String urlString, boolean isAutoTrigger) {
        if (LinkParserUtil.isUnsupportedSocialUrl(urlString)) {
            Toast.makeText(this, R.string.error_unsupported_social_link, Toast.LENGTH_SHORT).show();
            return;
        }
        String unwrapped = LinkImportEnhancerUtil.stripTrackingParams(
                LinkImportEnhancerUtil.unwrapAmpUrl(urlString));
        String cleanUrl = LinkParserUtil.normalizeWebUrl(unwrapped);
        if (cleanUrl.isEmpty() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            if (!isAutoTrigger) {
                Toast.makeText(this, R.string.toast_invalid_web_url, Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (!ImportQueueStore.isOnline(this)) {
            ImportQueueStore.enqueue(this, cleanUrl);
            if (!isAutoTrigger) {
                Toast.makeText(this, R.string.toast_offline_queued, Toast.LENGTH_LONG).show();
            }
            return;
        }

        lastAutoImportedUrl = cleanUrl;
        final String source = LinkParserUtil.detectSource(cleanUrl);
        AddRecipeImportHelper.setActiveStageListener(stage -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || binding == null) return;
            int labelRes;
            if (stage == AddRecipeImportHelper.ImportStageListener.STAGE_RESOLVING) {
                labelRes = R.string.import_stage_resolving;
            } else if (stage == AddRecipeImportHelper.ImportStageListener.STAGE_PARSING_DOM) {
                labelRes = R.string.import_stage_parsing_dom;
            } else if (stage == AddRecipeImportHelper.ImportStageListener.STAGE_PARSING) {
                labelRes = R.string.import_stage_parsing;
            } else if (stage == AddRecipeImportHelper.ImportStageListener.STAGE_MACROS) {
                labelRes = R.string.import_stage_macros;
            } else {
                labelRes = R.string.import_stage_fetching;
            }
            binding.txtImportStatus.setText(labelRes);
        }));
        addRecipeViewModel.startWebImport(
                cleanUrl,
                source,
                ThemeHelper.isTranslateImportsEnabled(this),
                getString(R.string.import_original_text_header),
                LanguageHelper.effectiveAppLanguageCode(this),
                isAutoTrigger
        );
    }

    private void applyImportedRecipe(WebRecipeParserUtil.ParsedWebRecipe finalParsed,
                                     String source, boolean isAutoTrigger,
                                     String localThumbUri) {
        if (!finalParsed.needsManualEntry
                && finalParsed.name.isEmpty() && finalParsed.chef.isEmpty()
                && !finalParsed.hasRichDetails && finalParsed.notes.isEmpty()
                && finalParsed.thumbnailUrl.isEmpty()) {
            if (!isAutoTrigger) {
                Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // On manual re-import over an already-filled recipe, show a selective diff dialog.
        boolean formHasContent = !safeText(binding.editRecipeName).isEmpty()
                || !safeText(binding.editIngredients).isEmpty()
                || !safeText(binding.editInstructions).isEmpty();
        if (!isAutoTrigger && formHasContent && !finalParsed.needsManualEntry) {
            showSelectiveImportDiffDialog(finalParsed, source, localThumbUri);
            return;
        }
        commitImportedFields(finalParsed, source, isAutoTrigger, localThumbUri,
                true, true, true, true, true);
    }

    private void showSelectiveImportDiffDialog(WebRecipeParserUtil.ParsedWebRecipe parsed,
                                               String source, String localThumbUri) {
        AddRecipeDialogHelper.showSelectiveImportDiffDialog(this, parsed,
                (applyTitle, applyIng, applyInst, applyNotes, applyNut) ->
                        commitImportedFields(parsed, source, false, localThumbUri,
                                applyTitle, applyIng, applyInst, applyNotes, applyNut));
    }

    private void commitImportedFields(WebRecipeParserUtil.ParsedWebRecipe finalParsed,
                                      String source, boolean isAutoTrigger,
                                      String localThumbUri,
                                      boolean applyTitleChef, boolean applyIngredients,
                                      boolean applyInstructions, boolean applyNotes,
                                      boolean applyNutrition) {
        if (applyTitleChef) {
            if (!finalParsed.name.isEmpty()
                    && (!isAutoTrigger || safeText(binding.editRecipeName).isEmpty())) {
                binding.editRecipeName.setText(finalParsed.name);
            }
            if (!finalParsed.chef.isEmpty()
                    && (!isAutoTrigger || safeText(binding.editChefName).isEmpty())) {
                binding.editChefName.setText(finalParsed.chef);
            }
        }
        // Live bug fix: respect isAutoTrigger on category as well as title/ingredients/instructions.
        if (!finalParsed.category.isEmpty()
                && (!isAutoTrigger || binding.spinnerCategory.getSelectedItemPosition() == 0)) {
            selectCategorySpinnerByKey(WebRecipeParserUtil.mapWebCategoryToAppCategory(finalParsed.category));
        }
        if (finalParsed.prepTimeMinutes > 0
                && (!isAutoTrigger || safeText(binding.editPrepTime).isEmpty())) {
            binding.editPrepTime.setText(String.valueOf(finalParsed.prepTimeMinutes));
        }
        if (finalParsed.cookTimeMinutes > 0
                && (!isAutoTrigger || safeText(binding.editCookTime).isEmpty())) {
            binding.editCookTime.setText(String.valueOf(finalParsed.cookTimeMinutes));
        }
        if (finalParsed.servings > 0
                && (!isAutoTrigger || safeText(binding.editServings).isEmpty()
                || safeText(binding.editServings).equals(String.valueOf(RecipeScalerUtil.DEFAULT_BASE_SERVINGS)))) {
            binding.editServings.setText(String.valueOf(finalParsed.servings));
        }
        if (applyIngredients && !finalParsed.ingredients.isEmpty()
                && (!isAutoTrigger || safeText(binding.editIngredients).isEmpty())) {
            binding.editIngredients.setText(finalParsed.ingredients);
        }
        if (applyInstructions && !finalParsed.instructions.isEmpty()
                && (!isAutoTrigger || safeText(binding.editInstructions).isEmpty())) {
            binding.editInstructions.setText(finalParsed.instructions);
        }
        if (applyNotes && !finalParsed.notes.isEmpty()
                && (!isAutoTrigger || safeText(binding.editNotes).isEmpty())) {
            binding.editNotes.setText(finalParsed.notes);
        }
        if (!finalParsed.occasionHint.isEmpty() && safeText(binding.editOccasion).isEmpty()) {
            binding.editOccasion.setText(finalParsed.occasionHint);
        }
        // Live bug fix: respect isAutoTrigger on nutrition fields instead of overwriting silently.
        if (applyNutrition) {
            if (!finalParsed.calories.isEmpty()
                    && (!isAutoTrigger || safeText(binding.nutritionSection.editCalories).isEmpty())) {
                binding.nutritionSection.editCalories.setText(finalParsed.calories);
            }
            if (!finalParsed.protein.isEmpty()
                    && (!isAutoTrigger || safeText(binding.nutritionSection.editProtein).isEmpty())) {
                binding.nutritionSection.editProtein.setText(finalParsed.protein);
            }
            if (!finalParsed.carbs.isEmpty()
                    && (!isAutoTrigger || safeText(binding.nutritionSection.editCarbs).isEmpty())) {
                binding.nutritionSection.editCarbs.setText(finalParsed.carbs);
            }
            if (!finalParsed.fats.isEmpty()
                    && (!isAutoTrigger || safeText(binding.nutritionSection.editFats).isEmpty())) {
                binding.nutritionSection.editFats.setText(finalParsed.fats);
            }
            if (!finalParsed.fiber.isEmpty()) metaFiber = finalParsed.fiber;
            if (!finalParsed.sugar.isEmpty()) metaSugar = finalParsed.sugar;
            if (!finalParsed.sodium.isEmpty()) metaSodium = finalParsed.sodium;
            if (!finalParsed.saturatedFat.isEmpty()) metaSaturatedFat = finalParsed.saturatedFat;
            if (!finalParsed.servingWeightGrams.isEmpty()) metaServingWeightGrams = finalParsed.servingWeightGrams;
            if (!finalParsed.nutritionSource.isEmpty()) metaNutritionSource = finalParsed.nutritionSource;
        }
        if (!finalParsed.sourceLanguage.isEmpty()) metaSourceLanguage = finalParsed.sourceLanguage;
        if (!finalParsed.originalName.isEmpty()) metaOriginalName = finalParsed.originalName;
        if (!finalParsed.originalIngredients.isEmpty()) metaOriginalIngredients = finalParsed.originalIngredients;
        if (!finalParsed.originalInstructions.isEmpty()) metaOriginalInstructions = finalParsed.originalInstructions;
        if (!finalParsed.cookware.isEmpty()) metaCookware = finalParsed.cookware;
        if (!finalParsed.dietaryTags.isEmpty()) metaDietaryTags = finalParsed.dietaryTags;
        if (!finalParsed.yieldText.isEmpty()) metaYieldText = finalParsed.yieldText;
        if (finalParsed.introSkipSeconds > 0) metaIntroSkipSeconds = finalParsed.introSkipSeconds;

        String thumbToUse = !localThumbUri.isEmpty() ? localThumbUri : finalParsed.thumbnailUrl;
        if (!thumbToUse.isEmpty() && !hasCustomLocalPhoto()) {
            generatedThumbnailUrl = thumbToUse;
            binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
            binding.cardPreviewContainer.setVisibility(View.VISIBLE);
            Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
        }

        if (finalParsed.needsManualEntry) {
            // Live bug fix: never inject placeholder text into editRecipeName where a user
            // could accidentally save it as the real recipe title.
            if (safeText(binding.editVideoUrl).isEmpty() && !finalParsed.sourceUrl.isEmpty()) {
                binding.editVideoUrl.setText(finalParsed.sourceUrl);
            }
            if (finalParsed.httpStatus == 429) {
                ImportQueueStore.enqueue(this, finalParsed.sourceUrl);
                ImportQueueStore.recordFailure(this, finalParsed.sourceUrl,
                        "rate_limited_429", finalParsed.retryAfterMs);
                Toast.makeText(this, R.string.toast_rate_limited_queued, Toast.LENGTH_LONG).show();
            } else if (finalParsed.httpStatus == 401 || finalParsed.httpStatus == 403) {
                Toast.makeText(this, R.string.toast_import_blocked_manual_entry, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, R.string.toast_import_blocked_manual_entry, Toast.LENGTH_LONG).show();
            }
            return;
        }

        if (!finalParsed.sourceUrl.isEmpty() && addRecipeViewModel != null) {
            int excludeId = existingRecipe != null ? existingRecipe.getId() : -1;
            addRecipeViewModel.checkDuplicateByImportUrl(finalParsed.sourceUrl, excludeId, duplicate -> {
                if (duplicate != null && !isFinishing() && !isDestroyed()) {
                    runOnUiThread(() -> Toast.makeText(this,
                            getString(R.string.toast_duplicate_resolved_url, duplicate.getName()),
                            Toast.LENGTH_LONG).show());
                }
            });
        }

        if (finalParsed.isRoundupPage) {
            Toast.makeText(this, R.string.import_warn_roundup_page, Toast.LENGTH_LONG).show();
        } else if (finalParsed.quantityMismatchWarning) {
            Toast.makeText(this, R.string.import_warn_quantity_drift, Toast.LENGTH_LONG).show();
        } else if (!finalParsed.calorieSanityPassed) {
            Toast.makeText(this, R.string.import_warn_macro_sanity, Toast.LENGTH_LONG).show();
        } else if (finalParsed.isPer100gNutrition) {
            Toast.makeText(this, R.string.import_note_per_100g, Toast.LENGTH_LONG).show();
        } else if (finalParsed.hasPinnedCommentCue && finalParsed.ingredients.isEmpty()) {
            Toast.makeText(this, R.string.import_note_pinned_comment_cue, Toast.LENGTH_LONG).show();
        } else if (finalParsed.translationTruncated) {
            Toast.makeText(this, R.string.import_warn_translation_truncated, Toast.LENGTH_LONG).show();
        } else if (!finalParsed.macroConfidenceSummary.isEmpty()) {
            Toast.makeText(this, finalParsed.macroConfidenceSummary, Toast.LENGTH_LONG).show();
        }

        int toastRes;
        if (LinkParserUtil.SOURCE_YOUTUBE.equals(source)) {
            toastRes = R.string.toast_youtube_imported;
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equals(source)) {
            toastRes = R.string.toast_instagram_imported;
        } else if (LinkParserUtil.SOURCE_TIKTOK.equals(source)) {
            toastRes = R.string.toast_tiktok_imported;
        } else if (LinkParserUtil.SOURCE_FACEBOOK.equals(source)) {
            toastRes = R.string.toast_facebook_imported;
        } else if (LinkParserUtil.SOURCE_X.equals(source)) {
            toastRes = R.string.toast_x_imported;
        } else if (LinkParserUtil.SOURCE_PINTEREST.equals(source)) {
            toastRes = R.string.toast_pinterest_imported;
        } else {
            toastRes = finalParsed.hasRichDetails
                    ? R.string.toast_web_recipe_imported
                    : R.string.toast_web_title_imported;
        }
        Toast.makeText(this, toastRes, Toast.LENGTH_SHORT).show();
    }

    private void maybeOfferDraftRecovery(Intent intent) {
        if (intent != null && Intent.ACTION_SEND.equals(intent.getAction())) return;
        ReliabilityAndStorageUtil.RecipeDraft draft = ReliabilityAndStorageUtil.loadDraft(this);
        if (draft == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_recipe_draft_title)
                .setMessage(R.string.add_recipe_draft_message)
                .setPositiveButton(R.string.add_recipe_draft_resume, (d, w) -> {
                    binding.editRecipeName.setText(draft.title);
                    binding.editChefName.setText(draft.chef);
                    binding.editIngredients.setText(draft.ingredients);
                    binding.editInstructions.setText(draft.instructions);
                    binding.editNotes.setText(draft.notes);
                })
                .setNegativeButton(R.string.add_recipe_draft_discard, (d, w) ->
                        ReliabilityAndStorageUtil.clearDraft(this))
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (existingRecipe == null && !isFinishing() && binding != null) {
            ReliabilityAndStorageUtil.saveDraft(this,
                    new ReliabilityAndStorageUtil.RecipeDraft(
                            safeText(binding.editRecipeName),
                            safeText(binding.editChefName),
                            safeText(binding.editIngredients),
                            safeText(binding.editInstructions),
                            safeText(binding.editNotes)));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        AddRecipeImportHelper.setActiveStageListener(null);
        autoImportHandler.removeCallbacksAndMessages(null);
        if (isFinishing() && addRecipeViewModel != null) {
            addRecipeViewModel.cancelActiveImport();
        }
    }
}
