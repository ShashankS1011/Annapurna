package com.example.annapurna;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeDetailActivity extends BaseActivity {

    public static final String EXTRA_RECIPE_ID = "RECIPE_ID";
    private static final String TAG = "RecipeDetail";

    private RecipeViewModel recipeViewModel;
    private int recipeId = -1;
    private RecipeEntity currentRecipe;
    private TextToSpeech textToSpeech;

    // View References
    private ImageView btnBack;
    private ImageButton btnFavorite, btnShare;
    private TextView txtTitle, txtChef, txtCategory, txtDetailMeta;
    private TextView txtSecretTip, txtNotes, txtInstructions, txtNutrition;
    private View cardSecretTip, cardNotes, cardNutrition, videoContainer;

    // Checklist, Servings & Timer References
    private LinearLayout layoutIngredientsContainer;
    private TextView txtTimerDisplay;
    private Button btnStartTimer, btnResetTimer;
    private Button btnEditRecipe, btnOpenExternal, btnDeleteRecipe;
    private Button btnAddToGroceryList, btnAddToMealPlan, btnSpeakInstructions;
    private int servingCount = RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
    private TextView txtServingCount;
    private Button btnDecreaseServings, btnIncreaseServings;

    // Timer Variables
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private long secondsElapsed = 0;
    private boolean isTimerRunning = false;
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            secondsElapsed++;
            long mins = secondsElapsed / 60;
            long secs = secondsElapsed % 60;
            if (txtTimerDisplay != null) {
                txtTimerDisplay.setText(getString(R.string.timer_running_format, mins, secs));
            }
            timerHandler.postDelayed(this, 1000);
        }
    };

    // Media Players
    private PlayerView playerView;
    private WebView webViewPlayer;
    private ExoPlayer player;
    private long playbackPosition = 0;

    // Fullscreen WebView Management
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private FrameLayout fullscreenContainer;
    private WebChromeClient customWebChromeClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        if (getIntent() != null) {
            recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);
            if (recipeId == -1) {
                recipeId = getIntent().getIntExtra("EXTRA_RECIPE_ID", -1);
            }
        }

        if (recipeId == -1) {
            Toast.makeText(this, R.string.toast_recipe_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupOnBackPressedDispatcher();
        initViews();
        setupViewModel();
    }

    private void setupOnBackPressedDispatcher() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (customView != null && customWebChromeClient != null) {
                    customWebChromeClient.onHideCustomView();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        boolean isCookingModeEnabled = ThemeHelper.isCookingModeEnabled(this);
        if (getWindow() != null) {
            getWindow().getDecorView().post(() -> updateCookingMode(isCookingModeEnabled));
        }

        if (webViewPlayer != null) {
            webViewPlayer.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webViewPlayer != null) {
            webViewPlayer.onPause();
        }
    }

    private void updateCookingMode(boolean enabled) {
        if (enabled) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            getWindow().getDecorView().setKeepScreenOn(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setTurnScreenOn(true);
            }
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            getWindow().getDecorView().setKeepScreenOn(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setTurnScreenOn(false);
            }
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnDetailFavorite);
        btnShare = findViewById(R.id.btnDetailShare);

        txtTitle = findViewById(R.id.txtDetailTitle);
        txtChef = findViewById(R.id.txtDetailChef);
        txtCategory = findViewById(R.id.txtDetailCategory);
        txtDetailMeta = findViewById(R.id.txtDetailMeta);
        txtSecretTip = findViewById(R.id.txtDetailSecretTip);
        txtNotes = findViewById(R.id.txtDetailNotes);
        txtInstructions = findViewById(R.id.txtDetailInstructions);

        cardSecretTip = findViewById(R.id.cardSecretTip);
        cardNotes = findViewById(R.id.cardNotes);
        cardNutrition = findViewById(R.id.cardNutrition);
        txtNutrition = findViewById(R.id.txtDetailNutrition);
        videoContainer = findViewById(R.id.videoContainer);

        layoutIngredientsContainer = findViewById(R.id.layoutIngredientsContainer);
        txtTimerDisplay = findViewById(R.id.txtTimerDisplay);
        btnStartTimer = findViewById(R.id.btnStartTimer);
        btnResetTimer = findViewById(R.id.btnResetTimer);

        txtServingCount = findViewById(R.id.txtServingCount);
        btnDecreaseServings = findViewById(R.id.btnDecreaseServings);
        btnIncreaseServings = findViewById(R.id.btnIncreaseServings);

        btnEditRecipe = findViewById(R.id.btnEditRecipe);
        btnOpenExternal = findViewById(R.id.btnOpenExternal);
        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);
        btnAddToGroceryList = findViewById(R.id.btnAddToGroceryList);
        btnAddToMealPlan = findViewById(R.id.btnAddToMealPlan);
        btnSpeakInstructions = findViewById(R.id.btnSpeakInstructions);

        playerView = findViewById(R.id.playerView);
        webViewPlayer = findViewById(R.id.webViewPlayer);

        updateServingDisplay();
        setupWebView();
        initTextToSpeech();
        setupListeners();
    }

    private void updateServingDisplay() {
        if (txtServingCount != null) {
            txtServingCount.setText(getString(R.string.servings_count_format, servingCount));
        }
        if (currentRecipe != null) {
            populateNutrition(currentRecipe);
            populateIngredientsChecklist(currentRecipe.getIngredients());
        }
    }

    private void setupListeners() {
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnDecreaseServings != null) {
            btnDecreaseServings.setOnClickListener(v -> {
                if (servingCount > 1) {
                    servingCount--;
                    updateServingDisplay();
                }
            });
        }

        if (btnIncreaseServings != null) {
            btnIncreaseServings.setOnClickListener(v -> {
                if (servingCount < 50) {
                    servingCount++;
                    updateServingDisplay();
                }
            });
        }

        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(v -> {
                if (currentRecipe != null) {
                    recipeViewModel.toggleFavorite(currentRecipe.getId(), currentRecipe.isFavorite());
                }
            });
        }

        if (btnShare != null) {
            btnShare.setOnClickListener(v -> {
                if (currentRecipe != null) shareRecipe(currentRecipe);
            });
        }

        btnStartTimer.setOnClickListener(v -> {
            if (isTimerRunning) {
                timerHandler.removeCallbacks(timerRunnable);
                btnStartTimer.setText(R.string.action_start);
                isTimerRunning = false;
            } else {
                timerHandler.postDelayed(timerRunnable, 1000);
                btnStartTimer.setText(R.string.action_pause);
                isTimerRunning = true;
            }
        });

        btnResetTimer.setOnClickListener(v -> {
            timerHandler.removeCallbacks(timerRunnable);
            secondsElapsed = 0;
            isTimerRunning = false;
            txtTimerDisplay.setText(R.string.timer_initial);
            btnStartTimer.setText(R.string.action_start);
        });

        btnEditRecipe.setOnClickListener(v -> {
            if (currentRecipe != null) {
                Intent intent = new Intent(this, AddRecipeActivity.class);
                intent.putExtra(EXTRA_RECIPE_ID, currentRecipe.getId());
                startActivity(intent);
            }
        });

        btnOpenExternal.setOnClickListener(v -> {
            if (currentRecipe != null && currentRecipe.getVideoPath() != null && !currentRecipe.getVideoPath().isEmpty()) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentRecipe.getVideoPath()));
                startActivity(browserIntent);
            } else {
                Toast.makeText(this, R.string.toast_no_valid_link, Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteRecipe.setOnClickListener(v -> confirmDeletion());

        if (btnAddToGroceryList != null) {
            btnAddToGroceryList.setOnClickListener(v -> addIngredientsToGroceryList());
        }

        if (btnAddToMealPlan != null) {
            btnAddToMealPlan.setOnClickListener(v -> showAddToMealPlanDialog());
        }

        if (btnSpeakInstructions != null) {
            btnSpeakInstructions.setOnClickListener(v -> toggleSpeakInstructions());
        }
    }

    private void initTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
                textToSpeech.setLanguage(Locale.getDefault());
                textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) {}
                    @Override public void onDone(String utteranceId) {
                        runOnUiThread(() -> {
                            if (btnSpeakInstructions != null) {
                                btnSpeakInstructions.setText(R.string.action_read_aloud);
                            }
                        });
                    }
                    @Override public void onError(String utteranceId) {
                        runOnUiThread(() -> {
                            if (btnSpeakInstructions != null) {
                                btnSpeakInstructions.setText(R.string.action_read_aloud);
                            }
                        });
                    }
                });
            }
        });
    }

    private void toggleSpeakInstructions() {
        if (textToSpeech == null) return;
        if (textToSpeech.isSpeaking()) {
            textToSpeech.stop();
            if (btnSpeakInstructions != null) btnSpeakInstructions.setText(R.string.action_read_aloud);
        } else {
            String speechText = currentRecipe != null ? currentRecipe.getInstructions() : "";
            if ((speechText == null || speechText.trim().isEmpty()) && currentRecipe != null) {
                speechText = currentRecipe.getCookingNotes();
            }
            if (speechText != null && !speechText.trim().isEmpty()) {
                textToSpeech.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "RecipeInstructionsTTS");
                if (btnSpeakInstructions != null) btnSpeakInstructions.setText(R.string.action_stop_reading);
            } else {
                Toast.makeText(this, R.string.toast_no_instructions_tts, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addIngredientsToGroceryList() {
        if (currentRecipe == null || currentRecipe.getIngredients() == null || currentRecipe.getIngredients().trim().isEmpty()) {
            Toast.makeText(this, R.string.toast_no_ingredients_to_add, Toast.LENGTH_SHORT).show();
            return;
        }

        String raw = currentRecipe.getIngredients();
        String[] lines = raw.split("\n|,");
        List<GroceryItemEntity> itemsToAdd = new ArrayList<>();

        for (String line : lines) {
            String clean = line.trim().replaceAll("^[•\\-\\*]\\s*", "");
            if (!clean.isEmpty()) {
                String scaled = RecipeScalerUtil.scaleIngredientLine(
                        clean, RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);
                itemsToAdd.add(new GroceryItemEntity(scaled, currentRecipe.getName()));
            }
        }

        if (itemsToAdd.isEmpty()) {
            Toast.makeText(this, R.string.toast_no_valid_ingredients, Toast.LENGTH_SHORT).show();
            return;
        }

        final String recipeName = currentRecipe.getName();
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            AppDatabase database = AppDatabase.getInstance(getApplicationContext());
            database.groceryDao().insertGroceryItems(itemsToAdd);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            getString(R.string.toast_added_ingredients_grocery, itemsToAdd.size(), recipeName),
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showAddToMealPlanDialog() {
        if (currentRecipe == null) return;

        String[] days = new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        String[] mealTypes = new String[]{"Breakfast", "Lunch", "Snacks", "Dinner"};

        final int[] selectedDayIdx = {0};
        final int[] selectedMealIdx = {0};

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_select_day_title)
                .setSingleChoiceItems(days, 0, (dialog, which) -> selectedDayIdx[0] = which)
                .setPositiveButton(R.string.action_next, (dialog, which) -> {
                    String chosenDay = days[selectedDayIdx[0]];
                    new AlertDialog.Builder(this)
                            .setTitle(getString(R.string.dialog_select_meal_type_title, chosenDay))
                            .setSingleChoiceItems(mealTypes, 0, (d2, w2) -> selectedMealIdx[0] = w2)
                            .setPositiveButton(R.string.action_save, (d2, w2) -> {
                                String chosenMeal = mealTypes[selectedMealIdx[0]];
                                saveMealPlan(chosenDay, chosenMeal);
                            })
                            .setNegativeButton(R.string.action_cancel, null)
                            .show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void saveMealPlan(String day, String mealType) {
        if (currentRecipe == null) return;
        final int rId = currentRecipe.getId();
        final String rName = currentRecipe.getName();
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            AppDatabase database = AppDatabase.getInstance(getApplicationContext());
            MealPlanEntity plan = new MealPlanEntity(day, mealType, rId, rName);
            database.mealPlanDao().insertOrUpdateMealPlan(plan);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, getString(R.string.toast_meal_planned, rName, day, mealType), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void confirmDeletion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_recipe_title)
                .setMessage(R.string.dialog_delete_recipe_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    if (currentRecipe != null) {
                        recipeViewModel.deleteRecipe(currentRecipe);
                        Toast.makeText(this, R.string.toast_recipe_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void setupViewModel() {
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        recipeViewModel.getRecipeById(recipeId).observe(this, recipe -> {
            if (recipe != null) {
                currentRecipe = recipe;
                populateRecipeDetails(recipe);
            }
        });
    }

    private void populateRecipeDetails(RecipeEntity recipe) {
        if (txtTitle != null) txtTitle.setText(recipe.getName());
        if (txtChef != null) txtChef.setText(getString(R.string.label_chef_prefix, recipe.getChef()));
        if (txtCategory != null) txtCategory.setText(recipe.getCategory());

        if (txtDetailMeta != null) {
            StringBuilder meta = new StringBuilder();
            if (recipe.getPrepTimeMinutes() > 0) {
                meta.append(getString(R.string.meta_prep_mins, recipe.getPrepTimeMinutes()));
            }
            if (recipe.getCookTimeMinutes() > 0) {
                if (meta.length() > 0) meta.append("  •  ");
                meta.append(getString(R.string.meta_cook_mins, recipe.getCookTimeMinutes()));
            }
            if (recipe.getDifficulty() != null && !recipe.getDifficulty().trim().isEmpty()) {
                if (meta.length() > 0) meta.append("  •  ");
                meta.append(recipe.getDifficulty());
            }
            if (meta.length() > 0) {
                txtDetailMeta.setText(meta.toString());
                txtDetailMeta.setVisibility(View.VISIBLE);
            } else {
                txtDetailMeta.setVisibility(View.GONE);
            }
        }

        if (btnFavorite != null) {
            btnFavorite.setImageResource(
                    recipe.isFavorite() ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off
            );
        }

        if (recipe.getSecretTip() != null && !recipe.getSecretTip().trim().isEmpty()) {
            if (cardSecretTip != null) cardSecretTip.setVisibility(View.VISIBLE);
            if (txtSecretTip != null) txtSecretTip.setText(recipe.getSecretTip());
        } else if (cardSecretTip != null) {
            cardSecretTip.setVisibility(View.GONE);
        }

        populateNutrition(recipe);

        if (recipe.getCookingNotes() != null && !recipe.getCookingNotes().trim().isEmpty()) {
            if (cardNotes != null) cardNotes.setVisibility(View.VISIBLE);
            if (txtNotes != null) txtNotes.setText(recipe.getCookingNotes());
        } else if (cardNotes != null) {
            cardNotes.setVisibility(View.GONE);
        }

        populateIngredientsChecklist(recipe.getIngredients());

        if (txtInstructions != null) {
            if (recipe.getInstructions() != null && !recipe.getInstructions().trim().isEmpty()) {
                txtInstructions.setText(recipe.getInstructions());
            } else {
                txtInstructions.setText(R.string.empty_instructions_placeholder);
            }
        }

        handleVideoPlayback(recipe);
    }

    private void populateNutrition(RecipeEntity recipe) {
        StringBuilder nutStr = new StringBuilder();
        if (recipe.getCalories() != null && !recipe.getCalories().trim().isEmpty()) {
            String cal = RecipeScalerUtil.scaleNutritionValue(
                    recipe.getCalories(), RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);
            nutStr.append(getString(R.string.nut_calories_format, cal)).append("   ");
        }
        if (recipe.getProtein() != null && !recipe.getProtein().trim().isEmpty()) {
            String prot = RecipeScalerUtil.scaleNutritionValue(
                    recipe.getProtein(), RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);
            nutStr.append(getString(R.string.nut_protein_format, prot)).append("   ");
        }
        if (recipe.getCarbs() != null && !recipe.getCarbs().trim().isEmpty()) {
            String carbs = RecipeScalerUtil.scaleNutritionValue(
                    recipe.getCarbs(), RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);
            nutStr.append(getString(R.string.nut_carbs_format, carbs)).append("   ");
        }
        if (recipe.getFats() != null && !recipe.getFats().trim().isEmpty()) {
            String fats = RecipeScalerUtil.scaleNutritionValue(
                    recipe.getFats(), RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);
            nutStr.append(getString(R.string.nut_fats_format, fats));
        }

        if (nutStr.length() > 0) {
            if (cardNutrition != null) cardNutrition.setVisibility(View.VISIBLE);
            if (txtNutrition != null) txtNutrition.setText(nutStr.toString().trim());
        } else if (cardNutrition != null) {
            cardNutrition.setVisibility(View.GONE);
        }
    }

    private void populateIngredientsChecklist(String rawIngredients) {
        if (layoutIngredientsContainer == null) return;
        layoutIngredientsContainer.removeAllViews();

        int mainTextColor = ThemeHelper.resolveColorAttr(this, R.attr.kitchenTextMain);
        int secondaryTextColor = ThemeHelper.resolveColorAttr(this, R.attr.kitchenTextSecondary);

        if (rawIngredients == null || rawIngredients.trim().isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(R.string.empty_ingredients_placeholder);
            emptyText.setTextColor(secondaryTextColor);
            layoutIngredientsContainer.addView(emptyText);
            return;
        }

        String[] items = rawIngredients.split("\n|,");
        for (String item : items) {
            String trimmed = item.trim().replaceAll("^[•\\-\\*]\\s*", "");
            if (trimmed.isEmpty()) continue;

            String scaledText = RecipeScalerUtil.scaleIngredientLine(
                    trimmed, RecipeScalerUtil.DEFAULT_BASE_SERVINGS, servingCount);

            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(scaledText);
            checkBox.setTextColor(mainTextColor);
            checkBox.setPadding(8, 8, 8, 8);

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    checkBox.setPaintFlags(checkBox.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    checkBox.setPaintFlags(checkBox.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                }
            });

            layoutIngredientsContainer.addView(checkBox);
        }
    }

    private void setupWebView() {
        if (webViewPlayer != null) {
            WebSettings settings = webViewPlayer.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);

            String defaultUserAgent = settings.getUserAgentString();
            settings.setUserAgentString(defaultUserAgent.replace("Android", "Android 10; Mobile"));

            webViewPlayer.setWebViewClient(new WebViewClient());

            customWebChromeClient = new WebChromeClient() {
                @Override
                public void onShowCustomView(View view, CustomViewCallback callback) {
                    if (customView != null) {
                        onHideCustomView();
                        return;
                    }

                    customView = view;
                    customViewCallback = callback;

                    fullscreenContainer = new FrameLayout(RecipeDetailActivity.this);
                    fullscreenContainer.setBackgroundColor(0xFF000000);
                    fullscreenContainer.addView(customView, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    ViewGroup decorView = (ViewGroup) getWindow().getDecorView();
                    decorView.addView(fullscreenContainer, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                }

                @Override
                public void onHideCustomView() {
                    if (customView == null) return;

                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

                    ViewGroup decorView = (ViewGroup) getWindow().getDecorView();
                    if (fullscreenContainer != null) {
                        decorView.removeView(fullscreenContainer);
                        fullscreenContainer = null;
                    }

                    customView = null;
                    if (customViewCallback != null) {
                        customViewCallback.onCustomViewHidden();
                    }
                }
            };

            webViewPlayer.setWebChromeClient(customWebChromeClient);
        }
    }

    private void handleVideoPlayback(RecipeEntity recipe) {
        String videoPath = recipe.getVideoPath();
        String source = recipe.getVideoSource();

        if (videoPath == null || videoPath.trim().isEmpty()) {
            if (videoContainer != null) videoContainer.setVisibility(View.GONE);
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            return;
        }

        if (videoContainer != null) videoContainer.setVisibility(View.VISIBLE);

        if (LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(source)) {
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) {
                String videoId = LinkParserUtil.extractYouTubeId(videoPath);
                if (videoId != null && videoId.matches("^[A-Za-z0-9_-]{1,20}$")) {
                    webViewPlayer.setVisibility(View.VISIBLE);
                    String htmlData = LinkParserUtil.getYouTubeEmbedHtml(videoId);
                    webViewPlayer.loadDataWithBaseURL("https://www.youtube-nocookie.com", htmlData, "text/html", "utf-8", null);
                } else {
                    webViewPlayer.setVisibility(View.GONE);
                }
            }
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(source)) {
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) {
                String cleanUrl = LinkParserUtil.extractUrl(videoPath);
                if (cleanUrl.startsWith("https://")) {
                    webViewPlayer.setVisibility(View.VISIBLE);
                    String html = LinkParserUtil.getInstagramEmbedHtml(cleanUrl);
                    webViewPlayer.loadDataWithBaseURL("https://www.instagram.com", html, "text/html", "utf-8", null);
                } else {
                    webViewPlayer.setVisibility(View.GONE);
                }
            }
        } else {
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            if (playerView != null) {
                playerView.setVisibility(View.VISIBLE);
                playbackPosition = recipe.getVideoPlaybackPosition();
                initializePlayer(videoPath);
            }
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void initializePlayer(String videoUriString) {
        if (playerView == null) return;

        if (player != null) {
            player.release();
            player = null;
        }

        try {
            Uri videoUri = Uri.parse(videoUriString);
            try {
                grantUriPermission(getPackageName(), videoUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}

            player = new ExoPlayer.Builder(this).build();
            playerView.setPlayer(player);

            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int playbackState) {
                    updateCookingMode(ThemeHelper.isCookingModeEnabled(RecipeDetailActivity.this));
                }

                @Override
                public void onPlayerError(PlaybackException error) {
                    Log.e(TAG, "ExoPlayer Error: " + error.getMessage());
                    Toast.makeText(RecipeDetailActivity.this, R.string.toast_local_video_access_error, Toast.LENGTH_SHORT).show();
                }
            });

            MediaItem mediaItem = MediaItem.fromUri(videoUri);
            player.setMediaItem(mediaItem);
            player.seekTo(playbackPosition);
            player.prepare();
            player.setPlayWhenReady(false);

        } catch (Exception e) {
            Log.e(TAG, "Error launching local video: " + e.getMessage());
            Toast.makeText(this, R.string.toast_local_video_load_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareRecipe(RecipeEntity recipe) {
        StringBuilder shareText = new StringBuilder();
        shareText.append("🍲 *").append(recipe.getName()).append("*\n");
        shareText.append("👨‍🍳 ").append(getString(R.string.label_chef_prefix, recipe.getChef())).append("\n\n");

        if (recipe.getVideoPath() != null && !recipe.getVideoPath().isEmpty()) {
            shareText.append("🎥 ").append(recipe.getVideoPath()).append("\n\n");
        }
        if (recipe.getIngredients() != null && !recipe.getIngredients().trim().isEmpty()) {
            shareText.append("🥗 *").append(getString(R.string.label_ingredients_checklist)).append(":*\n")
                    .append(recipe.getIngredients()).append("\n\n");
        }
        if (recipe.getInstructions() != null && !recipe.getInstructions().trim().isEmpty()) {
            shareText.append("📖 *").append(getString(R.string.label_instructions)).append(":*\n")
                    .append(recipe.getInstructions()).append("\n\n");
        }
        if (recipe.getSecretTip() != null && !recipe.getSecretTip().trim().isEmpty()) {
            shareText.append(getString(R.string.label_moms_secret_tip)).append(": ").append(recipe.getSecretTip()).append("\n\n");
        }
        if (recipe.getCookingNotes() != null && !recipe.getCookingNotes().trim().isEmpty()) {
            shareText.append(getString(R.string.label_additional_notes)).append(": ").append(recipe.getCookingNotes()).append("\n\n");
        }

        shareText.append(getString(R.string.share_footer));

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_recipe_chooser)));
    }

    @Override
    protected void onStop() {
        super.onStop();
        timerHandler.removeCallbacks(timerRunnable);
        if (player != null && currentRecipe != null) {
            currentRecipe.setVideoPlaybackPosition(player.getCurrentPosition());
            recipeViewModel.updateRecipe(currentRecipe);
            player.release();
            player = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (webViewPlayer != null) {
            webViewPlayer.destroy();
        }
    }
}
