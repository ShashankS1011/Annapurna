// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Application;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
public class MainActivityClearFiltersTest {

    private AppDatabase db;

    private static void runOffMainThread(Runnable work) throws InterruptedException {
        Thread thread = new Thread(work);
        thread.start();
        thread.join(5000);
    }

    private static void awaitCondition(BooleanSupplier condition, String failureMessage)
            throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(25);
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue(failureMessage, condition.getAsBoolean());
    }

    @Before
    public void setUp() throws InterruptedException {
        Application app = RuntimeEnvironment.getApplication();
        db = AppDatabase.getInstance(app);
        runOffMainThread(db::clearAllTables);
    }

    @After
    public void tearDown() throws InterruptedException {
        runOffMainThread(db::clearAllTables);
    }

    @Test
    public void firstRunEmptyState_keepsAddButtonAndHidesClearFilters() throws InterruptedException {
        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class)) {
            MainActivity activity = controller.setup().get();
            View emptyState = activity.findViewById(R.id.layoutEmptyState);
            View btnAdd = activity.findViewById(R.id.fabAddRecipe);
            View btnClear = activity.findViewById(R.id.txtActiveFilterBadge);
            TextView title = activity.findViewById(R.id.txtEmptyTitle);

            awaitCondition(
                    () -> emptyState.getVisibility() == View.VISIBLE,
                    "Expected empty state to become visible on first run"
            );

            assertEquals(View.VISIBLE, btnAdd.getVisibility());
            assertEquals(View.GONE, btnClear.getVisibility());
            assertEquals(activity.getString(R.string.empty_recipes_title), title.getText().toString());
        }
    }

    @Test
    public void filteredEmptyState_showsClearActionAndRestoresAllFiltersInOneTap()
            throws InterruptedException {
        runOffMainThread(() -> {
            RecipeEntity dal = new RecipeEntity("Dal Tadka", "Dadi", "Main Course", "");
            db.recipeDao().insertRecipe(dal);
            db.recipeLabelDao().insertLabel(new RecipeLabelEntity("Festive"));
        });

        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class)) {
            MainActivity activity = controller.setup().get();
            RecyclerView rvRecipes = activity.findViewById(R.id.rvRecipes);
            View emptyState = activity.findViewById(R.id.layoutEmptyState);
            View btnAdd = activity.findViewById(R.id.fabAddRecipe);
            View btnClear = activity.findViewById(R.id.txtActiveFilterBadge);
            EditText etSearch = activity.findViewById(R.id.etSearch);
            ChipGroup chipGroupCategories = activity.findViewById(R.id.chipGroupCategories);
            ChipGroup chipGroupLabels = activity.findViewById(R.id.chipGroupLabels);
            TextView title = activity.findViewById(R.id.txtEmptyTitle);

            awaitCondition(
                    () -> rvRecipes.getAdapter() != null
                            && rvRecipes.getAdapter().getItemCount() == 1
                            && chipGroupLabels.getChildCount() == 2,
                    "Expected recipe and label chips to load"
            );

            // Apply search + category + label filters that match zero recipes.
            etSearch.setText("nonexistent");
            chipGroupCategories.check(R.id.chipBreakfast);
            chipGroupLabels.getChildAt(1).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertEquals(View.GONE, rvRecipes.getVisibility());
            assertEquals(View.VISIBLE, emptyState.getVisibility());
            assertEquals(View.VISIBLE, btnAdd.getVisibility());
            assertEquals(View.VISIBLE, btnClear.getVisibility());
            assertEquals(activity.getString(R.string.empty_filtered_title), title.getText().toString());
            assertEquals(activity.getString(R.string.action_clear_filters),
                    btnClear.getContentDescription());

            // One tap restores search, category, label filter, and full list.
            btnClear.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertEquals("", etSearch.getText().toString());
            assertEquals(R.id.chipAll, chipGroupCategories.getCheckedChipId());
            assertTrue(((Chip) chipGroupLabels.getChildAt(0)).isChecked());
            assertEquals(View.VISIBLE, rvRecipes.getVisibility());
            assertEquals(View.GONE, emptyState.getVisibility());
            assertEquals(1, rvRecipes.getAdapter().getItemCount());
        }
    }

    @Test
    public void clearSearch_afterImeSearch_refocusesAndKeepsCategory() throws InterruptedException {
        runOffMainThread(() -> {
            db.recipeDao().insertRecipe(new RecipeEntity("Poha", "Dadi", "Breakfast", ""));
            db.recipeDao().insertRecipe(new RecipeEntity("Dal", "Dadi", "Main Course", ""));
        });

        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class)) {
            MainActivity activity = controller.setup().get();
            RecyclerView recipes = activity.findViewById(R.id.rvRecipes);
            EditText search = activity.findViewById(R.id.etSearch);
            View clear = activity.findViewById(R.id.btnClearSearch);
            ChipGroup categories = activity.findViewById(R.id.chipGroupCategories);
            awaitCondition(() -> recipes.getAdapter() != null && recipes.getAdapter().getItemCount() == 2,
                    "Expected both recipes to load");

            categories.check(R.id.chipBreakfast);
            search.requestFocus();
            search.setText("missing");
            search.onEditorAction(EditorInfo.IME_ACTION_SEARCH);
            assertEquals(View.VISIBLE, clear.getVisibility());
            assertEquals(View.GONE, recipes.getVisibility());

            clear.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertTrue(search.hasFocus());
            assertEquals("", search.getText().toString());
            assertEquals(View.GONE, clear.getVisibility());
            assertEquals(R.id.chipBreakfast, categories.getCheckedChipId());
            assertEquals(View.VISIBLE, recipes.getVisibility());
            awaitCondition(() -> recipes.getAdapter().getItemCount() == 1,
                    "Only the breakfast recipe should return");
        }
    }
}
