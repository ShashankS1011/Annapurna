// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.KeyEvent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.annapurna.databinding.ActivityMainBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends BaseActivity {

    // Sort modes and category keys live in RecipeFilterHelper.
    private static final int SORT_NEWEST = RecipeFilterHelper.SORT_NEWEST;
    private static final int SORT_AZ = RecipeFilterHelper.SORT_AZ;
    private static final int SORT_QUICKEST = RecipeFilterHelper.SORT_QUICKEST;
    private static final int SORT_FAVORITES = RecipeFilterHelper.SORT_FAVORITES;
    private static final int SORT_MOST_COOKED = RecipeFilterHelper.SORT_MOST_COOKED;
    // Shortcut ids declared in AnnapurnaApp; reportShortcutUsed needs the same values.
    private static final String SHORTCUT_ADD_RECIPE = "add_recipe";
    private static final String SHORTCUT_GROCERY_LIST = "grocery_list";

    private ActivityMainBinding binding;
    private RecipeViewModel recipeViewModel;
    private RecipeAdapter recipeAdapter;
    private List<RecipeEntity> fullRecipeList = new ArrayList<>();
    private final List<RecipeEntity> filteredRecipeList = new ArrayList<>();
    private final Random randomPicker = new Random();
    private static final String STATE_SELECTED_CATEGORY = "selected_category";
    private static final String STATE_SEARCH_QUERY = "search_query";
    private static final String STATE_SELECTED_RECIPE_ID = "selected_recipe_id";

    private String selectedCategory = RecipeFilterHelper.CATEGORY_ALL;
    private int selectedLabelId = 0;
    private List<RecipeLabelEntity> allLabels = new ArrayList<>();
    private List<RecipeLabelCrossRef> labelCrossRefs = new ArrayList<>();
    private final java.util.Set<Integer> readyFromPantryIds = new java.util.HashSet<>();
    private boolean pantryAlmostReadyMode = false;
    private int currentSortMode = SORT_NEWEST;
    private int selectedRecipeId = -1;
    private boolean twoPane;
    private boolean checkedCookingSession;
    private boolean suppressCategoryAnnouncement;
    private boolean suppressFilterUpdates;

    private final ActivityResultLauncher<Intent> recipeDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RecipeDetailActivity.RESULT_RECIPE_DELETED && result.getData() != null) {
                    int deletedId = result.getData().getIntExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, -1);
                    handleRecipeDeletedWithUndo(deletedId);
                }
            });

    @Override
    protected void onBeforeCreate() {
        SplashScreen.installSplashScreen(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getResources().getConfiguration().keyboard == Configuration.KEYBOARD_QWERTY) {
            binding.etSearch.setHint(R.string.search_recipes_shortcut);
        }
        handleShortcutIntent(getIntent());
        registerDynamicTonightDinnerShortcut();
        if (savedInstanceState == null) {
            checkBackupReminderOnLaunch();
        }

        currentSortMode = ThemeHelper.getSavedSortMode(this);

        // Restore browsing state across a fold/unfold or rotation resize.
        // Search text is restored before its TextWatcher is registered below,
        // and the category chip before its checked-state listener.
        if (savedInstanceState != null) {
            String savedCategory = savedInstanceState.getString(STATE_SELECTED_CATEGORY);
            if (savedCategory != null) {
                selectedCategory = savedCategory;
            }
            selectedRecipeId = savedInstanceState.getInt(STATE_SELECTED_RECIPE_ID, -1);
            String savedQuery = savedInstanceState.getString(STATE_SEARCH_QUERY);
            if (savedQuery != null) {
                binding.etSearch.setText(savedQuery);
                binding.etSearch.setSelection(savedQuery.length());
            }
        }
        selectCategoryChip(selectedCategory);

        int windowWidthDp = getResources().getConfiguration().screenWidthDp;
        twoPane = AdaptiveLayout.isTwoPane(windowWidthDp);
        binding.layoutRecipeDetailPane.setVisibility(twoPane ? View.VISIBLE : View.GONE);
        binding.btnOpenFullRecipe.setOnClickListener(v -> {
            if (selectedRecipeId > 0) {
                launchRecipeDetail(selectedRecipeId);
            }
        });
        binding.btnDetailPaneCook.setOnClickListener(v -> {
            if (selectedRecipeId > 0) {
                Intent cookIntent = new Intent(MainActivity.this, RecipeDetailActivity.class);
                cookIntent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, selectedRecipeId);
                recipeDetailLauncher.launch(cookIntent,
                        androidx.core.app.ActivityOptionsCompat.makeCustomAnimation(
                                this, R.anim.fade_scale_in, R.anim.fade_scale_out));
            }
        });
        UiPolishHelper.applyHorizontalFadeEdge(binding.scrollCategoryChips);
        UiPolishHelper.applyHorizontalFadeEdge(binding.scrollLabelChips);

        binding.rvRecipes.setLayoutManager(
                new GridLayoutManager(this, AdaptiveLayout.recipeGridColumns(windowWidthDp)));
        recipeAdapter = new RecipeAdapter(new RecipeAdapter.OnRecipeClickListener() {
            @Override
            public void onRecipeClick(RecipeEntity recipe) {
                openRecipe(recipe);
            }

            @Override
            public void onFavoriteToggle(RecipeEntity recipe) {
                if (recipeViewModel != null) {
                    recipeViewModel.toggleFavorite(recipe.getId(), recipe.isFavorite());
                    AccessibilityUtils.announce(binding.getRoot(), getString(
                            recipe.isFavorite()
                                    ? R.string.announce_favorite_removed
                                    : R.string.announce_favorite_added,
                            recipe.getName()));
                }
            }
        });
        boolean compactPref = getSharedPreferences("annapurna_ui_prefs", MODE_PRIVATE)
                .getBoolean("compact_recipe_list", false);
        recipeAdapter.setCompactMode(compactPref);
        binding.btnDensityToggle.setAlpha(compactPref ? 1.0f : 0.7f);
        binding.btnDensityToggle.setOnClickListener(v -> {
            boolean nextCompact = !recipeAdapter.isCompactMode();
            recipeAdapter.setCompactMode(nextCompact);
            getSharedPreferences("annapurna_ui_prefs", MODE_PRIVATE)
                    .edit().putBoolean("compact_recipe_list", nextCompact).apply();
            binding.btnDensityToggle.setAlpha(nextCompact ? 1.0f : 0.7f);
            UiPolishHelper.performGentleHaptic(v);
        });
        binding.txtActiveFilterBadge.setOnClickListener(v -> clearSearchAndFilters());
        binding.rvRecipes.setAdapter(recipeAdapter);
        AccessibilityUtils.setHeading(binding.txtGreetingHeader);
        AccessibilityUtils.setHeading(binding.txtEmptyTitle);
        updateSortDescription();

        final boolean[] headerCollapsed = {false};
        binding.rvRecipes.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 8 && binding.fabAddRecipe.isExtended()) {
                    binding.fabAddRecipe.shrink();
                } else if (dy < -8 && !binding.fabAddRecipe.isExtended()) {
                    binding.fabAddRecipe.extend();
                }
                boolean nextCollapsed = UiPolishHelper.shouldCollapseHeader(dy, headerCollapsed[0]);
                if (nextCollapsed != headerCollapsed[0]) {
                    headerCollapsed[0] = nextCollapsed;
                    binding.greetingContainer.animate()
                            .alpha(nextCollapsed ? 0.65f : 1.0f)
                            .setDuration(150)
                            .start();
                }
            }
        });
        binding.fabAddRecipe.setOnLongClickListener(v -> {
            binding.rvRecipes.smoothScrollToPosition(0);
            UiPolishHelper.performGentleHaptic(v);
            return true;
        });

        // Observe LiveData from Room via ViewModel
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        recipeViewModel.getAllRecipes().observe(this, recipes -> {
            fullRecipeList = recipes != null ? recipes : new ArrayList<>();
            if (recipes != null) offerCookingSession();
            updateCategoryChipCounts();
            rebuildLabelChips();
            filterRecipes(binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
            refreshDetailPane();
        });

        binding.btnManageLabels.setOnClickListener(v -> showManageLabelsDialog());
        recipeViewModel.getAllLabels().observe(this, labels -> {
            allLabels = labels != null ? labels : new ArrayList<>();
            if (selectedLabelId > 0 && allLabels.stream().noneMatch(l -> l.getId() == selectedLabelId)) {
                selectedLabelId = 0;
            }
            rebuildLabelChips();
            filterRecipes(currentSearchQuery());
        });
        recipeViewModel.getAllLabelCrossRefs().observe(this, refs -> {
            labelCrossRefs = refs != null ? refs : new ArrayList<>();
            rebuildLabelChips();
            filterRecipes(currentSearchQuery());
        });

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etSearch.setText("");
            // The keyboard's Search action dismisses the IME and clears focus.
            binding.etSearch.requestFocus();
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            if (imm != null) {
                imm.showSoftInput(binding.etSearch, 0);
            }
        });
        binding.btnClearRecentSearches.setOnClickListener(v -> {
            RecentSearchStore.clear(this);
            refreshRecentSearchChips();
        });
        refreshRecentSearchChips();
        binding.btnSurpriseMe.setOnClickListener(v -> openRandomRecipe());
        binding.btnSortRecipes.setOnClickListener(this::showSortMenu);

        binding.fabAddRecipe.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, SHORTCUT_ADD_RECIPE);
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });
        binding.btnSettings.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        binding.navRecipes.setOnClickListener(v -> binding.rvRecipes.smoothScrollToPosition(0));
        binding.btnGrocery.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, SHORTCUT_GROCERY_LIST);
            startActivity(new Intent(MainActivity.this, GroceryListActivity.class));
        });
        binding.btnMealPlanner.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MealPlannerActivity.class)));

        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? View.NO_ID : checkedIds.get(0);
            if (checkedId == R.id.chipFavorites) {
                selectedCategory = RecipeFilterHelper.CATEGORY_FAVORITES;
            } else if (checkedId == R.id.chipQuick) {
                selectedCategory = RecipeFilterHelper.CATEGORY_QUICK;
            } else if (checkedId == R.id.chipBreakfast) {
                selectedCategory = RecipeFilterHelper.CATEGORY_BREAKFAST;
            } else if (checkedId == R.id.chipMainCourse) {
                selectedCategory = RecipeFilterHelper.CATEGORY_MAIN_COURSE;
            } else if (checkedId == R.id.chipSweets) {
                selectedCategory = RecipeFilterHelper.CATEGORY_SWEETS;
            } else if (checkedId == R.id.chipSnacks) {
                selectedCategory = RecipeFilterHelper.CATEGORY_SNACKS;
            } else if (checkedId == R.id.chipBeverages) {
                selectedCategory = RecipeFilterHelper.CATEGORY_BEVERAGES;
            } else if (checkedId == R.id.chipSideDish) {
                selectedCategory = RecipeFilterHelper.CATEGORY_SIDE_DISH;
            } else if (checkedId == R.id.chipHighProtein) {
                selectedCategory = RecipeFilterHelper.CATEGORY_HIGH_PROTEIN;
            } else if (checkedId == R.id.chipUnder400) {
                selectedCategory = RecipeFilterHelper.CATEGORY_UNDER_400;
            } else if (checkedId == R.id.chipReadyPantry) {
                selectedCategory = RecipeFilterHelper.CATEGORY_READY_PANTRY;
            } else {
                selectedCategory = RecipeFilterHelper.CATEGORY_ALL;
            }
            if (!suppressFilterUpdates) {
                filterRecipes(
                        binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "",
                        !suppressCategoryAnnouncement);
            }
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                refreshRecentSearchChips();
                if (!suppressFilterUpdates) {
                    filterRecipes(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                RecentSearchStore.add(this, currentSearchQuery());
                refreshRecentSearchChips();
                InputMethodManager imm = getSystemService(InputMethodManager.class);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
                v.clearFocus();
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event != null
                && (keyCode == KeyEvent.KEYCODE_K || keyCode == KeyEvent.KEYCODE_F)
                && (event.isCtrlPressed() || event.isMetaPressed())) {
            focusSearch();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void focusSearch() {
        binding.etSearch.requestFocus();
        binding.etSearch.setSelection(binding.etSearch.length());
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    @Override
    protected void applyWindowInsetsToRoot() {
        if (binding == null) {
            super.applyWindowInsetsToRoot();
            return;
        }
        final int navInitialBottomPadding = binding.bottomNavContainer.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNavContainer.setPadding(
                    binding.bottomNavContainer.getPaddingLeft(),
                    binding.bottomNavContainer.getPaddingTop(),
                    binding.bottomNavContainer.getPaddingRight(),
                    navInitialBottomPadding + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void handleRecipeDeletedWithUndo(int deletedId) {
        if (deletedId <= 0 || recipeViewModel == null)
            return;
        RecipeEntity recipe = RecipeFilterHelper.findRecipeById(fullRecipeList, deletedId);
        if (recipe == null)
            return;
        recipeViewModel.deleteRecipeWithSnapshot(recipe, snapshot -> {
            if (isFinishing() || isDestroyed()) {
                recipeViewModel.cleanupOrphanedMedia();
                return;
            }
            Snackbar.make(
                    binding.getRoot(),
                    getString(R.string.toast_recipe_deleted_undo, recipe.getName()),
                    Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fabAddRecipe)
                    .setAction(R.string.action_undo,
                            v -> recipeViewModel.restoreDeletedRecipe(snapshot))
                    .addCallback(new Snackbar.Callback() {
                        @Override
                        public void onDismissed(Snackbar transientBottomBar, int event) {
                            if (event != DISMISS_EVENT_ACTION && recipeViewModel != null) {
                                recipeViewModel.cleanupOrphanedMedia();
                            }
                        }
                    })
                    .show();
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SELECTED_CATEGORY, selectedCategory);
        outState.putInt(STATE_SELECTED_RECIPE_ID, selectedRecipeId);
        outState.putString(STATE_SEARCH_QUERY,
                binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
    }

    private void selectCategoryChip(String category) {
        int chipId;
        if (RecipeFilterHelper.CATEGORY_FAVORITES.equals(category)) {
            chipId = R.id.chipFavorites;
        } else if (RecipeFilterHelper.CATEGORY_QUICK.equals(category)) {
            chipId = R.id.chipQuick;
        } else if (RecipeFilterHelper.CATEGORY_BREAKFAST.equals(category)) {
            chipId = R.id.chipBreakfast;
        } else if (RecipeFilterHelper.CATEGORY_MAIN_COURSE.equals(category)) {
            chipId = R.id.chipMainCourse;
        } else if (RecipeFilterHelper.CATEGORY_SWEETS.equals(category)) {
            chipId = R.id.chipSweets;
        } else if (RecipeFilterHelper.CATEGORY_SNACKS.equals(category)) {
            chipId = R.id.chipSnacks;
        } else if (RecipeFilterHelper.CATEGORY_BEVERAGES.equals(category)) {
            chipId = R.id.chipBeverages;
        } else if (RecipeFilterHelper.CATEGORY_SIDE_DISH.equals(category)) {
            chipId = R.id.chipSideDish;
        } else if (RecipeFilterHelper.CATEGORY_HIGH_PROTEIN.equals(category)) {
            chipId = R.id.chipHighProtein;
        } else if (RecipeFilterHelper.CATEGORY_UNDER_400.equals(category)) {
            chipId = R.id.chipUnder400;
        } else if (RecipeFilterHelper.CATEGORY_READY_PANTRY.equals(category)) {
            chipId = R.id.chipReadyPantry;
        } else {
            chipId = R.id.chipAll;
        }
        binding.chipGroupCategories.check(chipId);
    }

    /** Expanded windows show the recipe beside the list; compact ones open it. */
    private void openRecipe(RecipeEntity recipe) {
        selectedRecipeId = recipe.getId();
        if (twoPane) {
            showDetailPane(recipe);
        } else {
            launchRecipeDetail(recipe.getId());
        }
    }

    private void offerCookingSession() {
        if (checkedCookingSession || isFinishing() || isDestroyed()) return;
        checkedCookingSession = true;
        CookingSessionStore.Session session = CookingSessionStore.load(this);
        if (session == null) return;
        for (RecipeEntity recipe : fullRecipeList) {
            if (!session.matches(recipe)) continue;
            String message = getString(R.string.resume_cooking_message, recipe.getName(), session.step + 1);
            if (session.timer.isFinished()) {
                message += "\n\n" + getString(R.string.timer_finished_title);
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.resume_cooking_title)
                    .setMessage(message)
                    .setPositiveButton(R.string.action_resume_cooking, (dialog, which) -> {
                        Intent intent = new Intent(this, RecipeDetailActivity.class);
                        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, session.recipeId);
                        intent.putExtra(RecipeDetailActivity.EXTRA_COOKING_SESSION, session.id);
                        recipeDetailLauncher.launch(intent);
                    })
                    .setNegativeButton(R.string.action_discard,
                            (dialog, which) -> CookingSessionStore.clear(this, session.id))
                    .setCancelable(false)
                    .show();
            return;
        }
        // A deleted or replaced Room row must not reopen unrelated instructions.
        CookingSessionStore.clear(this, session.id);
    }

    private void launchRecipeDetail(int recipeId) {
        Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipeId);
        recipeDetailLauncher.launch(intent,
                androidx.core.app.ActivityOptionsCompat.makeCustomAnimation(
                        this, R.anim.fade_scale_in, R.anim.fade_scale_out));
    }

    /** Rebinds the detail pane after a resize or a recipe list update. */
    private void refreshDetailPane() {
        if (!twoPane) {
            return;
        }
        RecipeEntity recipe = RecipeFilterHelper.findRecipeById(fullRecipeList, selectedRecipeId);
        if (recipe != null) {
            showDetailPane(recipe);
            return;
        }
        selectedRecipeId = -1;
        binding.cardDetailPaneThumb.setVisibility(View.GONE);
        Glide.with(this).clear(binding.imgDetailPaneThumb);
        binding.txtDetailPaneCategory.setVisibility(View.GONE);
        binding.txtDetailPaneName.setText(R.string.home_detail_pane_empty_title);
        binding.txtDetailPaneMeta.setText(R.string.home_detail_pane_empty_subtitle);
        binding.tvDetailPaneIngredientsLabel.setVisibility(View.GONE);
        binding.txtDetailPaneIngredients.setText("");
        binding.btnDetailPaneCook.setVisibility(View.GONE);
        binding.btnOpenFullRecipe.setVisibility(View.GONE);
    }

    private void showDetailPane(RecipeEntity recipe) {
        String thumbUrl = recipe.getThumbnailUrl();
        String videoPath = recipe.getVideoPath();
        boolean isLocalVideo = videoPath != null && !videoPath.trim().isEmpty()
                && LinkParserUtil.SOURCE_LOCAL.equalsIgnoreCase(recipe.getVideoSource())
                && !videoPath.startsWith("http");
        binding.imgDetailPaneThumb.setContentDescription(
                getString(R.string.desc_recipe_photo_for, recipe.getName()));
        if (thumbUrl != null && !thumbUrl.trim().isEmpty()) {
            binding.cardDetailPaneThumb.setVisibility(View.VISIBLE);
            Glide.with(this).load(thumbUrl.trim())
                    .placeholder(RecipeImagePlaceholder.create(binding.imgDetailPaneThumb))
                    .error(RecipeImagePlaceholder.create(binding.imgDetailPaneThumb))
                    .into(binding.imgDetailPaneThumb);
        } else if (isLocalVideo) {
            binding.cardDetailPaneThumb.setVisibility(View.VISIBLE);
            Glide.with(this).load(android.net.Uri.parse(videoPath))
                    .placeholder(RecipeImagePlaceholder.create(binding.imgDetailPaneThumb))
                    .error(RecipeImagePlaceholder.create(binding.imgDetailPaneThumb))
                    .into(binding.imgDetailPaneThumb);
        } else {
            binding.cardDetailPaneThumb.setVisibility(View.GONE);
            Glide.with(this).clear(binding.imgDetailPaneThumb);
        }

        String category = recipe.getCategory() != null
                ? RecipeAdapter.localizeCategory(this, recipe.getCategory()).trim()
                : "";
        if (!category.isEmpty()) {
            binding.txtDetailPaneCategory.setText(category);
            binding.txtDetailPaneCategory.setVisibility(View.VISIBLE);
        } else {
            binding.txtDetailPaneCategory.setVisibility(View.GONE);
        }

        binding.txtDetailPaneName.setText(recipe.getName());
        List<String> meta = new ArrayList<>();
        if (recipe.getChef() != null && !recipe.getChef().trim().isEmpty()) {
            meta.add(getString(R.string.label_by_chef, recipe.getChef().trim()));
        }
        if (recipe.getPrepTimeMinutes() > 0) {
            meta.add(getString(R.string.meta_prep_mins, recipe.getPrepTimeMinutes()));
        }
        if (recipe.getCookTimeMinutes() > 0) {
            meta.add(getString(R.string.meta_cook_mins, recipe.getCookTimeMinutes()));
        }
        if (recipe.getServings() > 0) {
            meta.add(getString(R.string.meta_servings, recipe.getServings()));
        }
        binding.txtDetailPaneMeta.setText(String.join(" \u2022 ", meta));
        String ingredients = recipe.getIngredients();
        binding.tvDetailPaneIngredientsLabel.setVisibility(View.VISIBLE);
        binding.txtDetailPaneIngredients.setText(
                ingredients != null && !ingredients.trim().isEmpty()
                        ? ingredients.trim()
                        : getString(R.string.empty_ingredients_placeholder));
        binding.btnDetailPaneCook.setVisibility(View.VISIBLE);
        binding.btnOpenFullRecipe.setVisibility(View.VISIBLE);
    }

    private void showSortMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        Menu menu = popup.getMenu();
        menu.add(0, SORT_NEWEST, 0, R.string.sort_newest);
        menu.add(0, SORT_AZ, 1, R.string.sort_az);
        menu.add(0, SORT_QUICKEST, 2, R.string.sort_quickest);
        menu.add(0, SORT_FAVORITES, 3, R.string.sort_favorites);
        menu.add(0, SORT_MOST_COOKED, 4, R.string.sort_most_cooked);
        menu.setGroupCheckable(0, true, true);
        MenuItem selectedItem = menu.findItem(currentSortMode);
        if (selectedItem == null) {
            selectedItem = menu.findItem(SORT_NEWEST);
        }
        if (selectedItem != null) {
            selectedItem.setChecked(true);
        }
        popup.setOnMenuItemClickListener(item -> {
            currentSortMode = item.getItemId();
            ThemeHelper.saveSortMode(this, currentSortMode);
            item.setChecked(true);
            updateSortDescription();
            filterRecipes(binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
            AccessibilityUtils.announce(binding.getRoot(), getString(
                    R.string.announce_sort_changed, getString(sortLabelRes(currentSortMode))));
            return true;
        });
        popup.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreetingHeader();
        showOfflineQueueBadgeIfPending();
        refreshReadyFromPantryIds();
    }

    private void showOfflineQueueBadgeIfPending() {
        int pendingCount = ImportQueueStore.pendingCount(this);
        if (pendingCount <= 0)
            return;
        String msg = getResources().getQuantityString(
                R.plurals.queue_pending_banner_plurals, pendingCount, pendingCount);
        com.google.android.material.snackbar.Snackbar
                .make(binding.getRoot(), msg, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                .setAction(R.string.queue_action_retry_now, v -> {
                    ((AnnapurnaApp) getApplication()).drainOfflineQueueIfReady();
                    Toast.makeText(this, R.string.queue_retrying_toast, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void updateGreetingHeader() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (hour >= 4 && hour < 12) {
            greeting = getString(R.string.good_morning);
        } else if (hour >= 12 && hour < 17) {
            greeting = getString(R.string.good_afternoon);
        } else if (hour >= 17 && hour < 22) {
            greeting = getString(R.string.good_evening);
        } else {
            greeting = getString(R.string.good_night);
        }

        binding.txtGreetingHeader.setText(getString(R.string.greeting_chef, greeting));
    }

    private int sortLabelRes(int sortMode) {
        switch (sortMode) {
            case SORT_AZ:
                return R.string.sort_az;
            case SORT_QUICKEST:
                return R.string.sort_quickest;
            case SORT_FAVORITES:
                return R.string.sort_favorites;
            case SORT_MOST_COOKED:
                return R.string.sort_most_cooked;
            case SORT_NEWEST:
            default:
                return R.string.sort_newest;
        }
    }

    private void updateSortDescription() {
        binding.btnSortRecipes.setContentDescription(getString(
                R.string.desc_sort_recipes_current, getString(sortLabelRes(currentSortMode))));
    }

    private void clearSearchAndFilters() {
        suppressFilterUpdates = true;
        suppressCategoryAnnouncement = true;
        try {
            binding.etSearch.setText("");
            selectedCategory = RecipeFilterHelper.CATEGORY_ALL;
            selectedLabelId = 0;
            binding.chipGroupCategories.check(R.id.chipAll);
        } finally {
            suppressCategoryAnnouncement = false;
            suppressFilterUpdates = false;
        }
        rebuildLabelChips();
        filterRecipes("");
        AccessibilityUtils.announce(
                binding.getRoot(), getString(R.string.announce_filters_cleared));
        AccessibilityUtils.requestAccessibilityFocus(binding.etSearch);
    }

    private void filterRecipes(String query) {
        filterRecipes(query, false);
    }

    private void filterRecipes(String query, boolean announceResults) {
        List<RecipeEntity> filtered;
        if (RecipeFilterHelper.CATEGORY_READY_PANTRY.equals(selectedCategory)) {
            List<RecipeEntity> readyPool = new ArrayList<>();
            for (RecipeEntity recipe : fullRecipeList) {
                if (RecipeFilterHelper.matchesCategoryWithPantry(
                        recipe, selectedCategory, readyFromPantryIds)) {
                    readyPool.add(recipe);
                }
            }
            filtered = RecipeFilterHelper.filterRecipes(
                    readyPool, query, RecipeFilterHelper.CATEGORY_ALL, RecipeFilterHelper.SOURCE_ALL,
                    selectedLabelId, labelCrossRefs, allLabels, currentSortMode, Locale.getDefault());
        } else {
            filtered = RecipeFilterHelper.filterRecipes(
                    fullRecipeList, query, selectedCategory, RecipeFilterHelper.SOURCE_ALL,
                    selectedLabelId, labelCrossRefs, allLabels, currentSortMode, Locale.getDefault());
        }
        filteredRecipeList.clear();
        filteredRecipeList.addAll(filtered);
        recipeAdapter.submitList(filtered);
        updateRecipeListVisibility(filtered);
        if (announceResults) {
            AccessibilityUtils.announce(binding.getRoot(), getResources().getQuantityString(
                    R.plurals.announce_recipe_results_plurals, filtered.size(), filtered.size()));
        }
    }

    private String currentSearchQuery() {
        return binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "";
    }

    private void refreshRecentSearchChips() {
        List<String> history = RecentSearchStore.load(this);
        boolean shouldShow = currentSearchQuery().trim().isEmpty() && !history.isEmpty();
        binding.layoutRecentSearches.setVisibility(shouldShow ? View.VISIBLE : View.GONE);
        binding.chipGroupRecentSearches.removeAllViews();
        if (!shouldShow) {
            return;
        }
        float cornerRadius = 12f * getResources().getDisplayMetrics().density;
        for (String query : history) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(query);
            chip.setChipCornerRadius(cornerRadius);
            chip.setOnClickListener(v -> {
                binding.etSearch.setText(query);
                binding.etSearch.setSelection(query.length());
            });
            binding.chipGroupRecentSearches.addView(chip);
        }
    }

    private void rebuildLabelChips() {
        binding.chipGroupLabels.removeAllViews();

        // Show total recipe count for All Labels.
        addLabelChip(0, getString(R.string.cat_with_count,
                getString(R.string.cat_all_labels), fullRecipeList.size()));

        // Show recipe count for each individual label.
        for (RecipeLabelEntity label : allLabels) {
            String name = label.getName() != null ? label.getName() : "";

            int count = RecipeLabelUtil.countRecipesForLabel(
                    label.getId(), labelCrossRefs);

            addLabelChip(label.getId(),
                    getString(R.string.cat_with_count, name, count));
        }
    }

    private void addLabelChip(int labelId, String text) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(text);
        chip.setCheckable(true);
        chip.setChecked(labelId == selectedLabelId);
        chip.setChipCornerRadius(12f * getResources().getDisplayMetrics().density);
        chip.setOnClickListener(v -> {
            selectedLabelId = labelId;
            rebuildLabelChips();
            filterRecipes(currentSearchQuery());
        });
        binding.chipGroupLabels.addView(chip);
    }

    private void showManageLabelsDialog() {
        List<String> items = new ArrayList<>();
        items.add(getString(R.string.action_add_label));
        for (RecipeLabelEntity label : allLabels)
            items.add(label.getName());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.action_manage_labels)
                .setItems(items.toArray(new CharSequence[0]), (dialog, which) -> {
                    if (which == 0) {
                        showLabelNameDialog(R.string.dialog_add_label_title, "",
                                name -> recipeViewModel.createLabel(name));
                    } else {
                        showLabelActionsDialog(allLabels.get(which - 1));
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showLabelActionsDialog(RecipeLabelEntity label) {
        CharSequence[] actions = { getString(R.string.action_rename), getString(R.string.action_delete) };
        new MaterialAlertDialogBuilder(this)
                .setTitle(label.getName())
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        showLabelNameDialog(R.string.dialog_rename_label_title, label.getName(),
                                name -> recipeViewModel.renameLabel(label.getId(), name));
                    } else {
                        new MaterialAlertDialogBuilder(this)
                                .setTitle(R.string.dialog_delete_label_title)
                                .setMessage(getString(R.string.dialog_delete_label_message, label.getName()))
                                .setPositiveButton(R.string.action_delete,
                                        (d, w) -> recipeViewModel.deleteLabel(label.getId()))
                                .setNegativeButton(R.string.action_cancel, null)
                                .show();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private interface LabelNameCallback {
        void onName(String name);
    }

    private void showLabelNameDialog(@StringRes int titleRes, String initial, LabelNameCallback callback) {
        EditText input = new EditText(this);
        input.setHint(R.string.hint_label_name);
        input.setText(initial);
        input.setSelection(input.getText().length());
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);
        new MaterialAlertDialogBuilder(this)
                .setTitle(titleRes)
                .setView(input)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = RecipeLabelUtil.normalizeName(input.getText().toString());
                    if (name.isEmpty()) {
                        Toast.makeText(this, R.string.toast_label_name_required, Toast.LENGTH_SHORT).show();
                    } else {
                        callback.onName(name);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void openRandomRecipe() {
        List<RecipeEntity> pool = !filteredRecipeList.isEmpty() ? filteredRecipeList : fullRecipeList;
        if (pool.isEmpty()) {
            Toast.makeText(this, R.string.toast_no_recipes_add_first, Toast.LENGTH_SHORT).show();
            return;
        }
        RecipeEntity picked = pool.get(randomPicker.nextInt(pool.size()));
        Toast.makeText(this, getString(R.string.toast_surprise_recipe, picked.getName()), Toast.LENGTH_SHORT).show();
        openRecipe(picked);
    }

    static boolean matchesCategory(RecipeEntity recipe, String category) {
        return RecipeFilterHelper.matchesCategory(recipe, category);
    }

    static int countRecipesForCategory(List<RecipeEntity> recipes, String category) {
        return RecipeFilterHelper.countForCategory(recipes, category);
    }

    private void updateCategoryChipCounts() {
        updateCategoryChipLabel(binding.chipAll, RecipeFilterHelper.CATEGORY_ALL, R.string.cat_all);
        updateCategoryChipLabel(binding.chipFavorites, RecipeFilterHelper.CATEGORY_FAVORITES, R.string.cat_favorites);
        updateCategoryChipLabel(binding.chipQuick, RecipeFilterHelper.CATEGORY_QUICK, R.string.cat_quick);
        updateCategoryChipLabel(binding.chipBreakfast, RecipeFilterHelper.CATEGORY_BREAKFAST, R.string.cat_breakfast);
        updateCategoryChipLabel(binding.chipMainCourse, RecipeFilterHelper.CATEGORY_MAIN_COURSE,
                R.string.cat_main_course);
        updateCategoryChipLabel(binding.chipSweets, RecipeFilterHelper.CATEGORY_SWEETS, R.string.cat_sweets);
        updateCategoryChipLabel(binding.chipSnacks, RecipeFilterHelper.CATEGORY_SNACKS, R.string.cat_snacks);
        updateCategoryChipLabel(binding.chipBeverages, RecipeFilterHelper.CATEGORY_BEVERAGES, R.string.cat_beverages);
        updateCategoryChipLabel(binding.chipSideDish, RecipeFilterHelper.CATEGORY_SIDE_DISH, R.string.cat_side_dish);
        updateCategoryChipLabel(binding.chipHighProtein, RecipeFilterHelper.CATEGORY_HIGH_PROTEIN, R.string.cat_high_protein);
        updateCategoryChipLabel(binding.chipUnder400, RecipeFilterHelper.CATEGORY_UNDER_400, R.string.cat_under_400);
        String pantryLabel = getString(pantryAlmostReadyMode
                ? R.string.pantry_pro_almost_ready_label
                : R.string.cat_ready_pantry);
        binding.chipReadyPantry.setText(getString(R.string.cat_with_count,
                pantryLabel, readyFromPantryIds.size()));
        binding.chipReadyPantry.setOnLongClickListener(v -> {
            pantryAlmostReadyMode = !pantryAlmostReadyMode;
            Toast.makeText(this, pantryAlmostReadyMode
                    ? R.string.pantry_pro_home_mode_almost
                    : R.string.pantry_pro_home_mode_ready, Toast.LENGTH_SHORT).show();
            refreshReadyFromPantryIds();
            binding.scrollCategoryChips.post(
                    () -> binding.scrollCategoryChips.smoothScrollTo(
                            binding.chipReadyPantry.getRight(), 0));
            return true;
        });
        if (RecipeFilterHelper.CATEGORY_READY_PANTRY.equals(selectedCategory)) {
            binding.scrollCategoryChips.post(
                    () -> binding.scrollCategoryChips.smoothScrollTo(
                            binding.chipReadyPantry.getRight(), 0));
        }
    }

    private void refreshReadyFromPantryIds() {
        if (!(getApplication() instanceof AnnapurnaApp)) return;
        final boolean almostReady = pantryAlmostReadyMode;
        ((AnnapurnaApp) getApplication()).getDiskIOExecutor().execute(() -> {
            List<PantryItemEntity> pantry = AppDatabase.getInstance(getApplicationContext())
                    .pantryDao().getAvailablePantryItemsList();
            PantryMatchIntelligenceUtil.MatchOptions opts = new PantryMatchIntelligenceUtil.MatchOptions();
            List<PantryMatchIntelligenceUtil.RichRecipeMatch> matches =
                    PantryMatchIntelligenceUtil.matchAdvanced(fullRecipeList, pantry, null, opts);
            java.util.Set<Integer> ready = new java.util.HashSet<>();
            for (PantryMatchIntelligenceUtil.RichRecipeMatch m : matches) {
                if (m.isReadyToCook() || (almostReady && m.missingIngredients.size() <= 1)) {
                    ready.add(m.recipe.getId());
                }
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                readyFromPantryIds.clear();
                readyFromPantryIds.addAll(ready);
                updateCategoryChipCounts();
                if (RecipeFilterHelper.CATEGORY_READY_PANTRY.equals(selectedCategory)) {
                    filterRecipes(currentSearchQuery());
                }
            });
        });
    }

    private void updateCategoryChipLabel(Chip chip, String categoryKey, @StringRes int labelRes) {
        int count = countRecipesForCategory(fullRecipeList, categoryKey);
        chip.setText(getString(R.string.cat_with_count, getString(labelRes), count));
    }

    private void updateChipFilterStateDescription(Chip chip, boolean isSelected) {
        AccessibilityUtils.setStateDescription(chip, getString(
                isSelected ? R.string.a11y_filter_selected : R.string.a11y_filter_not_selected));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleShortcutIntent(intent);
    }

    /**
     * Launch-time backup reminder check (#109). Re-arms the alarm (alarms do
     * not survive a reboot) and, if a reminder is due, shows it in the app so
     * it still reaches users who have not granted notification permission.
     */
    private void checkBackupReminderOnLaunch() {
        long now = System.currentTimeMillis();
        BackupReminderHelper.ensureBaseline(this, now);
        if (BackupReminderHelper.shouldShowNow(this, now) && CookingSessionStore.load(this) == null) {
            BackupReminderHelper.markShown(this, now);
            BackupReminderReceiver.schedule(this);
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_backup_reminder_title)
                    .setMessage(R.string.dialog_backup_reminder_message)
                    .setPositiveButton(R.string.action_backup_now,
                            (dialog, which) -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)))
                    .setNegativeButton(R.string.action_backup_reminder_later, null)
                    .show();
        } else {
            BackupReminderReceiver.schedule(this);
        }
    }

    private void handleShortcutIntent(Intent intent) {
        if (intent == null)
            return;
        String action = intent.getAction();
        if (AnnapurnaApp.ACTION_SHORTCUT_ADD_RECIPE.equals(action)) {
            intent.setAction(null);
            ShortcutManagerCompat.reportShortcutUsed(this, SHORTCUT_ADD_RECIPE);
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        } else if (AnnapurnaApp.ACTION_SHORTCUT_GROCERY.equals(action)) {
            intent.setAction(null);
            ShortcutManagerCompat.reportShortcutUsed(this, SHORTCUT_GROCERY_LIST);
            startActivity(new Intent(MainActivity.this, GroceryListActivity.class));
        }
    }

    private void updateActiveFilterBadge() {
        int activeFilters = 0;
        if (selectedCategory != null && !RecipeFilterHelper.CATEGORY_ALL.equalsIgnoreCase(selectedCategory)) {
            activeFilters++;
        }
        if (selectedLabelId > 0) {
            activeFilters++;
        }
        String query = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
        if (!query.isEmpty()) {
            activeFilters++;
        }
        if (activeFilters > 0) {
            binding.txtActiveFilterBadge.setText(UiPolishHelper.formatActiveFilterBadge(this, activeFilters));
            binding.txtActiveFilterBadge.setVisibility(View.VISIBLE);
        } else {
            binding.txtActiveFilterBadge.setVisibility(View.GONE);
        }
    }

    private void updateRecipeListVisibility(List<RecipeEntity> recipes) {
        updateActiveFilterBadge();
        if (recipes == null || recipes.isEmpty()) {
            binding.rvRecipes.setVisibility(View.GONE);
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            boolean hasAnyRecipes = !fullRecipeList.isEmpty();
            binding.txtEmptyTitle.setText(hasAnyRecipes ? R.string.empty_filtered_title : R.string.empty_recipes_title);
            if (!hasAnyRecipes) {
                binding.txtEmptySubtitle.setText(R.string.empty_recipes_subtitle);
            } else {
                binding.txtEmptySubtitle.setText(R.string.empty_filtered_subtitle);
            }
            } else {
            binding.rvRecipes.setVisibility(View.VISIBLE);
            binding.layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void registerDynamicTonightDinnerShortcut() {
        try {
            Intent plannerIntent = new Intent(this, MealPlannerActivity.class);
            plannerIntent.setAction(Intent.ACTION_VIEW);
            androidx.core.content.pm.ShortcutInfoCompat shortcut =
                    new androidx.core.content.pm.ShortcutInfoCompat.Builder(this, "tonights_dinner")
                            .setShortLabel(getString(R.string.shortcut_tonights_dinner))
                            .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(
                                    this, R.drawable.ic_calendar_today))
                            .setIntent(plannerIntent)
                            .build();
            ShortcutManagerCompat.pushDynamicShortcut(this, shortcut);
        } catch (Exception e) {
            AppLog.warn("Shortcuts", "Failed registering Tonight Dinner dynamic shortcut", e);
        }
    }
}
