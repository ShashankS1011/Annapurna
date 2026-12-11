// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Paint;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecipeDetailActivity extends BaseActivity {

    public static final String EXTRA_RECIPE_ID = "RECIPE_ID";
    private static final String TAG = "RecipeDetail";

    private static final String[] CANONICAL_DAYS = new String[]{
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };
    private static final String[] CANONICAL_MEALS = new String[]{
            "Breakfast", "Lunch", "Snacks", "Dinner"
    };

    private RecipeViewModel recipeViewModel;
    private int recipeId = -1;
    private RecipeEntity currentRecipe;
    private TextToSpeech textToSpeech;
    private boolean isTtsReady = false;
    private boolean isTtsPlayingAll = false;
    private final List<String> instructionSteps = new ArrayList<>();
    private int currentStepIndex = 0;

    // View References
    private ImageView btnBack;
    private ImageButton btnFavorite, btnShare;
    private TextView txtTitle, txtChef, txtCategory, txtDetailMeta;
    private TextView txtSecretTip, txtNotes, txtInstructions, txtNutrition, txtTtsStepIndicator, txtTtsActiveStep;
    private TextView txtVideoOverlayHint, txtMediaSourceLabel;
    private View cardSecretTip, cardNotes, cardNutrition, videoContainer, layoutTtsStepControls;
    private View layoutVideoPlayOverlay, cardMediaBar;

    // Checklist, Servings & Timer References
    private LinearLayout layoutIngredientsContainer;
    private TextView txtTimerDisplay;
    private Button btnStartTimer, btnResetTimer, btnTimer5m, btnTimer10m, btnTimer15m, btnTimerCustom;
    private Button btnEditRecipe, btnOpenExternal, btnDeleteRecipe;
    private Button btnMediaPlayToggle, btnMediaOpenApp;
    private Button btnAddToGroceryList, btnAddToMealPlan, btnSpeakInstructions, btnPrevStep, btnNextStep;
    private Button btnToggleUnits;
    private int servingCount = RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
    private int lastBaseServings = -1;
    private boolean useMetricUnits = false;
    private TextView txtServingCount;
    private Button btnDecreaseServings, btnIncreaseServings;

    private final ActivityResultLauncher<String> createMarkdownLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/markdown"), uri -> {
                if (uri != null && currentRecipe != null) {
                    writeRecipeExportToUri(uri,
                            RecipeScalerUtil.formatRecipeMarkdown(currentRecipe, servingCount, useMetricUnits));
                }
            });

    private final ActivityResultLauncher<String> createHtmlLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/html"), uri -> {
                if (uri != null && currentRecipe != null) {
                    writeRecipeExportToUri(uri,
                            RecipeScalerUtil.formatRecipeHtml(currentRecipe, servingCount, useMetricUnits));
                }
            });

    // Timer Variables (Stopwatch + Countdown using elapsedRealtime for accuracy across pauses/background)
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private long secondsElapsed = 0;
    private long countdownRemainingSeconds = 0;
    private boolean isCountdownMode = false;
    private boolean isTimerRunning = false;
    private long lastTickElapsedMs = 0L;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isTimerRunning) return;
            long now = SystemClock.elapsedRealtime();
            long deltaSec = Math.max(1L, (now - lastTickElapsedMs) / 1000L);
            lastTickElapsedMs += deltaSec * 1000L;

            if (isCountdownMode) {
                countdownRemainingSeconds = Math.max(0L, countdownRemainingSeconds - deltaSec);
                renderTimerText();
                if (countdownRemainingSeconds == 0L) {
                    onCountdownComplete();
                    return;
                }
            } else {
                secondsElapsed += deltaSec;
                renderTimerText();
            }
            timerHandler.postDelayed(this, 1000L);
        }
    };

    // Media Players
    private ImageView imgRecipeHero;
    private PlayerView playerView;
    private WebView webViewPlayer;
    private ExoPlayer player;
    private long playbackPosition = 0;
    private String loadedMediaKey = "";
    private boolean isInlineWebPlayerActive = false;
    private boolean isLocalVideoMode = false;
    private boolean isLocalVideoStarted = false;
    private String activeEmbedSource = "";
    private String activeVideoUrl = "";
    private String activeThumbUrl = "";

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
    protected void onStart() {
        super.onStart();
        if (currentRecipe != null && player == null && isLocalVideoStarted) {
            String videoPath = currentRecipe.getVideoPath();
            String source = currentRecipe.getVideoSource();
            if (videoPath != null && !videoPath.trim().isEmpty()
                    && !LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(source)
                    && !LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(source)
                    && !videoPath.startsWith("http://") && !videoPath.startsWith("https://")) {
                initializePlayer(videoPath, false);
            }
        }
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

        if (isTimerRunning) {
            timerHandler.removeCallbacks(timerRunnable);
            timerHandler.post(timerRunnable);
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
        btnTimer5m = findViewById(R.id.btnTimer5m);
        btnTimer10m = findViewById(R.id.btnTimer10m);
        btnTimer15m = findViewById(R.id.btnTimer15m);
        btnTimerCustom = findViewById(R.id.btnTimerCustom);

        txtServingCount = findViewById(R.id.txtServingCount);
        btnDecreaseServings = findViewById(R.id.btnDecreaseServings);
        btnIncreaseServings = findViewById(R.id.btnIncreaseServings);
        btnToggleUnits = findViewById(R.id.btnToggleUnits);

        btnEditRecipe = findViewById(R.id.btnEditRecipe);
        btnOpenExternal = findViewById(R.id.btnOpenExternal);
        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);
        btnAddToGroceryList = findViewById(R.id.btnAddToGroceryList);
        btnAddToMealPlan = findViewById(R.id.btnAddToMealPlan);
        btnSpeakInstructions = findViewById(R.id.btnSpeakInstructions);
        layoutTtsStepControls = findViewById(R.id.layoutTtsStepControls);
        btnPrevStep = findViewById(R.id.btnPrevStep);
        btnNextStep = findViewById(R.id.btnNextStep);
        txtTtsStepIndicator = findViewById(R.id.txtTtsStepIndicator);
        txtTtsActiveStep = findViewById(R.id.txtTtsActiveStep);

        imgRecipeHero = findViewById(R.id.imgRecipeHero);
        layoutVideoPlayOverlay = findViewById(R.id.layoutVideoPlayOverlay);
        txtVideoOverlayHint = findViewById(R.id.txtVideoOverlayHint);
        cardMediaBar = findViewById(R.id.cardMediaBar);
        txtMediaSourceLabel = findViewById(R.id.txtMediaSourceLabel);
        btnMediaPlayToggle = findViewById(R.id.btnMediaPlayToggle);
        btnMediaOpenApp = findViewById(R.id.btnMediaOpenApp);
        playerView = findViewById(R.id.playerView);
        webViewPlayer = findViewById(R.id.webViewPlayer);

        updateServingDisplay();
        setupWebView();
        initTextToSpeech();
        setupListeners();
    }

    private int getBaseServings() {
        return currentRecipe != null ? currentRecipe.getServings() : RecipeScalerUtil.DEFAULT_BASE_SERVINGS;
    }

    private void updateServingDisplay() {
        if (txtServingCount != null) {
            txtServingCount.setText(getResources().getQuantityString(
                    R.plurals.servings_count_plurals, servingCount, servingCount));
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

        if (btnToggleUnits != null) {
            btnToggleUnits.setOnClickListener(v -> {
                useMetricUnits = !useMetricUnits;
                btnToggleUnits.setText(useMetricUnits
                        ? R.string.unit_toggle_metric
                        : R.string.unit_toggle_original);
                if (currentRecipe != null) {
                    populateIngredientsChecklist(currentRecipe.getIngredients());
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
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnResetTimer.setOnClickListener(v -> resetTimer());

        if (btnTimer5m != null) btnTimer5m.setOnClickListener(v -> startCountdownMinutes(5));
        if (btnTimer10m != null) btnTimer10m.setOnClickListener(v -> startCountdownMinutes(10));
        if (btnTimer15m != null) btnTimer15m.setOnClickListener(v -> startCountdownMinutes(15));
        if (btnTimerCustom != null) btnTimerCustom.setOnClickListener(v -> showCustomTimerDialog());

        btnEditRecipe.setOnClickListener(v -> {
            if (currentRecipe != null) {
                Intent intent = new Intent(this, AddRecipeActivity.class);
                intent.putExtra(EXTRA_RECIPE_ID, currentRecipe.getId());
                startActivity(intent);
            }
        });

        btnOpenExternal.setOnClickListener(v -> openExternalVideoLink());
        if (btnMediaOpenApp != null) {
            btnMediaOpenApp.setOnClickListener(v -> openExternalVideoLink());
        }
        if (layoutVideoPlayOverlay != null) {
            layoutVideoPlayOverlay.setOnClickListener(v -> {
                if (!isInlineWebPlayerActive) {
                    toggleInlineWebPlayer();
                }
            });
        }
        if (btnMediaPlayToggle != null) {
            btnMediaPlayToggle.setOnClickListener(v -> toggleInlineWebPlayer());
        }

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
        if (btnPrevStep != null) {
            btnPrevStep.setOnClickListener(v -> speakStepAt(currentStepIndex - 1));
        }
        if (btnNextStep != null) {
            btnNextStep.setOnClickListener(v -> speakStepAt(currentStepIndex + 1));
        }
    }

    private void startTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        lastTickElapsedMs = SystemClock.elapsedRealtime();
        isTimerRunning = true;
        btnStartTimer.setText(R.string.action_pause);
        timerHandler.postDelayed(timerRunnable, 1000L);
    }

    private void pauseTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        isTimerRunning = false;
        btnStartTimer.setText(R.string.action_start);
    }

    private void resetTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        secondsElapsed = 0;
        countdownRemainingSeconds = 0;
        isCountdownMode = false;
        isTimerRunning = false;
        txtTimerDisplay.setText(R.string.timer_initial);
        btnStartTimer.setText(R.string.action_start);
    }

    private void startCountdownMinutes(int minutes) {
        if (minutes <= 0) return;
        isCountdownMode = true;
        countdownRemainingSeconds = minutes * 60L;
        renderTimerText();
        startTimer();
    }

    private void showCustomTimerDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(R.string.hint_minutes);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(this);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_custom_timer_title)
                .setView(container)
                .setPositiveButton(R.string.action_set, (d, w) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    try {
                        int mins = Integer.parseInt(raw);
                        if (mins > 0 && mins <= 600) {
                            startCountdownMinutes(mins);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void renderTimerText() {
        if (txtTimerDisplay == null) return;
        if (isCountdownMode) {
            long mins = countdownRemainingSeconds / 60L;
            long secs = countdownRemainingSeconds % 60L;
            txtTimerDisplay.setText(getString(R.string.timer_countdown_format, mins, secs));
        } else {
            long mins = secondsElapsed / 60L;
            long secs = secondsElapsed % 60L;
            txtTimerDisplay.setText(getString(R.string.timer_running_format, mins, secs));
        }
    }

    private void onCountdownComplete() {
        isTimerRunning = false;
        isCountdownMode = false;
        btnStartTimer.setText(R.string.action_start);
        txtTimerDisplay.setText(R.string.timer_initial);

        try {
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 85);
            tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800);
            timerHandler.postDelayed(tg::release, 900L);
        } catch (Exception ignored) {
        }

        if (!isFinishing() && !isDestroyed()) {
            String recipeName = currentRecipe != null ? currentRecipe.getName() : getString(R.string.app_name);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.timer_finished_title)
                    .setMessage(getString(R.string.timer_finished_toast, recipeName))
                    .setPositiveButton(R.string.action_ok, null)
                    .show();
        }
    }

    private void initTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
                int langResult = textToSpeech.setLanguage(Locale.getDefault());
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    langResult = textToSpeech.setLanguage(Locale.ENGLISH);
                }
                isTtsReady = langResult != TextToSpeech.LANG_MISSING_DATA && langResult != TextToSpeech.LANG_NOT_SUPPORTED;
                textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) {}

                    @Override
                    public void onDone(String utteranceId) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (isTtsPlayingAll && currentStepIndex + 1 < instructionSteps.size()) {
                                speakStepAt(currentStepIndex + 1);
                            } else {
                                isTtsPlayingAll = false;
                                if (btnSpeakInstructions != null) {
                                    btnSpeakInstructions.setText(R.string.action_read_aloud);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(String utteranceId) {
                        runOnUiThread(() -> {
                            isTtsPlayingAll = false;
                            if (btnSpeakInstructions != null) {
                                btnSpeakInstructions.setText(R.string.action_read_aloud);
                            }
                        });
                    }
                });
            }
        });
    }

    private void refreshInstructionSteps(RecipeEntity recipe) {
        instructionSteps.clear();
        instructionSteps.addAll(RecipeScalerUtil.parseInstructionSteps(
                recipe.getInstructions(), recipe.getCookingNotes()));
        if (currentStepIndex >= instructionSteps.size()) {
            currentStepIndex = 0;
        }
        if (layoutTtsStepControls != null) {
            layoutTtsStepControls.setVisibility(instructionSteps.size() > 1 ? View.VISIBLE : View.GONE);
        }
        updateStepIndicator();
    }

    private void updateStepIndicator() {
        if (!instructionSteps.isEmpty()) {
            if (txtTtsStepIndicator != null) {
                txtTtsStepIndicator.setText(getString(R.string.tts_step_indicator, currentStepIndex + 1, instructionSteps.size()));
            }
            if (txtTtsActiveStep != null) {
                txtTtsActiveStep.setText(instructionSteps.get(currentStepIndex));
            }
        }
    }

    private void speakStepAt(int index) {
        if (instructionSteps.isEmpty() || textToSpeech == null || !isTtsReady) {
            Toast.makeText(this,
                    instructionSteps.isEmpty() ? R.string.toast_no_instructions_tts : R.string.toast_tts_not_ready,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        currentStepIndex = Math.max(0, Math.min(index, instructionSteps.size() - 1));
        updateStepIndicator();
        String stepText = instructionSteps.get(currentStepIndex);
        textToSpeech.speak(stepText, TextToSpeech.QUEUE_FLUSH, null, "RecipeStep_" + currentStepIndex);
        if (btnSpeakInstructions != null) {
            btnSpeakInstructions.setText(R.string.action_stop_reading);
        }
    }

    private void toggleSpeakInstructions() {
        if (textToSpeech == null || !isTtsReady) {
            Toast.makeText(this, R.string.toast_tts_not_ready, Toast.LENGTH_SHORT).show();
            return;
        }
        if (textToSpeech.isSpeaking() || isTtsPlayingAll) {
            isTtsPlayingAll = false;
            textToSpeech.stop();
            if (btnSpeakInstructions != null) btnSpeakInstructions.setText(R.string.action_read_aloud);
        } else if (!instructionSteps.isEmpty()) {
            isTtsPlayingAll = true;
            speakStepAt(currentStepIndex);
        } else {
            Toast.makeText(this, R.string.toast_no_instructions_tts, Toast.LENGTH_SHORT).show();
        }
    }

    private void addIngredientsToGroceryList() {
        if (currentRecipe == null || currentRecipe.getIngredients() == null || currentRecipe.getIngredients().trim().isEmpty()) {
            Toast.makeText(this, R.string.toast_no_ingredients_to_add, Toast.LENGTH_SHORT).show();
            return;
        }

        String raw = currentRecipe.getIngredients();
        List<String> parsedLines = RecipeScalerUtil.parseIngredientLines(raw);
        List<String> candidateNames = new ArrayList<>();
        int baseServings = getBaseServings();

        for (String clean : parsedLines) {
            candidateNames.add(RecipeScalerUtil.scaleAndConvertIngredientLine(
                    clean, baseServings, servingCount, useMetricUnits));
        }

        if (candidateNames.isEmpty()) {
            Toast.makeText(this, R.string.toast_no_valid_ingredients, Toast.LENGTH_SHORT).show();
            return;
        }

        final String recipeName = currentRecipe.getName();
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            AppDatabase database = AppDatabase.getInstance(getApplicationContext());
            Set<String> existingKeys = new HashSet<>();
            for (GroceryItemEntity g : database.groceryDao().getAllGroceryItemsList()) {
                if (!g.isPurchased() && g.getName() != null) {
                    existingKeys.add(g.getName().trim().toLowerCase(Locale.ROOT));
                }
            }

            List<GroceryItemEntity> itemsToAdd = new ArrayList<>();
            int skipped = 0;
            for (String candidate : candidateNames) {
                if (existingKeys.add(candidate.trim().toLowerCase(Locale.ROOT))) {
                    itemsToAdd.add(new GroceryItemEntity(candidate, recipeName));
                } else {
                    skipped++;
                }
            }

            if (!itemsToAdd.isEmpty()) {
                database.groceryDao().insertGroceryItems(itemsToAdd);
            }

            final int added = itemsToAdd.size();
            final int dupSkipped = skipped;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    if (dupSkipped > 0) {
                        String msg = getResources().getQuantityString(
                                R.plurals.toast_grocery_skipped_duplicates_plurals, added, added, dupSkipped);
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    } else {
                        String msg = getResources().getQuantityString(
                                R.plurals.toast_added_ingredients_grocery_plurals, added, added, recipeName);
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }

    private void showAddToMealPlanDialog() {
        if (currentRecipe == null) return;

        String[] localizedDays = new String[]{
                getString(R.string.day_monday), getString(R.string.day_tuesday),
                getString(R.string.day_wednesday), getString(R.string.day_thursday),
                getString(R.string.day_friday), getString(R.string.day_saturday),
                getString(R.string.day_sunday)
        };
        String[] localizedMeals = new String[]{
                getString(R.string.meal_breakfast), getString(R.string.meal_lunch),
                getString(R.string.meal_snacks), getString(R.string.meal_dinner)
        };

        final int[] selectedDayIdx = {0};
        final int[] selectedMealIdx = {0};

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_select_day_title)
                .setSingleChoiceItems(localizedDays, 0, (dialog, which) -> selectedDayIdx[0] = which)
                .setPositiveButton(R.string.action_next, (dialog, which) -> {
                    String canonicalDay = CANONICAL_DAYS[selectedDayIdx[0]];
                    String displayDay = localizedDays[selectedDayIdx[0]];
                    new AlertDialog.Builder(this)
                            .setTitle(getString(R.string.dialog_select_meal_type_title, displayDay))
                            .setSingleChoiceItems(localizedMeals, 0, (d2, w2) -> selectedMealIdx[0] = w2)
                            .setPositiveButton(R.string.action_save, (d2, w2) -> {
                                String canonicalMeal = CANONICAL_MEALS[selectedMealIdx[0]];
                                String displayMeal = localizedMeals[selectedMealIdx[0]];
                                saveMealPlan(canonicalDay, canonicalMeal, displayDay, displayMeal);
                            })
                            .setNegativeButton(R.string.action_cancel, null)
                            .show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void saveMealPlan(String day, String mealType, String displayDay, String displayMeal) {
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
                    Toast.makeText(this, getString(R.string.toast_meal_planned, rName, displayDay, displayMeal), Toast.LENGTH_LONG).show();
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
                if (recipe.getServings() != lastBaseServings) {
                    lastBaseServings = recipe.getServings();
                    servingCount = recipe.getServings();
                }
                populateRecipeDetails(recipe);
            }
        });
    }

    private void populateRecipeDetails(RecipeEntity recipe) {
        if (txtTitle != null) txtTitle.setText(recipe.getName());
        if (txtChef != null) txtChef.setText(getString(R.string.label_chef_prefix, recipe.getChef()));
        if (txtCategory != null) txtCategory.setText(RecipeAdapter.localizeCategory(this, recipe.getCategory()));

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
                meta.append(RecipeAdapter.localizeDifficulty(this, recipe.getDifficulty()));
            }
            if (recipe.getOccasion() != null && !recipe.getOccasion().trim().isEmpty()) {
                if (meta.length() > 0) meta.append("  •  ");
                meta.append(getString(R.string.meta_occasion, recipe.getOccasion().trim()));
            }
            if (meta.length() > 0) meta.append("  •  ");
            meta.append(getString(R.string.meta_servings, recipe.getServings()));

            txtDetailMeta.setText(meta.toString());
            txtDetailMeta.setVisibility(View.VISIBLE);
        }

        if (btnFavorite != null) {
            if (recipe.isFavorite()) {
                btnFavorite.setImageResource(R.drawable.ic_star_filled);
                btnFavorite.clearColorFilter();
            } else {
                btnFavorite.setImageResource(R.drawable.ic_star_outline);
                btnFavorite.setColorFilter(android.graphics.Color.WHITE);
            }
        }

        if (recipe.getSecretTip() != null && !recipe.getSecretTip().trim().isEmpty()) {
            if (cardSecretTip != null) cardSecretTip.setVisibility(View.VISIBLE);
            if (txtSecretTip != null) txtSecretTip.setText(recipe.getSecretTip());
        } else if (cardSecretTip != null) {
            cardSecretTip.setVisibility(View.GONE);
        }

        updateServingDisplay();

        if (recipe.getCookingNotes() != null && !recipe.getCookingNotes().trim().isEmpty()) {
            if (cardNotes != null) cardNotes.setVisibility(View.VISIBLE);
            if (txtNotes != null) txtNotes.setText(recipe.getCookingNotes());
        } else if (cardNotes != null) {
            cardNotes.setVisibility(View.GONE);
        }

        if (txtInstructions != null) {
            if (recipe.getInstructions() != null && !recipe.getInstructions().trim().isEmpty()) {
                txtInstructions.setText(recipe.getInstructions());
            } else {
                txtInstructions.setText(R.string.empty_instructions_placeholder);
            }
        }
        refreshInstructionSteps(recipe);

        if (btnOpenExternal != null) {
            String vp = LinkParserUtil.normalizeWebUrl(recipe.getVideoPath());
            boolean isWebUrl = vp.startsWith("http://") || vp.startsWith("https://");
            btnOpenExternal.setVisibility(isWebUrl ? View.VISIBLE : View.GONE);
            if (isWebUrl) {
                String src = LinkParserUtil.detectSource(vp);
                if (LinkParserUtil.SOURCE_YOUTUBE.equals(src)) {
                    btnOpenExternal.setText(R.string.action_open_in_youtube);
                } else if (LinkParserUtil.SOURCE_INSTAGRAM.equals(src)) {
                    btnOpenExternal.setText(R.string.action_open_in_instagram);
                } else {
                    btnOpenExternal.setText(R.string.action_open_link);
                }
            }
        }

        handleVideoPlayback(recipe);
    }

    private void populateNutrition(RecipeEntity recipe) {
        int baseServings = recipe.getServings();
        StringBuilder nutStr = new StringBuilder();
        if (recipe.getCalories() != null && !recipe.getCalories().trim().isEmpty()) {
            String cal = RecipeScalerUtil.scaleNutritionValue(recipe.getCalories(), baseServings, servingCount);
            nutStr.append(getString(R.string.nut_calories_format, cal)).append("   ");
        }
        if (recipe.getProtein() != null && !recipe.getProtein().trim().isEmpty()) {
            String prot = RecipeScalerUtil.scaleNutritionValue(recipe.getProtein(), baseServings, servingCount);
            nutStr.append(getString(R.string.nut_protein_format, prot)).append("   ");
        }
        if (recipe.getCarbs() != null && !recipe.getCarbs().trim().isEmpty()) {
            String carbs = RecipeScalerUtil.scaleNutritionValue(recipe.getCarbs(), baseServings, servingCount);
            nutStr.append(getString(R.string.nut_carbs_format, carbs)).append("   ");
        }
        if (recipe.getFats() != null && !recipe.getFats().trim().isEmpty()) {
            String fats = RecipeScalerUtil.scaleNutritionValue(recipe.getFats(), baseServings, servingCount);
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

        int baseServings = getBaseServings();
        List<String> items = RecipeScalerUtil.parseIngredientLines(rawIngredients);
        for (String trimmed : items) {
            String scaledText = RecipeScalerUtil.scaleAndConvertIngredientLine(
                    trimmed, baseServings, servingCount, useMetricUnits);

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

    // JavaScript is required exclusively for embedded YouTube/Instagram players restricted by LinkParserUtil.isAllowedEmbedUri.
    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        if (webViewPlayer != null) {
            WebSettings settings = webViewPlayer.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setSupportMultipleWindows(false);

            webViewPlayer.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    Uri uri = request != null ? request.getUrl() : null;
                    if (uri == null) return true;
                    if (LinkParserUtil.isAllowedEmbedUri(uri.toString())) {
                        return false;
                    }
                    if (!request.isForMainFrame()) {
                        return true;
                    }
                    String scheme = uri.getScheme();
                    if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, uri));
                        } catch (Exception ignored) {
                        }
                    }
                    return true;
                }
            });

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

    private void openExternalVideoLink() {
        if (currentRecipe == null) {
            Toast.makeText(this, R.string.toast_no_valid_link, Toast.LENGTH_SHORT).show();
            return;
        }
        String normalized = LinkParserUtil.normalizeWebUrl(currentRecipe.getVideoPath());
        if (normalized.isEmpty()) {
            Toast.makeText(this, R.string.toast_no_valid_link, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent;
            Uri parsed = Uri.parse(normalized);
            if ("file".equalsIgnoreCase(parsed.getScheme()) && parsed.getPath() != null) {
                File videoFile = new File(parsed.getPath());
                if (!videoFile.exists()) {
                    Toast.makeText(this, R.string.toast_local_video_access_error, Toast.LENGTH_SHORT).show();
                    return;
                }
                Uri shareUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", videoFile);
                intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(shareUri, "video/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else if ("content".equalsIgnoreCase(parsed.getScheme())) {
                intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(parsed, "video/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                intent = new Intent(Intent.ACTION_VIEW, parsed);
            }
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.toast_no_valid_link, Toast.LENGTH_SHORT).show();
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void toggleInlineWebPlayer() {
        if (activeVideoUrl.isEmpty()) return;

        if (isLocalVideoMode) {
            if (!isLocalVideoStarted) {
                isLocalVideoStarted = true;
                if (imgRecipeHero != null) imgRecipeHero.setVisibility(View.GONE);
                if (layoutVideoPlayOverlay != null) layoutVideoPlayOverlay.setVisibility(View.GONE);
                if (playerView != null) playerView.setVisibility(View.VISIBLE);
                if (player == null) {
                    initializePlayer(activeVideoUrl, true);
                } else {
                    player.setPlayWhenReady(true);
                    player.play();
                }
                if (playerView != null) {
                    playerView.showController();
                }
                if (btnMediaPlayToggle != null) {
                    btnMediaPlayToggle.setText(R.string.action_pause_video);
                }
            } else if (player != null) {
                if (player.isPlaying()) {
                    player.pause();
                    if (btnMediaPlayToggle != null) {
                        btnMediaPlayToggle.setText(R.string.action_play_here);
                    }
                } else {
                    player.play();
                    if (playerView != null) {
                        playerView.showController();
                    }
                    if (btnMediaPlayToggle != null) {
                        btnMediaPlayToggle.setText(R.string.action_pause_video);
                    }
                }
            }
            return;
        }

        if (webViewPlayer == null) return;

        if (isInlineWebPlayerActive) {
            isInlineWebPlayerActive = false;
            webViewPlayer.loadUrl("about:blank");
            webViewPlayer.setVisibility(View.GONE);
            showCoverOverlayForSocialVideo();
            if (btnMediaPlayToggle != null) {
                btnMediaPlayToggle.setText(R.string.action_play_here);
            }
            return;
        }

        if (LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(activeEmbedSource)) {
            String videoId = LinkParserUtil.extractYouTubeId(activeVideoUrl);
            if (videoId != null) {
                isInlineWebPlayerActive = true;
                if (imgRecipeHero != null) imgRecipeHero.setVisibility(View.GONE);
                if (layoutVideoPlayOverlay != null) layoutVideoPlayOverlay.setVisibility(View.GONE);
                webViewPlayer.setVisibility(View.VISIBLE);
                String htmlData = LinkParserUtil.getYouTubeEmbedHtml(videoId);
                webViewPlayer.loadDataWithBaseURL(LinkParserUtil.EMBED_APP_ORIGIN, htmlData, "text/html", "utf-8", null);
                if (btnMediaPlayToggle != null) {
                    btnMediaPlayToggle.setText(R.string.action_show_cover);
                }
            } else {
                openExternalVideoLink();
            }
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(activeEmbedSource)) {
            String cleanUrl = LinkParserUtil.buildCleanInstagramPostUrl(activeVideoUrl);
            if (cleanUrl.startsWith("https://")) {
                isInlineWebPlayerActive = true;
                if (imgRecipeHero != null) imgRecipeHero.setVisibility(View.GONE);
                if (layoutVideoPlayOverlay != null) layoutVideoPlayOverlay.setVisibility(View.GONE);
                webViewPlayer.setVisibility(View.VISIBLE);
                String html = LinkParserUtil.getInstagramEmbedHtml(cleanUrl);
                webViewPlayer.loadDataWithBaseURL("https://www.instagram.com", html, "text/html", "utf-8", null);
                if (btnMediaPlayToggle != null) {
                    btnMediaPlayToggle.setText(R.string.action_show_cover);
                }
            } else {
                openExternalVideoLink();
            }
        }
    }

    private void showCoverOverlayForSocialVideo() {
        if (videoContainer != null) videoContainer.setVisibility(View.VISIBLE);
        if (imgRecipeHero != null) {
            String previewSource = isLocalVideoMode ? activeVideoUrl : activeThumbUrl;
            if (previewSource != null && !previewSource.isEmpty()) {
                imgRecipeHero.setVisibility(View.VISIBLE);
                if (isLocalVideoMode) {
                    Glide.with(this).load(Uri.parse(previewSource)).into(imgRecipeHero);
                } else {
                    Glide.with(this).load(previewSource).into(imgRecipeHero);
                }
            } else {
                imgRecipeHero.setVisibility(View.GONE);
            }
        }
        if (layoutVideoPlayOverlay != null) {
            layoutVideoPlayOverlay.setVisibility(View.VISIBLE);
        }
        if (txtVideoOverlayHint != null) {
            if (isLocalVideoMode) {
                txtVideoOverlayHint.setText(R.string.hint_tap_to_play_local);
            } else if (LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(activeEmbedSource)) {
                txtVideoOverlayHint.setText(R.string.hint_tap_to_play_instagram);
            } else {
                txtVideoOverlayHint.setText(R.string.hint_tap_to_play_youtube);
            }
        }
    }

    private void handleVideoPlayback(RecipeEntity recipe) {
        String rawVideoPath = recipe.getVideoPath() != null ? recipe.getVideoPath().trim() : "";
        String videoPath = LinkParserUtil.normalizeWebUrl(rawVideoPath);
        String source = recipe.getVideoSource() != null ? recipe.getVideoSource().trim() : "";
        if ((source.isEmpty() || LinkParserUtil.SOURCE_LOCAL.equalsIgnoreCase(source))
                && (videoPath.startsWith("http://") || videoPath.startsWith("https://"))) {
            source = LinkParserUtil.detectSource(videoPath);
        }
        String thumbUrl = recipe.getThumbnailUrl() != null ? recipe.getThumbnailUrl().trim() : "";
        if (thumbUrl.isEmpty() && LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(source)) {
            String derivedThumb = LinkParserUtil.getYouTubeThumbnailUrl(LinkParserUtil.extractYouTubeId(videoPath));
            if (derivedThumb != null) {
                thumbUrl = derivedThumb;
            }
        }

        String mediaKey = videoPath + "|" + source + "|" + thumbUrl;
        if (mediaKey.equals(loadedMediaKey)) {
            return;
        }
        loadedMediaKey = mediaKey;
        isInlineWebPlayerActive = false;
        isLocalVideoMode = false;
        isLocalVideoStarted = false;
        activeEmbedSource = source;
        activeVideoUrl = videoPath;
        activeThumbUrl = thumbUrl;

        if (videoPath.isEmpty()) {
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            if (layoutVideoPlayOverlay != null) layoutVideoPlayOverlay.setVisibility(View.GONE);
            if (cardMediaBar != null) cardMediaBar.setVisibility(View.GONE);
            showHeroThumbnailOrHide(thumbUrl);
            return;
        }

        if (LinkParserUtil.SOURCE_YOUTUBE.equalsIgnoreCase(source)) {
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            showCoverOverlayForSocialVideo();

            String videoId = LinkParserUtil.extractYouTubeId(videoPath);
            if (cardMediaBar != null) cardMediaBar.setVisibility(View.VISIBLE);
            if (txtMediaSourceLabel != null) txtMediaSourceLabel.setText(R.string.media_badge_youtube);
            if (btnMediaPlayToggle != null) {
                btnMediaPlayToggle.setText(R.string.action_play_here);
                btnMediaPlayToggle.setVisibility(videoId != null ? View.VISIBLE : View.GONE);
            }
            if (btnMediaOpenApp != null) {
                btnMediaOpenApp.setText(R.string.action_open_in_youtube);
                btnMediaOpenApp.setVisibility(View.VISIBLE);
            }
        } else if (LinkParserUtil.SOURCE_INSTAGRAM.equalsIgnoreCase(source)) {
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            showCoverOverlayForSocialVideo();

            if (cardMediaBar != null) cardMediaBar.setVisibility(View.VISIBLE);
            if (txtMediaSourceLabel != null) txtMediaSourceLabel.setText(R.string.media_badge_instagram);
            if (btnMediaPlayToggle != null) {
                btnMediaPlayToggle.setText(R.string.action_play_here);
                btnMediaPlayToggle.setVisibility(videoPath.startsWith("https://") ? View.VISIBLE : View.GONE);
            }
            if (btnMediaOpenApp != null) {
                btnMediaOpenApp.setText(R.string.action_open_in_instagram);
                btnMediaOpenApp.setVisibility(View.VISIBLE);
            }
        } else if (videoPath.startsWith("http://") || videoPath.startsWith("https://")) {
            // External web recipe page link
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            if (layoutVideoPlayOverlay != null) layoutVideoPlayOverlay.setVisibility(View.GONE);
            showHeroThumbnailOrHide(thumbUrl);

            if (cardMediaBar != null) cardMediaBar.setVisibility(View.VISIBLE);
            if (txtMediaSourceLabel != null) txtMediaSourceLabel.setText(R.string.media_badge_web);
            if (btnMediaPlayToggle != null) btnMediaPlayToggle.setVisibility(View.GONE);
            if (btnMediaOpenApp != null) {
                btnMediaOpenApp.setText(R.string.action_open_link);
                btnMediaOpenApp.setVisibility(View.VISIBLE);
            }
        } else {
            isLocalVideoMode = true;
            playbackPosition = recipe.getVideoPlaybackPosition();
            if (playerView != null) playerView.setVisibility(View.GONE);
            if (webViewPlayer != null) webViewPlayer.setVisibility(View.GONE);
            showCoverOverlayForSocialVideo();

            if (cardMediaBar != null) cardMediaBar.setVisibility(View.VISIBLE);
            if (txtMediaSourceLabel != null) txtMediaSourceLabel.setText(R.string.media_badge_local);
            if (btnMediaPlayToggle != null) {
                btnMediaPlayToggle.setText(R.string.action_play_here);
                btnMediaPlayToggle.setVisibility(View.VISIBLE);
            }
            if (btnMediaOpenApp != null) {
                btnMediaOpenApp.setText(R.string.action_open_player);
                btnMediaOpenApp.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showHeroThumbnailOrHide(String thumbUrl) {
        if (imgRecipeHero != null && thumbUrl != null && !thumbUrl.isEmpty()) {
            if (videoContainer != null) videoContainer.setVisibility(View.VISIBLE);
            imgRecipeHero.setVisibility(View.VISIBLE);
            Glide.with(this).load(thumbUrl).into(imgRecipeHero);
        } else {
            if (imgRecipeHero != null) imgRecipeHero.setVisibility(View.GONE);
            if (videoContainer != null) videoContainer.setVisibility(View.GONE);
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void initializePlayer(String videoUriString, boolean autoPlay) {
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
                public void onIsPlayingChanged(boolean isPlaying) {
                    if (isLocalVideoMode && btnMediaPlayToggle != null) {
                        btnMediaPlayToggle.setText(isPlaying ? R.string.action_pause_video : R.string.action_play_here);
                    }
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
            player.setPlayWhenReady(autoPlay);
            if (isLocalVideoMode && btnMediaPlayToggle != null) {
                btnMediaPlayToggle.setText(autoPlay ? R.string.action_pause_video : R.string.action_play_here);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error launching local video: " + e.getMessage());
            Toast.makeText(this, R.string.toast_local_video_load_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareRecipe(RecipeEntity recipe) {
        String[] options = new String[]{
                getString(R.string.option_share_plain_text),
                getString(R.string.option_share_markdown),
                getString(R.string.option_export_markdown),
                getString(R.string.option_export_html)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_share_export_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        sharePlainTextRecipe(recipe);
                    } else if (which == 1) {
                        String md = RecipeScalerUtil.formatRecipeMarkdown(recipe, servingCount, useMetricUnits);
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, recipe.getName());
                        shareIntent.putExtra(Intent.EXTRA_TEXT, md);
                        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_recipe_chooser)));
                    } else if (which == 2) {
                        createMarkdownLauncher.launch(
                                RecipeScalerUtil.suggestSafeExportFilename(recipe.getName(), "md"));
                    } else if (which == 3) {
                        createHtmlLauncher.launch(
                                RecipeScalerUtil.suggestSafeExportFilename(recipe.getName(), "html"));
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void sharePlainTextRecipe(RecipeEntity recipe) {
        int baseServings = getBaseServings();
        StringBuilder shareText = new StringBuilder();
        shareText.append("*").append(recipe.getName()).append("*\n");
        shareText.append(getString(R.string.label_chef_prefix, recipe.getChef())).append("\n\n");

        if (recipe.getVideoPath() != null && !recipe.getVideoPath().isEmpty()) {
            shareText.append("Video / Link: ").append(recipe.getVideoPath()).append("\n\n");
        }
        List<String> scaledIngredients = RecipeScalerUtil.parseIngredientLines(recipe.getIngredients());
        if (!scaledIngredients.isEmpty()) {
            shareText.append("*").append(getString(R.string.label_ingredients_checklist)).append(":*\n");
            for (String item : scaledIngredients) {
                shareText.append("- ")
                        .append(RecipeScalerUtil.scaleAndConvertIngredientLine(item, baseServings, servingCount, useMetricUnits))
                        .append("\n");
            }
            shareText.append("\n");
        }
        if (recipe.getInstructions() != null && !recipe.getInstructions().trim().isEmpty()) {
            shareText.append("*").append(getString(R.string.label_instructions)).append(":*\n")
                    .append(recipe.getInstructions()).append("\n\n");
        }
        if (recipe.getOccasion() != null && !recipe.getOccasion().trim().isEmpty()) {
            shareText.append(getString(R.string.meta_occasion, recipe.getOccasion().trim())).append("\n\n");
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

    private void writeRecipeExportToUri(Uri uri, String content) {
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            boolean success = false;
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(content.getBytes(StandardCharsets.UTF_8));
                    success = true;
                }
            } catch (Exception e) {
                Log.e(TAG, "Error exporting recipe: " + e.getMessage());
            }
            final boolean ok = success;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            ok ? R.string.toast_recipe_exported : R.string.toast_recipe_export_failed,
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            long newPos = player.getCurrentPosition();
            playbackPosition = newPos;
            if (currentRecipe != null && Math.abs(newPos - currentRecipe.getVideoPlaybackPosition()) > 1000L) {
                currentRecipe.setVideoPlaybackPosition(newPos);
                recipeViewModel.updateRecipe(currentRecipe);
            }
            player.release();
            player = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        loadedMediaKey = "";
        timerHandler.removeCallbacks(timerRunnable);
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (webViewPlayer != null) {
            ViewParent parent = webViewPlayer.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(webViewPlayer);
            }
            webViewPlayer.loadUrl("about:blank");
            webViewPlayer.destroy();
        }
    }
}
