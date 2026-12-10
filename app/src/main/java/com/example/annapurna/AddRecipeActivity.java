package com.example.annapurna;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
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

    // View References
    private ImageView btnBack, imgVideoPreview;
    private TextView txtAddRecipeTitle;
    private MaterialAutoCompleteTextView editChefName;
    private TextInputEditText editRecipeName, editPrepTime, editCookTime, editServings;
    private TextInputEditText editIngredients, editInstructions;
    private TextInputEditText editSecretTip, editOccasion, editNotes, editVideoUrl;
    private TextInputEditText editCalories, editProtein, editCarbs, editFats;
    private Spinner spinnerCategory, spinnerDifficulty;
    private TextView txtDetectedSource, txtSelectedVideoPath;
    private Button btnSelectVideo, btnSaveRecipe, btnImportWebUrl;
    private MaterialCardView cardVideoPicker, cardPreviewContainer;

    // Data State
    private RecipeViewModel recipeViewModel;
    private RecipeEntity existingRecipe;
    private int recipeId = -1;
    private String selectedVideoPath = "";
    private String currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
    private String generatedThumbnailUrl = "";
    private String initialSnapshot = "";

    private final ActivityResultLauncher<Intent> videoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri videoUri = result.getData().getData();
                    if (videoUri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    videoUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException ignored) {
                        }

                        selectedVideoPath = videoUri.toString();
                        currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
                        generatedThumbnailUrl = "";

                        editVideoUrl.setText("");
                        txtDetectedSource.setText(getString(R.string.source_local_video));
                        txtSelectedVideoPath.setVisibility(View.VISIBLE);

                        cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(videoUri).into(imgVideoPreview);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        initViews();
        setupCategorySpinner();
        setupDifficultySpinner();

        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        setupChefSuggestions();

        if (getIntent() != null) {
            recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);
            if (recipeId == -1) {
                recipeId = getIntent().getIntExtra("EXTRA_RECIPE_ID", -1);
            }
        }

        if (recipeId != -1) {
            if (txtAddRecipeTitle != null) {
                txtAddRecipeTitle.setText(R.string.title_edit_recipe);
            }
            btnSaveRecipe.setText(R.string.action_update_recipe);
            loadExistingRecipe(recipeId);
        } else {
            if (editServings != null) {
                editServings.setText(String.valueOf(RecipeScalerUtil.DEFAULT_BASE_SERVINGS));
            }
            handleIncomingSharedText(getIntent());
            initialSnapshot = captureFormSnapshot();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                attemptExitWithUnsavedCheck();
            }
        });
        btnBack.setOnClickListener(v -> attemptExitWithUnsavedCheck());

        View.OnClickListener pickVideoListener = v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("video/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            videoPickerLauncher.launch(intent);
        };
        btnSelectVideo.setOnClickListener(pickVideoListener);
        cardVideoPicker.setOnClickListener(pickVideoListener);

        editVideoUrl.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                processEnteredUrl(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnSaveRecipe.setOnClickListener(v -> saveRecipe());
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        txtAddRecipeTitle = findViewById(R.id.txtAddRecipeTitle);
        editRecipeName = findViewById(R.id.editRecipeName);
        editChefName = findViewById(R.id.editChefName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        editPrepTime = findViewById(R.id.editPrepTime);
        editCookTime = findViewById(R.id.editCookTime);
        editServings = findViewById(R.id.editServings);

        editIngredients = findViewById(R.id.editIngredients);
        editInstructions = findViewById(R.id.editInstructions);

        editSecretTip = findViewById(R.id.editSecretTip);
        editOccasion = findViewById(R.id.editOccasion);
        editNotes = findViewById(R.id.editNotes);

        editCalories = findViewById(R.id.editCalories);
        editProtein = findViewById(R.id.editProtein);
        editCarbs = findViewById(R.id.editCarbs);
        editFats = findViewById(R.id.editFats);

        editVideoUrl = findViewById(R.id.editVideoUrl);
        txtDetectedSource = findViewById(R.id.txtDetectedSource);
        cardVideoPicker = findViewById(R.id.cardVideoPicker);
        btnSelectVideo = findViewById(R.id.btnSelectVideo);
        txtSelectedVideoPath = findViewById(R.id.txtSelectedVideoPath);

        cardPreviewContainer = findViewById(R.id.cardPreviewContainer);
        imgVideoPreview = findViewById(R.id.imgVideoPreview);

        btnSaveRecipe = findViewById(R.id.btnSaveRecipe);
        btnImportWebUrl = findViewById(R.id.btnImportWebUrl);

        if (btnImportWebUrl != null) {
            btnImportWebUrl.setOnClickListener(v -> {
                String urlText = editVideoUrl != null && editVideoUrl.getText() != null
                        ? editVideoUrl.getText().toString()
                        : "";
                importRecipeFromWebUrl(urlText);
            });
        }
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
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDifficultySpinner() {
        if (spinnerDifficulty == null) return;
        String[] localizedLevels = new String[]{
                getString(R.string.diff_easy),
                getString(R.string.diff_medium),
                getString(R.string.diff_hard)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, localizedLevels);
        spinnerDifficulty.setAdapter(adapter);
    }

    private void loadExistingRecipe(int id) {
        recipeViewModel.getRecipeById(id).observe(this, recipe -> {
            if (recipe != null && existingRecipe == null) {
                existingRecipe = recipe;
                editRecipeName.setText(recipe.getName());
                editChefName.setText(recipe.getChef());
                editSecretTip.setText(recipe.getSecretTip());
                editOccasion.setText(recipe.getOccasion());
                editNotes.setText(recipe.getCookingNotes());

                if (editIngredients != null) editIngredients.setText(recipe.getIngredients());
                if (editInstructions != null) editInstructions.setText(recipe.getInstructions());
                if (editPrepTime != null && recipe.getPrepTimeMinutes() > 0) {
                    editPrepTime.setText(String.valueOf(recipe.getPrepTimeMinutes()));
                }
                if (editCookTime != null && recipe.getCookTimeMinutes() > 0) {
                    editCookTime.setText(String.valueOf(recipe.getCookTimeMinutes()));
                }
                if (editServings != null) {
                    editServings.setText(String.valueOf(recipe.getServings()));
                }

                if (editCalories != null) editCalories.setText(recipe.getCalories());
                if (editProtein != null) editProtein.setText(recipe.getProtein());
                if (editCarbs != null) editCarbs.setText(recipe.getCarbs());
                if (editFats != null) editFats.setText(recipe.getFats());

                selectCategorySpinnerByKey(normalizeCategoryForSpinner(recipe.getCategory()));
                selectDifficultySpinnerByKey(recipe.getDifficulty());

                generatedThumbnailUrl = recipe.getThumbnailUrl() != null ? recipe.getThumbnailUrl() : "";

                if (recipe.getVideoPath() != null && !recipe.getVideoPath().isEmpty()) {
                    if (LinkParserUtil.SOURCE_LOCAL.equalsIgnoreCase(recipe.getVideoSource())
                            && !recipe.getVideoPath().startsWith("http")) {
                        selectedVideoPath = recipe.getVideoPath();
                        currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
                        txtDetectedSource.setText(getString(R.string.source_local_video));
                        txtSelectedVideoPath.setVisibility(View.VISIBLE);
                        cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(Uri.parse(selectedVideoPath)).into(imgVideoPreview);
                    } else {
                        editVideoUrl.setText(recipe.getVideoPath());
                    }
                }
                initialSnapshot = captureFormSnapshot();
            }
        });
    }

    private void setupChefSuggestions() {
        if (editChefName == null || recipeViewModel == null) return;
        recipeViewModel.getUniqueChefs().observe(this, (List<String> chefs) -> {
            if (chefs == null || chefs.isEmpty()) return;
            ArrayAdapter<String> chefAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    chefs
            );
            editChefName.setAdapter(chefAdapter);
        });
    }

    private String captureFormSnapshot() {
        return safeText(editRecipeName) + "|" + safeText(editChefName) + "|"
                + safeText(editIngredients) + "|" + safeText(editInstructions) + "|"
                + safeText(editSecretTip) + "|" + safeText(editOccasion) + "|"
                + safeText(editNotes) + "|" + safeText(editVideoUrl) + "|"
                + selectedVideoPath;
    }

    private void attemptExitWithUnsavedCheck() {
        String current = captureFormSnapshot();
        if (Objects.equals(current, initialSnapshot)) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_discard_title)
                .setMessage(R.string.dialog_discard_message)
                .setPositiveButton(R.string.action_discard, (d, w) -> finish())
                .setNegativeButton(R.string.action_keep_editing, null)
                .show();
    }

    private void selectCategorySpinnerByKey(String categoryKey) {
        for (int i = 0; i < CATEGORY_KEYS.length; i++) {
            if (CATEGORY_KEYS[i].equalsIgnoreCase(categoryKey)) {
                spinnerCategory.setSelection(i);
                return;
            }
        }
    }

    private void selectDifficultySpinnerByKey(String difficultyKey) {
        if (spinnerDifficulty == null || difficultyKey == null) return;
        for (int i = 0; i < DIFFICULTY_KEYS.length; i++) {
            if (DIFFICULTY_KEYS[i].equalsIgnoreCase(difficultyKey)) {
                spinnerDifficulty.setSelection(i);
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
                String extractedUrl = LinkParserUtil.extractUrl(sharedText);
                editVideoUrl.setText(extractedUrl);
            }
        }
    }

    private void processEnteredUrl(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            if (LinkParserUtil.SOURCE_LOCAL.equals(currentVideoSource)
                    && !selectedVideoPath.isEmpty()
                    && !selectedVideoPath.startsWith("http")) {
                txtDetectedSource.setText(getString(R.string.source_local_video));
            } else {
                txtDetectedSource.setText("");
                cardPreviewContainer.setVisibility(View.GONE);
                selectedVideoPath = "";
                generatedThumbnailUrl = "";
                currentVideoSource = LinkParserUtil.SOURCE_LOCAL;
            }
            return;
        }

        txtSelectedVideoPath.setVisibility(View.GONE);

        String cleanUrl = LinkParserUtil.extractUrl(rawText);
        String detectedSource = LinkParserUtil.detectSource(cleanUrl);

        currentVideoSource = detectedSource;
        selectedVideoPath = cleanUrl;

        if (LinkParserUtil.SOURCE_YOUTUBE.equals(detectedSource)) {
            txtDetectedSource.setText(getString(R.string.source_youtube_detected));
            String ytId = LinkParserUtil.extractYouTubeId(cleanUrl);
            generatedThumbnailUrl = LinkParserUtil.getYouTubeThumbnailUrl(ytId);

            if (generatedThumbnailUrl != null && !generatedThumbnailUrl.isEmpty()) {
                cardPreviewContainer.setVisibility(View.VISIBLE);
                Glide.with(this).load(generatedThumbnailUrl).into(imgVideoPreview);
            }
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equals(detectedSource)) {
            txtDetectedSource.setText(getString(R.string.source_instagram_detected));
            generatedThumbnailUrl = "";
            cardPreviewContainer.setVisibility(View.GONE);
        } else {
            txtDetectedSource.setText(getString(R.string.source_external_web));
            generatedThumbnailUrl = "";
            cardPreviewContainer.setVisibility(View.GONE);
        }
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
        String name = safeText(editRecipeName);
        String chef = safeText(editChefName);
        int catIdx = spinnerCategory.getSelectedItemPosition();
        String category = (catIdx >= 0 && catIdx < CATEGORY_KEYS.length) ? CATEGORY_KEYS[catIdx] : "General";

        int diffIdx = spinnerDifficulty != null ? spinnerDifficulty.getSelectedItemPosition() : 0;
        String difficulty = (diffIdx >= 0 && diffIdx < DIFFICULTY_KEYS.length) ? DIFFICULTY_KEYS[diffIdx] : "Easy";

        if (name.isEmpty()) {
            editRecipeName.setError(getString(R.string.error_recipe_title_required));
            editRecipeName.requestFocus();
            return;
        }

        if (chef.isEmpty()) {
            editChefName.setError(getString(R.string.error_chef_required));
            editChefName.requestFocus();
            return;
        }

        int parsedServings = parseNonNegativeInt(editServings);
        if (parsedServings <= 0) {
            parsedServings = RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
        }

        RecipeEntity recipe = existingRecipe != null ? existingRecipe : new RecipeEntity();
        recipe.setName(name);
        recipe.setChef(chef);
        recipe.setCategory(category);
        recipe.setDifficulty(difficulty);
        recipe.setPrepTimeMinutes(parseNonNegativeInt(editPrepTime));
        recipe.setCookTimeMinutes(parseNonNegativeInt(editCookTime));
        recipe.setServings(parsedServings);

        recipe.setIngredients(safeText(editIngredients));
        recipe.setInstructions(safeText(editInstructions));

        recipe.setSecretTip(safeText(editSecretTip));
        recipe.setOccasion(safeText(editOccasion));
        recipe.setCookingNotes(safeText(editNotes));

        recipe.setCalories(safeText(editCalories));
        recipe.setProtein(safeText(editProtein));
        recipe.setCarbs(safeText(editCarbs));
        recipe.setFats(safeText(editFats));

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

    private void importRecipeFromWebUrl(String urlString) {
        String cleanUrl = LinkParserUtil.extractUrl(urlString);
        if (cleanUrl.isEmpty() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            Toast.makeText(this, R.string.toast_invalid_web_url, Toast.LENGTH_SHORT).show();
            return;
        }

        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(cleanUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(7000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");

                StringBuilder html = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null && html.length() < 400_000) {
                        html.append(line).append("\n");
                    }
                }

                WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html.toString());

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (parsed.name.isEmpty() && !parsed.hasRichDetails) {
                        Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!parsed.name.isEmpty() && editRecipeName != null) {
                        editRecipeName.setText(parsed.name);
                    }
                    if (!parsed.chef.isEmpty() && editChefName != null && safeText(editChefName).isEmpty()) {
                        editChefName.setText(parsed.chef);
                    }
                    if (!parsed.category.isEmpty()) {
                        selectCategorySpinnerByKey(WebRecipeParserUtil.mapWebCategoryToAppCategory(parsed.category));
                    }
                    if (parsed.prepTimeMinutes > 0 && editPrepTime != null) {
                        editPrepTime.setText(String.valueOf(parsed.prepTimeMinutes));
                    }
                    if (parsed.cookTimeMinutes > 0 && editCookTime != null) {
                        editCookTime.setText(String.valueOf(parsed.cookTimeMinutes));
                    }
                    if (parsed.servings > 0 && editServings != null) {
                        editServings.setText(String.valueOf(parsed.servings));
                    }
                    if (!parsed.ingredients.isEmpty() && editIngredients != null) {
                        editIngredients.setText(parsed.ingredients);
                    }
                    if (!parsed.instructions.isEmpty() && editInstructions != null) {
                        editInstructions.setText(parsed.instructions);
                    }
                    if (!parsed.calories.isEmpty() && editCalories != null) editCalories.setText(parsed.calories);
                    if (!parsed.protein.isEmpty() && editProtein != null) editProtein.setText(parsed.protein);
                    if (!parsed.carbs.isEmpty() && editCarbs != null) editCarbs.setText(parsed.carbs);
                    if (!parsed.fats.isEmpty() && editFats != null) editFats.setText(parsed.fats);
                    if (!parsed.thumbnailUrl.isEmpty() && generatedThumbnailUrl.isEmpty()) {
                        generatedThumbnailUrl = parsed.thumbnailUrl;
                        cardPreviewContainer.setVisibility(View.VISIBLE);
                        Glide.with(this).load(generatedThumbnailUrl).into(imgVideoPreview);
                    }

                    Toast.makeText(this,
                            parsed.hasRichDetails ? R.string.toast_web_recipe_imported : R.string.toast_web_title_imported,
                            Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_web_import_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }
}
