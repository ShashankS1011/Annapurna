// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.annapurna.databinding.ActivityMainBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends BaseActivity {

    private static final int SORT_NEWEST = 0;
    private static final int SORT_AZ = 1;
    private static final int SORT_QUICKEST = 2;
    private static final int SORT_FAVORITES = 3;

    private ActivityMainBinding binding;
    private RecipeViewModel recipeViewModel;
    private RecipeAdapter recipeAdapter;
    private List<RecipeEntity> fullRecipeList = new ArrayList<>();
    private String selectedCategory = "ALL";
    private int currentSortMode = SORT_NEWEST;

    private final ActivityResultLauncher<Intent> recipeDetailLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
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
        handleShortcutIntent(getIntent());

        currentSortMode = ThemeHelper.getSavedSortMode(this);

        binding.rvRecipes.setLayoutManager(new LinearLayoutManager(this));
        recipeAdapter = new RecipeAdapter(new RecipeAdapter.OnRecipeClickListener() {
            @Override
            public void onRecipeClick(RecipeEntity recipe) {
                Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
                intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.getId());
                recipeDetailLauncher.launch(intent);
            }

            @Override
            public void onFavoriteToggle(RecipeEntity recipe) {
                if (recipeViewModel != null) {
                    recipeViewModel.toggleFavorite(recipe.getId(), recipe.isFavorite());
                }
            }
        });
        binding.rvRecipes.setAdapter(recipeAdapter);

        binding.rvRecipes.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 8 && binding.fabAddRecipe.isExtended()) {
                    binding.fabAddRecipe.shrink();
                } else if (dy < -8 && !binding.fabAddRecipe.isExtended()) {
                    binding.fabAddRecipe.extend();
                }
            }
        });

        // Observe LiveData from Room via ViewModel
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        recipeViewModel.getAllRecipes().observe(this, recipes -> {
            fullRecipeList = recipes != null ? recipes : new ArrayList<>();
            filterRecipes(binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
        });

        binding.btnClearFilters.setOnClickListener(v -> {
            binding.etSearch.setText("");
            selectedCategory = "ALL";
            binding.chipGroupCategories.check(R.id.chipAll);
            filterRecipes("");
        });

        binding.btnSortRecipes.setOnClickListener(this::showSortMenu);

        binding.fabAddRecipe.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, "add_recipe");
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });
        binding.btnEmptyAddRecipe.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, "add_recipe");
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });
        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        binding.btnGrocery.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, "grocery_list");
            startActivity(new Intent(MainActivity.this, GroceryListActivity.class));
        });
        binding.btnMealPlanner.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MealPlannerActivity.class)));

        binding.btnThemeToggle.setOnClickListener(v -> {
            int currentMode = ThemeHelper.getSavedAppearance(this);
            int nextMode;
            int modeLabelRes;
            if (currentMode == ThemeHelper.APPEARANCE_LIGHT) {
                nextMode = ThemeHelper.APPEARANCE_DARK;
                modeLabelRes = R.string.theme_mode_dark;
            } else if (currentMode == ThemeHelper.APPEARANCE_DARK) {
                nextMode = ThemeHelper.APPEARANCE_SYSTEM;
                modeLabelRes = R.string.theme_mode_system;
            } else {
                nextMode = ThemeHelper.APPEARANCE_LIGHT;
                modeLabelRes = R.string.theme_mode_light;
            }
            ThemeHelper.saveAppearance(this, nextMode);
            Toast.makeText(this, getString(R.string.toast_switched_theme, getString(modeLabelRes)), Toast.LENGTH_SHORT).show();
            recreate();
        });

        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? View.NO_ID : checkedIds.get(0);
            if (checkedId == R.id.chipFavorites) {
                selectedCategory = "FAVORITES";
            } else if (checkedId == R.id.chipQuick) {
                selectedCategory = "QUICK";
            } else if (checkedId == R.id.chipBreakfast) {
                selectedCategory = "Breakfast";
            } else if (checkedId == R.id.chipMainCourse) {
                selectedCategory = "Main Course";
            } else if (checkedId == R.id.chipSweets) {
                selectedCategory = "Sweets";
            } else if (checkedId == R.id.chipSnacks) {
                selectedCategory = "Snacks";
            } else if (checkedId == R.id.chipBeverages) {
                selectedCategory = "Beverages";
            } else if (checkedId == R.id.chipSideDish) {
                selectedCategory = "Side Dish";
            } else {
                selectedCategory = "ALL";
            }
            filterRecipes(binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRecipes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void applyWindowInsetsToRoot() {
        if (binding == null) {
            super.applyWindowInsetsToRoot();
            return;
        }
        final int rvInitialBottom = binding.rvRecipes.getPaddingBottom();
        final ViewGroup.MarginLayoutParams fabLp =
                (ViewGroup.MarginLayoutParams) binding.fabAddRecipe.getLayoutParams();
        final int fabInitialBottomMargin = fabLp.bottomMargin;
        final int fabInitialEndMargin = fabLp.getMarginEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, 0);
            binding.rvRecipes.setPadding(
                    binding.rvRecipes.getPaddingLeft(),
                    binding.rvRecipes.getPaddingTop(),
                    binding.rvRecipes.getPaddingRight(),
                    rvInitialBottom + bars.bottom
            );
            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) binding.fabAddRecipe.getLayoutParams();
            params.bottomMargin = fabInitialBottomMargin + bars.bottom;
            params.setMarginEnd(fabInitialEndMargin);
            binding.fabAddRecipe.setLayoutParams(params);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void handleRecipeDeletedWithUndo(int deletedId) {
        if (deletedId <= 0 || recipeViewModel == null) return;
        for (RecipeEntity recipe : fullRecipeList) {
            if (recipe.getId() == deletedId) {
                recipeViewModel.deleteRecipeWithMealPlanSnapshot(recipe, affectedMealPlans -> {
                    if (isFinishing() || isDestroyed()) {
                        recipeViewModel.cleanupOrphanedMedia();
                        return;
                    }
                    Snackbar.make(
                            binding.getRoot(),
                            getString(R.string.toast_recipe_deleted_undo, recipe.getName()),
                            Snackbar.LENGTH_LONG
                    )
                            .setAnchorView(binding.fabAddRecipe)
                            .setAction(R.string.action_undo, v ->
                                    recipeViewModel.restoreRecipeWithMealPlans(recipe, affectedMealPlans))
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
                return;
            }
        }
    }

    private void showSortMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        Menu menu = popup.getMenu();
        menu.add(0, SORT_NEWEST, 0, R.string.sort_newest);
        menu.add(0, SORT_AZ, 1, R.string.sort_az);
        menu.add(0, SORT_QUICKEST, 2, R.string.sort_quickest);
        menu.add(0, SORT_FAVORITES, 3, R.string.sort_favorites);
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
            filterRecipes(binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "");
            return true;
        });
        popup.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreetingHeader();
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

    private void filterRecipes(String query) {
        String lowerQuery = query.toLowerCase(Locale.getDefault()).trim();
        List<RecipeEntity> filtered = new ArrayList<>();

        for (RecipeEntity r : fullRecipeList) {
            boolean matchesCategory = matchesSelectedCategory(r);
            boolean matchesSearch = lowerQuery.isEmpty() ||
                    containsIgnoreCase(r.getName(), lowerQuery) ||
                    containsIgnoreCase(r.getChef(), lowerQuery) ||
                    containsIgnoreCase(r.getCategory(), lowerQuery) ||
                    containsIgnoreCase(r.getOccasion(), lowerQuery) ||
                    containsIgnoreCase(r.getIngredients(), lowerQuery);

            if (matchesCategory && matchesSearch) {
                filtered.add(r);
            }
        }

        sortRecipes(filtered);
        recipeAdapter.submitList(filtered);
        updateRecipeListVisibility(filtered);
    }

    private void sortRecipes(List<RecipeEntity> list) {
        if (currentSortMode == SORT_AZ) {
            list.sort((a, b) -> {
                String na = a.getName() != null ? a.getName() : "";
                String nb = b.getName() != null ? b.getName() : "";
                return na.compareToIgnoreCase(nb);
            });
        } else if (currentSortMode == SORT_QUICKEST) {
            list.sort((a, b) -> {
                int ta = a.getPrepTimeMinutes() + a.getCookTimeMinutes();
                int tb = b.getPrepTimeMinutes() + b.getCookTimeMinutes();
                int scoreA = ta > 0 ? ta : Integer.MAX_VALUE;
                int scoreB = tb > 0 ? tb : Integer.MAX_VALUE;
                return Integer.compare(scoreA, scoreB);
            });
        } else if (currentSortMode == SORT_FAVORITES) {
            list.sort((a, b) -> {
                int favCmp = Boolean.compare(b.isFavorite(), a.isFavorite());
                return favCmp != 0 ? favCmp : Integer.compare(b.getId(), a.getId());
            });
        } else {
            list.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        }
    }

    private boolean matchesSelectedCategory(RecipeEntity r) {
        if ("ALL".equals(selectedCategory)) return true;
        if ("FAVORITES".equals(selectedCategory)) return r.isFavorite();
        if ("QUICK".equals(selectedCategory)) {
            int totalTime = r.getPrepTimeMinutes() + r.getCookTimeMinutes();
            return totalTime > 0 && totalTime <= 30;
        }
        String cat = r.getCategory();
        if (cat == null) return false;
        if ("Sweets".equals(selectedCategory) && "Dessert".equalsIgnoreCase(cat)) return true;
        if ("Beverages".equals(selectedCategory) && "Beverage".equalsIgnoreCase(cat)) return true;
        return cat.equalsIgnoreCase(selectedCategory);
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(lowerQuery);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleShortcutIntent(intent);
    }

    private void handleShortcutIntent(Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (AnnapurnaApp.ACTION_SHORTCUT_ADD_RECIPE.equals(action)) {
            intent.setAction(null);
            ShortcutManagerCompat.reportShortcutUsed(this, "add_recipe");
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        } else if (AnnapurnaApp.ACTION_SHORTCUT_GROCERY.equals(action)) {
            intent.setAction(null);
            ShortcutManagerCompat.reportShortcutUsed(this, "grocery_list");
            startActivity(new Intent(MainActivity.this, GroceryListActivity.class));
        }
    }

    private void updateRecipeListVisibility(List<RecipeEntity> recipes) {
        if (recipes == null || recipes.isEmpty()) {
            binding.rvRecipes.setVisibility(View.GONE);
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            boolean hasAnyRecipes = !fullRecipeList.isEmpty();
            binding.txtEmptyTitle.setText(hasAnyRecipes ? R.string.empty_filtered_title : R.string.empty_recipes_title);
            binding.txtEmptySubtitle.setText(hasAnyRecipes ? R.string.empty_filtered_subtitle : R.string.empty_recipes_subtitle);
            binding.btnEmptyAddRecipe.setVisibility(hasAnyRecipes ? View.GONE : View.VISIBLE);
            binding.btnClearFilters.setVisibility(hasAnyRecipes ? View.VISIBLE : View.GONE);
        } else {
            binding.rvRecipes.setVisibility(View.VISIBLE);
            binding.layoutEmptyState.setVisibility(View.GONE);
        }
    }
}
