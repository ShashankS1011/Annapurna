// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.webkit.MimeTypeMap;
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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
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
    private volatile boolean isCopyingLocalVideo = false;
    private volatile boolean isCopyingLocalPhoto = false;
    private int localVideoCopyGeneration = 0;
    private int localPhotoCopyGeneration = 0;
    private static final long MAX_LOCAL_VIDEO_COPY_BYTES = 250L * 1024L * 1024L;
    private static final long MAX_LOCAL_PHOTO_COPY_BYTES = 25L * 1024L * 1024L;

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

        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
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
            String resolvedPath = null;
            try {
                long declaredSize = queryOpenableSize(sourceUri);
                if (declaredSize <= MAX_LOCAL_PHOTO_COPY_BYTES) {
                    String mimeType = getContentResolver().getType(sourceUri);
                    String ext = mimeType != null
                            ? MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                            : null;
                    String safeExt = (ext != null && !ext.isEmpty()) ? "." + ext : ".jpg";

                    File dir = new File(getFilesDir(), "recipe_photos");
                    if (dir.exists() || dir.mkdirs()) {
                        File destFile = new File(dir, "photo_" + System.currentTimeMillis() + safeExt);
                        if (copyUriToFile(sourceUri, destFile, MAX_LOCAL_PHOTO_COPY_BYTES)) {
                            resolvedPath = Uri.fromFile(destFile).toString();
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            final String finalCopiedUri = resolvedPath;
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
            String resolvedPath = null;
            try {
                long declaredSize = queryOpenableSize(sourceUri);
                if (declaredSize <= MAX_LOCAL_VIDEO_COPY_BYTES) {
                    String mimeType = getContentResolver().getType(sourceUri);
                    String ext = mimeType != null
                            ? MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                            : null;
                    String safeExt = (ext != null && !ext.isEmpty()) ? "." + ext : ".mp4";

                    File dir = new File(getFilesDir(), "recipe_videos");
                    if (dir.exists() || dir.mkdirs()) {
                        File destFile = new File(dir, "vid_" + System.currentTimeMillis() + safeExt);
                        if (copyUriToFile(sourceUri, destFile, MAX_LOCAL_VIDEO_COPY_BYTES)) {
                            resolvedPath = Uri.fromFile(destFile).toString();
                        }
                    }
                }
            } catch (Exception ignored) {
            }

            final String finalCopiedUri = resolvedPath;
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

    private long queryOpenableSize(Uri sourceUri) {
        try (Cursor cursor = getContentResolver().query(
                sourceUri,
                new String[]{OpenableColumns.SIZE},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    return cursor.getLong(sizeIdx);
                }
            }
        } catch (Exception ignored) {
        }
        return -1L;
    }

    private boolean copyUriToFile(Uri sourceUri, File destFile, long maxBytes) throws Exception {
        long copied = 0L;
        boolean exceededCap = false;
        try (InputStream in = getContentResolver().openInputStream(sourceUri);
             FileOutputStream out = new FileOutputStream(destFile)) {
            if (in != null) {
                byte[] buf = new byte[16 * 1024];
                int read;
                while ((read = in.read(buf)) != -1) {
                    copied += read;
                    if (copied > maxBytes) {
                        exceededCap = true;
                        break;
                    }
                    out.write(buf, 0, read);
                }
                out.flush();
            }
        }
        if (exceededCap || copied == 0L) {
            if (destFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                destFile.delete();
            }
            return false;
        }
        return true;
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
            if (pendingAutoImportRunnable != null) {
                autoImportHandler.removeCallbacks(pendingAutoImportRunnable);
                pendingAutoImportRunnable = null;
            }
            String urlText = binding.editVideoUrl.getText() != null
                    ? binding.editVideoUrl.getText().toString()
                    : "";
            importRecipeFromWebUrl(urlText, false);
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
                + selectedVideoPath + "|" + generatedThumbnailUrl;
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
        if (intent != null && Intent.ACTION_SEND.equals(intent.getAction()) && "text/plain".equals(intent.getType())) {
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (sharedText != null && !sharedText.isEmpty()) {
                String extractedUrl = LinkParserUtil.normalizeWebUrl(sharedText);
                if (extractedUrl.startsWith("https://") || extractedUrl.startsWith("http://")) {
                    lastAutoImportedUrl = extractedUrl;
                    binding.editVideoUrl.setText(extractedUrl);
                    importRecipeFromWebUrl(extractedUrl, true);
                } else {
                    binding.editVideoUrl.setText(extractedUrl);
                }
            }
        }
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
            binding.txtDetectedSource.setText(getString(R.string.source_instagram_detected));
            binding.txtPreviewBadge.setText(R.string.media_badge_instagram);
            binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
            binding.cardPreviewContainer.setVisibility(View.VISIBLE);
            if (generatedThumbnailUrl != null && !generatedThumbnailUrl.isEmpty()) {
                Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
            } else {
                Glide.with(this).clear(binding.imgVideoPreview);
                binding.imgVideoPreview.setImageDrawable(null);
            }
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

    private boolean isCompleteImportableUrl(String cleanUrl, String detectedSource) {
        if (cleanUrl == null || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return false;
        }
        if (LinkParserUtil.SOURCE_YOUTUBE.equals(detectedSource)) {
            return LinkParserUtil.extractYouTubeId(cleanUrl) != null;
        }
        if (LinkParserUtil.SOURCE_INSTAGRAM.equals(detectedSource)) {
            String lower = cleanUrl.toLowerCase(Locale.ROOT);
            return lower.contains("/reel/") || lower.contains("/reels/")
                    || lower.contains("/p/") || lower.contains("/tv/");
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

        recipe.setVideoPath(selectedVideoPath);
        recipe.setVideoSource(currentVideoSource);
        recipe.setThumbnailUrl(generatedThumbnailUrl);

        if (existingRecipe != null) {
            recipeViewModel.updateRecipe(recipe);
            Toast.makeText(this, R.string.toast_recipe_updated, Toast.LENGTH_SHORT).show();
        } else {
            recipeViewModel.insert(recipe);
            Toast.makeText(this, R.string.toast_recipe_saved, Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void setImportingUi(boolean importing) {
        binding.progressImport.setVisibility(importing ? View.VISIBLE : View.GONE);
        binding.btnImportWebUrl.setEnabled(!importing);
        binding.btnImportWebUrl.setText(importing ? R.string.action_importing_recipe : R.string.action_import_web_recipe);
    }

    private String fetchUrlBody(String targetUrl, int maxChars, String customUserAgent) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(targetUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setInstanceFollowRedirects(true);
            String ua = (customUserAgent != null && !customUserAgent.isEmpty())
                    ? customUserAgent
                    : "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36";
            conn.setRequestProperty("User-Agent", ua);
            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");

            int status = conn.getResponseCode();
            if (status >= 400) {
                return "";
            }
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null && body.length() < maxChars) {
                    body.append(line).append("\n");
                }
            }
            return body.toString();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void mergeParsedRecipe(WebRecipeParserUtil.ParsedWebRecipe target, WebRecipeParserUtil.ParsedWebRecipe source) {
        if (target == null || source == null) return;
        if (target.name.isEmpty()) target.name = source.name;
        if (target.chef.isEmpty()) target.chef = source.chef;
        if (target.thumbnailUrl.isEmpty()) target.thumbnailUrl = source.thumbnailUrl;
        if (target.ingredients.isEmpty()) target.ingredients = source.ingredients;
        if (target.instructions.isEmpty()) target.instructions = source.instructions;
        if (target.notes.isEmpty()) target.notes = source.notes;
        if (target.servings == 0) target.servings = source.servings;
        if (target.prepTimeMinutes == 0) target.prepTimeMinutes = source.prepTimeMinutes;
        if (target.cookTimeMinutes == 0) target.cookTimeMinutes = source.cookTimeMinutes;
        if (target.category.isEmpty()) target.category = source.category;
        target.hasRichDetails = !target.ingredients.isEmpty()
                || !target.instructions.isEmpty()
                || target.prepTimeMinutes > 0
                || target.cookTimeMinutes > 0
                || !target.notes.isEmpty();
    }

    private void importRecipeFromWebUrl(String urlString, boolean isAutoTrigger) {
        String cleanUrl = LinkParserUtil.normalizeWebUrl(urlString);
        if (cleanUrl.isEmpty() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            if (!isAutoTrigger) {
                Toast.makeText(this, R.string.toast_invalid_web_url, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        lastAutoImportedUrl = cleanUrl;
        setImportingUi(true);
        final String source = LinkParserUtil.detectSource(cleanUrl);

        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            try {
                WebRecipeParserUtil.ParsedWebRecipe parsed = new WebRecipeParserUtil.ParsedWebRecipe();

                if (LinkParserUtil.SOURCE_YOUTUBE.equals(source)) {
                    String ytId = LinkParserUtil.extractYouTubeId(cleanUrl);
                    String oEmbedUrl = LinkParserUtil.getYouTubeOEmbedUrl(cleanUrl);
                    if (oEmbedUrl != null) {
                        try {
                            String oEmbedJson = fetchUrlBody(oEmbedUrl, 50_000, null);
                            parsed = WebRecipeParserUtil.parseYouTubeOEmbedJson(oEmbedJson, ytId);
                        } catch (Exception ignored) {
                        }
                    }
                    String watchUrl = ytId != null ? LinkParserUtil.getCanonicalYouTubeUrl(ytId) + "&hl=en" : cleanUrl;
                    try {
                        String ytHtml = fetchUrlBody(watchUrl, 1_200_000, null);
                        WebRecipeParserUtil.ParsedWebRecipe htmlParsed = WebRecipeParserUtil.parseYouTubeHtml(ytHtml, ytId);
                        mergeParsedRecipe(parsed, htmlParsed);
                    } catch (Exception ignored) {
                    }
                } else if (LinkParserUtil.SOURCE_INSTAGRAM.equals(source)) {
                    String igUrl = LinkParserUtil.buildCleanInstagramPostUrl(cleanUrl);
                    try {
                        String igHtml = fetchUrlBody(
                                igUrl,
                                500_000,
                                "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)"
                        );
                        parsed = WebRecipeParserUtil.parseInstagramHtml(igHtml);
                    } catch (Exception ignored) {
                    }
                    if (parsed.chef.isEmpty() || parsed.name.isEmpty() || (!parsed.hasRichDetails && parsed.notes.isEmpty())) {
                        String embedUrl = LinkParserUtil.getInstagramEmbedCaptionedUrl(cleanUrl);
                        if (!embedUrl.isEmpty()) {
                            try {
                                String embedHtml = fetchUrlBody(embedUrl, 500_000, null);
                                WebRecipeParserUtil.ParsedWebRecipe embedParsed = WebRecipeParserUtil.parseInstagramHtml(embedHtml);
                                mergeParsedRecipe(parsed, embedParsed);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                } else {
                    String html = fetchUrlBody(cleanUrl, 450_000, null);
                    parsed = WebRecipeParserUtil.parseHtml(html);
                }

                final WebRecipeParserUtil.ParsedWebRecipe finalParsed = parsed;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setImportingUi(false);

                    if (finalParsed.name.isEmpty() && finalParsed.chef.isEmpty()
                            && !finalParsed.hasRichDetails && finalParsed.notes.isEmpty()
                            && finalParsed.thumbnailUrl.isEmpty()) {
                        if (!isAutoTrigger) {
                            Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }

                    if (!finalParsed.name.isEmpty()
                            && (!isAutoTrigger || safeText(binding.editRecipeName).isEmpty())) {
                        binding.editRecipeName.setText(finalParsed.name);
                    }
                    if (!finalParsed.chef.isEmpty()
                            && (!isAutoTrigger || safeText(binding.editChefName).isEmpty())) {
                        binding.editChefName.setText(finalParsed.chef);
                    }
                    if (!finalParsed.category.isEmpty()) {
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
                    if (!finalParsed.ingredients.isEmpty()
                            && (!isAutoTrigger || safeText(binding.editIngredients).isEmpty())) {
                        binding.editIngredients.setText(finalParsed.ingredients);
                    }
                    if (!finalParsed.instructions.isEmpty()
                            && (!isAutoTrigger || safeText(binding.editInstructions).isEmpty())) {
                        binding.editInstructions.setText(finalParsed.instructions);
                    }
                    if (!finalParsed.notes.isEmpty()
                            && (!isAutoTrigger || safeText(binding.editNotes).isEmpty())) {
                        binding.editNotes.setText(finalParsed.notes);
                    }
                    if (!finalParsed.calories.isEmpty()) binding.nutritionSection.editCalories.setText(finalParsed.calories);
                    if (!finalParsed.protein.isEmpty()) binding.nutritionSection.editProtein.setText(finalParsed.protein);
                    if (!finalParsed.carbs.isEmpty()) binding.nutritionSection.editCarbs.setText(finalParsed.carbs);
                    if (!finalParsed.fats.isEmpty()) binding.nutritionSection.editFats.setText(finalParsed.fats);
                    if (!finalParsed.thumbnailUrl.isEmpty() && !hasCustomLocalPhoto()) {
                        generatedThumbnailUrl = finalParsed.thumbnailUrl;
                        binding.imgPreviewPlayIcon.setVisibility(View.VISIBLE);
                        binding.cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(generatedThumbnailUrl).into(binding.imgVideoPreview);
                    }

                    int toastRes = LinkParserUtil.SOURCE_YOUTUBE.equals(source)
                            ? R.string.toast_youtube_imported
                            : (LinkParserUtil.SOURCE_INSTAGRAM.equals(source)
                                ? R.string.toast_instagram_imported
                                : (finalParsed.hasRichDetails ? R.string.toast_web_recipe_imported : R.string.toast_web_title_imported));
                    Toast.makeText(this, toastRes, Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        setImportingUi(false);
                        if (!isAutoTrigger) {
                            Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        autoImportHandler.removeCallbacksAndMessages(null);
    }
}
