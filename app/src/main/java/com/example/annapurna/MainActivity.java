// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends BaseActivity {

    private static final int SORT_NEWEST = 0;
    private static final int SORT_AZ = 1;
    private static final int SORT_QUICKEST = 2;
    private static final int SORT_FAVORITES = 3;

    private TextView txtGreetingHeader;
    private TextView txtEmptyTitle;
    private TextView txtEmptySubtitle;
    private MaterialButton btnEmptyAddRecipe;
    private MaterialButton btnClearFilters;
    private ChipGroup chipGroupCategories;
    private EditText etSearch;
    private RecyclerView rvRecipes;
    private LinearLayout layoutEmptyState;

    private RecipeViewModel recipeViewModel;
    private RecipeAdapter recipeAdapter;
    private List<RecipeEntity> fullRecipeList = new ArrayList<>();
    private String selectedCategory = "ALL";
    private int currentSortMode = SORT_NEWEST;

    @Override
    protected void onBeforeCreate() {
        SplashScreen.installSplashScreen(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        handleShortcutIntent(getIntent());

        txtGreetingHeader = findViewById(R.id.txtGreetingHeader);
        etSearch = findViewById(R.id.etSearch);
        ImageButton btnSortRecipes = findViewById(R.id.btnSortRecipes);
        rvRecipes = findViewById(R.id.rvRecipes);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        txtEmptyTitle = findViewById(R.id.txtEmptyTitle);
        txtEmptySubtitle = findViewById(R.id.txtEmptySubtitle);
        btnEmptyAddRecipe = findViewById(R.id.btnEmptyAddRecipe);
        btnClearFilters = findViewById(R.id.btnClearFilters);
        FloatingActionButton fabAddRecipe = findViewById(R.id.fabAddRecipe);
        FloatingActionButton fabSettings = findViewById(R.id.fabSettings);
        ImageView btnGrocery = findViewById(R.id.btnGrocery);
        ImageView btnMealPlanner = findViewById(R.id.btnMealPlanner);

        currentSortMode = ThemeHelper.getSavedSortMode(this);

        rvRecipes.setLayoutManager(new LinearLayoutManager(this));
        recipeAdapter = new RecipeAdapter(new RecipeAdapter.OnRecipeClickListener() {
            @Override
            public void onRecipeClick(RecipeEntity recipe) {
                Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
                intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteToggle(RecipeEntity recipe) {
                if (recipeViewModel != null) {
                    recipeViewModel.toggleFavorite(recipe.getId(), recipe.isFavorite());
                }
            }
        });
        rvRecipes.setAdapter(recipeAdapter);

        // Observe LiveData from Room via ViewModel (no manual thread/onResume reload needed)
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        recipeViewModel.getAllRecipes().observe(this, recipes -> {
            fullRecipeList = recipes != null ? recipes : new ArrayList<>();
            filterRecipes(etSearch.getText() != null ? etSearch.getText().toString() : "");
        });

        if (btnClearFilters != null) {
            btnClearFilters.setOnClickListener(v -> {
                if (etSearch != null) etSearch.setText("");
                selectedCategory = "ALL";
                if (chipGroupCategories != null) chipGroupCategories.check(R.id.chipAll);
                filterRecipes("");
            });
        }

        if (btnSortRecipes != null) {
            btnSortRecipes.setOnClickListener(this::showSortMenu);
        }

        fabAddRecipe.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, "add_recipe");
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });
        btnEmptyAddRecipe.setOnClickListener(v -> {
            ShortcutManagerCompat.reportShortcutUsed(this, "add_recipe");
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });
        if (fabSettings != null) {
            fabSettings.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        }
        if (btnGrocery != null) {
            btnGrocery.setOnClickListener(v -> {
                ShortcutManagerCompat.reportShortcutUsed(this, "grocery_list");
                startActivity(new Intent(MainActivity.this, GroceryListActivity.class));
            });
        }
        if (btnMealPlanner != null) {
            btnMealPlanner.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MealPlannerActivity.class)));
        }

        ImageView btnThemeToggle = findViewById(R.id.btnThemeToggle);
        if (btnThemeToggle != null) {
            btnThemeToggle.setOnClickListener(v -> {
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
        }

        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        if (chipGroupCategories != null) {
            chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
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
                filterRecipes(etSearch.getText() != null ? etSearch.getText().toString() : "");
            });
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRecipes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showSortMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, SORT_NEWEST, 0, R.string.sort_newest);
        popup.getMenu().add(0, SORT_AZ, 1, R.string.sort_az);
        popup.getMenu().add(0, SORT_QUICKEST, 2, R.string.sort_quickest);
        popup.getMenu().add(0, SORT_FAVORITES, 3, R.string.sort_favorites);
        popup.setOnMenuItemClickListener(item -> {
            currentSortMode = item.getItemId();
            ThemeHelper.saveSortMode(this, currentSortMode);
            filterRecipes(etSearch.getText() != null ? etSearch.getText().toString() : "");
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

        txtGreetingHeader.setText(getString(R.string.greeting_chef, greeting));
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
            rvRecipes.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            boolean hasAnyRecipes = !fullRecipeList.isEmpty();
            if (txtEmptyTitle != null) {
                txtEmptyTitle.setText(hasAnyRecipes ? R.string.empty_filtered_title : R.string.empty_recipes_title);
            }
            if (txtEmptySubtitle != null) {
                txtEmptySubtitle.setText(hasAnyRecipes ? R.string.empty_filtered_subtitle : R.string.empty_recipes_subtitle);
            }
            if (btnEmptyAddRecipe != null) {
                btnEmptyAddRecipe.setVisibility(hasAnyRecipes ? View.GONE : View.VISIBLE);
            }
            if (btnClearFilters != null) {
                btnClearFilters.setVisibility(hasAnyRecipes ? View.VISIBLE : View.GONE);
            }
        } else {
            rvRecipes.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }
}
