// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class MealPlannerActivity extends BaseActivity {

    private static final String[] CANONICAL_DAYS = new String[]{
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    private TextView tvSelectedDayHeader;
    private TextView tvDailyNutritionSummary;

    private TextView tvBreakfastRecipeName;
    private MaterialButton btnPlanBreakfast;
    private MaterialCardView cardBreakfast;

    private TextView tvLunchRecipeName;
    private MaterialButton btnPlanLunch;
    private MaterialCardView cardLunch;

    private TextView tvSnacksRecipeName;
    private MaterialButton btnPlanSnacks;
    private MaterialCardView cardSnacks;

    private TextView tvDinnerRecipeName;
    private MaterialButton btnPlanDinner;
    private MaterialCardView cardDinner;

    private String currentDay = "Monday";
    private AppDatabase db;
    private ExecutorService diskExecutor;
    private final Map<String, MealPlanEntity> currentDayPlans = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_planner);

        db = AppDatabase.getInstance(getApplicationContext());
        diskExecutor = ((AnnapurnaApp) getApplication()).getDiskIOExecutor();

        ImageView btnBack = findViewById(R.id.btnMealPlannerBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ChipGroup cgDaysOfWeek = findViewById(R.id.cgDaysOfWeek);
        tvSelectedDayHeader = findViewById(R.id.tvSelectedDayHeader);

        cardBreakfast = findViewById(R.id.cardBreakfast);
        tvBreakfastRecipeName = findViewById(R.id.tvBreakfastRecipeName);
        btnPlanBreakfast = findViewById(R.id.btnPlanBreakfast);

        cardLunch = findViewById(R.id.cardLunch);
        tvLunchRecipeName = findViewById(R.id.tvLunchRecipeName);
        btnPlanLunch = findViewById(R.id.btnPlanLunch);

        cardSnacks = findViewById(R.id.cardSnacks);
        tvSnacksRecipeName = findViewById(R.id.tvSnacksRecipeName);
        btnPlanSnacks = findViewById(R.id.btnPlanSnacks);

        cardDinner = findViewById(R.id.cardDinner);
        tvDinnerRecipeName = findViewById(R.id.tvDinnerRecipeName);
        btnPlanDinner = findViewById(R.id.btnPlanDinner);

        MaterialButton btnGenerateGroceryList = findViewById(R.id.btnGenerateGroceryList);
        MaterialButton btnShareMealPlan = findViewById(R.id.btnShareMealPlan);
        MaterialButton btnClearWeek = findViewById(R.id.btnClearWeek);
        tvDailyNutritionSummary = findViewById(R.id.tvDailyNutritionSummary);

        currentDay = getTodayCanonicalDay();
        tvSelectedDayHeader.setText(getString(R.string.day_meal_schedule, localizeDay(currentDay)));
        selectChipForDay(cgDaysOfWeek, currentDay);
        setupDaySelector(cgDaysOfWeek);
        setupSlotListeners();

        if (btnGenerateGroceryList != null) {
            btnGenerateGroceryList.setOnClickListener(v -> generateGroceryListFromWeekPlan());
        }

        if (btnShareMealPlan != null) {
            btnShareMealPlan.setOnClickListener(v -> shareWeeklyMealPlan());
        }

        if (btnClearWeek != null) {
            btnClearWeek.setOnClickListener(v -> confirmClearWeek());
        }
    }

    private String getTodayCanonicalDay() {
        switch (Calendar.getInstance(Locale.US).get(Calendar.DAY_OF_WEEK)) {
            case Calendar.TUESDAY:
                return "Tuesday";
            case Calendar.WEDNESDAY:
                return "Wednesday";
            case Calendar.THURSDAY:
                return "Thursday";
            case Calendar.FRIDAY:
                return "Friday";
            case Calendar.SATURDAY:
                return "Saturday";
            case Calendar.SUNDAY:
                return "Sunday";
            case Calendar.MONDAY:
            default:
                return "Monday";
        }
    }

    private void selectChipForDay(ChipGroup cgDaysOfWeek, String day) {
        if (cgDaysOfWeek == null) return;
        if ("Tuesday".equals(day)) cgDaysOfWeek.check(R.id.chipTuesday);
        else if ("Wednesday".equals(day)) cgDaysOfWeek.check(R.id.chipWednesday);
        else if ("Thursday".equals(day)) cgDaysOfWeek.check(R.id.chipThursday);
        else if ("Friday".equals(day)) cgDaysOfWeek.check(R.id.chipFriday);
        else if ("Saturday".equals(day)) cgDaysOfWeek.check(R.id.chipSaturday);
        else if ("Sunday".equals(day)) cgDaysOfWeek.check(R.id.chipSunday);
        else cgDaysOfWeek.check(R.id.chipMonday);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMealPlansForDay(currentDay);
    }

    private void setupDaySelector(ChipGroup cgDaysOfWeek) {
        if (cgDaysOfWeek == null) return;

        cgDaysOfWeek.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? View.NO_ID : checkedIds.get(0);
            if (checkedId == R.id.chipMonday) currentDay = "Monday";
            else if (checkedId == R.id.chipTuesday) currentDay = "Tuesday";
            else if (checkedId == R.id.chipWednesday) currentDay = "Wednesday";
            else if (checkedId == R.id.chipThursday) currentDay = "Thursday";
            else if (checkedId == R.id.chipFriday) currentDay = "Friday";
            else if (checkedId == R.id.chipSaturday) currentDay = "Saturday";
            else if (checkedId == R.id.chipSunday) currentDay = "Sunday";

            tvSelectedDayHeader.setText(getString(R.string.day_meal_schedule, localizeDay(currentDay)));
            loadMealPlansForDay(currentDay);
        });
    }

    private void setupSlotListeners() {
        btnPlanBreakfast.setOnClickListener(v -> openRecipePickerDialog("Breakfast"));
        btnPlanLunch.setOnClickListener(v -> openRecipePickerDialog("Lunch"));
        btnPlanSnacks.setOnClickListener(v -> openRecipePickerDialog("Snacks"));
        btnPlanDinner.setOnClickListener(v -> openRecipePickerDialog("Dinner"));

        if (cardBreakfast != null) {
            cardBreakfast.setOnClickListener(v -> openPlannedRecipe("Breakfast"));
            cardBreakfast.setOnLongClickListener(v -> confirmClearSingleSlot("Breakfast"));
        }
        if (cardLunch != null) {
            cardLunch.setOnClickListener(v -> openPlannedRecipe("Lunch"));
            cardLunch.setOnLongClickListener(v -> confirmClearSingleSlot("Lunch"));
        }
        if (cardSnacks != null) {
            cardSnacks.setOnClickListener(v -> openPlannedRecipe("Snacks"));
            cardSnacks.setOnLongClickListener(v -> confirmClearSingleSlot("Snacks"));
        }
        if (cardDinner != null) {
            cardDinner.setOnClickListener(v -> openPlannedRecipe("Dinner"));
            cardDinner.setOnLongClickListener(v -> confirmClearSingleSlot("Dinner"));
        }
    }

    private boolean confirmClearSingleSlot(String mealType) {
        MealPlanEntity plan = currentDayPlans.get(mealType);
        if (plan == null || plan.getRecipeId() <= 0) {
            return false;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_clear_meal_plan)
                .setMessage(getString(R.string.dialog_clear_slot_message, localizeDay(currentDay), localizeMealType(mealType)))
                .setPositiveButton(R.string.action_remove, (d, w) -> clearMealSlot(currentDay, mealType))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
        return true;
    }

    private void confirmClearWeek() {
        diskExecutor.execute(() -> {
            List<MealPlanEntity> all = db.mealPlanDao().getAllMealPlansList();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (all.isEmpty()) {
                    Toast.makeText(this, R.string.toast_no_meals_planned_week, Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_clear_week_title)
                        .setMessage(R.string.dialog_clear_week_message)
                        .setPositiveButton(R.string.action_clear_week, (d, w) -> diskExecutor.execute(() -> {
                            db.mealPlanDao().clearAllMealPlans();
                            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    Toast.makeText(this, R.string.toast_week_cleared, Toast.LENGTH_SHORT).show();
                                    loadMealPlansForDay(currentDay);
                                }
                            });
                        }))
                        .setNegativeButton(R.string.action_cancel, null)
                        .show();
            });
        });
    }

    private void openPlannedRecipe(String mealType) {
        MealPlanEntity plan = currentDayPlans.get(mealType);
        if (plan == null || plan.getRecipeId() <= 0) {
            openRecipePickerDialog(mealType);
            return;
        }
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, plan.getRecipeId());
        startActivity(intent);
    }

    private void loadMealPlansForDay(String day) {
        diskExecutor.execute(() -> {
            List<MealPlanEntity> plans = db.mealPlanDao().getMealPlansForDay(day);
            Map<String, MealPlanEntity> planMap = new HashMap<>();
            int totalCal = 0, totalProt = 0, totalCarb = 0, totalFat = 0;

            for (MealPlanEntity p : plans) {
                planMap.put(p.getMealType(), p);
                RecipeEntity r = db.recipeDao().getRecipeByIdDirect(p.getRecipeId());
                if (r != null) {
                    totalCal += safeParseInt(r.getCalories());
                    totalProt += safeParseInt(r.getProtein());
                    totalCarb += safeParseInt(r.getCarbs());
                    totalFat += safeParseInt(r.getFats());
                }
            }

            final String summary = getString(
                    R.string.daily_nutrition_format,
                    String.valueOf(totalCal),
                    String.valueOf(totalProt),
                    String.valueOf(totalCarb),
                    String.valueOf(totalFat)
            );

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                currentDayPlans.clear();
                currentDayPlans.putAll(planMap);

                updateSlotUI("Breakfast", tvBreakfastRecipeName, btnPlanBreakfast);
                updateSlotUI("Lunch", tvLunchRecipeName, btnPlanLunch);
                updateSlotUI("Snacks", tvSnacksRecipeName, btnPlanSnacks);
                updateSlotUI("Dinner", tvDinnerRecipeName, btnPlanDinner);

                if (tvDailyNutritionSummary != null) {
                    tvDailyNutritionSummary.setText(summary);
                }
            });
        });
    }

    private int safeParseInt(String val) {
        if (val == null || val.trim().isEmpty()) return 0;
        try {
            return (int) Math.round(Double.parseDouble(val.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void updateSlotUI(String mealType, TextView tvRecipeName, MaterialButton btnPlan) {
        MealPlanEntity plan = currentDayPlans.get(mealType);
        if (plan != null && plan.getRecipeName() != null && !plan.getRecipeName().isEmpty()) {
            tvRecipeName.setText(plan.getRecipeName());
            tvRecipeName.setTextColor(ThemeHelper.resolveColorAttr(this, R.attr.kitchenTextMain));
            btnPlan.setText(R.string.action_change);
        } else {
            tvRecipeName.setText(R.string.label_no_meal_planned);
            tvRecipeName.setTextColor(ThemeHelper.resolveColorAttr(this, R.attr.kitchenTextSecondary));
            btnPlan.setText(R.string.action_plan_plus);
        }
    }

    private void openRecipePickerDialog(String mealType) {
        diskExecutor.execute(() -> {
            List<RecipeEntity> recipes = db.recipeDao().getAllRecipesList();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (recipes.isEmpty()) {
                    Toast.makeText(this, R.string.toast_no_recipes_add_first, Toast.LENGTH_SHORT).show();
                    return;
                }

                List<String> recipeOptions = new ArrayList<>();
                recipeOptions.add(getString(R.string.action_clear_meal_plan));
                for (RecipeEntity r : recipes) {
                    recipeOptions.add(r.getName() + " (" + RecipeAdapter.localizeCategory(this, r.getCategory()) + ")");
                }

                CharSequence[] items = recipeOptions.toArray(new CharSequence[0]);

                new AlertDialog.Builder(this)
                        .setTitle(getString(R.string.dialog_select_recipe_slot, localizeDay(currentDay), localizeMealType(mealType)))
                        .setItems(items, (dialog, which) -> {
                            if (which == 0) {
                                clearMealSlot(currentDay, mealType);
                            } else {
                                RecipeEntity selectedRecipe = recipes.get(which - 1);
                                assignRecipeToSlot(currentDay, mealType, selectedRecipe);
                            }
                        })
                        .setNegativeButton(R.string.action_cancel, null)
                        .show();
            });
        });
    }

    private void assignRecipeToSlot(String day, String mealType, RecipeEntity recipe) {
        diskExecutor.execute(() -> {
            MealPlanEntity plan = new MealPlanEntity(day, mealType, recipe.getId(), recipe.getName());
            db.mealPlanDao().insertOrUpdateMealPlan(plan);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            getString(R.string.toast_meal_planned, recipe.getName(), localizeDay(day), localizeMealType(mealType)),
                            Toast.LENGTH_SHORT).show();
                    loadMealPlansForDay(day);
                }
            });
        });
    }

    private void clearMealSlot(String day, String mealType) {
        diskExecutor.execute(() -> {
            db.mealPlanDao().deleteMealPlan(day, mealType);
            TodayMealWidgetProvider.sendRefreshBroadcast(getApplicationContext());
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            getString(R.string.toast_meal_cleared, localizeDay(day), localizeMealType(mealType)),
                            Toast.LENGTH_SHORT).show();
                    loadMealPlansForDay(day);
                }
            });
        });
    }

    private void generateGroceryListFromWeekPlan() {
        diskExecutor.execute(() -> {
            List<MealPlanEntity> allPlans = db.mealPlanDao().getAllMealPlansList();
            if (allPlans.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_no_meals_planned_week, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            Set<String> existingKeys = new HashSet<>();
            for (GroceryItemEntity g : db.groceryDao().getAllGroceryItemsList()) {
                if (!g.isPurchased() && g.getName() != null) {
                    existingKeys.add(g.getName().trim().toLowerCase(Locale.ROOT));
                }
            }

            List<GroceryItemEntity> itemsToAdd = new ArrayList<>();
            for (MealPlanEntity plan : allPlans) {
                RecipeEntity r = db.recipeDao().getRecipeByIdDirect(plan.getRecipeId());
                if (r != null && r.getIngredients() != null && !r.getIngredients().trim().isEmpty()) {
                    String[] lines = r.getIngredients().split("\n|,");
                    for (String line : lines) {
                        String clean = line.trim().replaceAll("^[•\\-\\*]\\s*", "");
                        if (!clean.isEmpty() && existingKeys.add(clean.toLowerCase(Locale.ROOT))) {
                            itemsToAdd.add(new GroceryItemEntity(clean, plan.getRecipeName() + " (" + localizeDay(plan.getDayOfWeek()) + ")"));
                        }
                    }
                }
            }

            if (!itemsToAdd.isEmpty()) {
                db.groceryDao().insertGroceryItems(itemsToAdd);
            }

            final int addedCount = itemsToAdd.size();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                String message = getResources().getQuantityString(
                        R.plurals.dialog_grocery_generated_plurals, addedCount, addedCount);
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_grocery_generated_title)
                        .setMessage(message)
                        .setPositiveButton(R.string.action_view_grocery_list, (dialog, which) ->
                                startActivity(new Intent(this, GroceryListActivity.class)))
                        .setNegativeButton(R.string.action_ok, null)
                        .show();
            });
        });
    }

    private void shareWeeklyMealPlan() {
        diskExecutor.execute(() -> {
            List<MealPlanEntity> plans = db.mealPlanDao().getAllMealPlansList();
            if (plans.isEmpty()) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, R.string.toast_no_meals_to_share, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("*").append(getString(R.string.title_meal_planner)).append("*\n\n");

            for (String d : CANONICAL_DAYS) {
                sb.append("*").append(localizeDay(d)).append("*\n");
                boolean hasAny = false;
                for (MealPlanEntity p : plans) {
                    if (d.equalsIgnoreCase(p.getDayOfWeek())) {
                        sb.append(" • ").append(localizeMealType(p.getMealType())).append(": ")
                                .append(p.getRecipeName()).append("\n");
                        hasAny = true;
                    }
                }
                if (!hasAny) {
                    sb.append(" • ").append(getString(R.string.label_flexible_rest)).append("\n");
                }
                sb.append("\n");
            }

            sb.append(getString(R.string.share_meal_plan_footer));

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
                startActivity(Intent.createChooser(shareIntent, getString(R.string.share_meal_plan_chooser)));
            });
        });
    }

    private String localizeDay(String canonicalDay) {
        if ("Monday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_monday);
        if ("Tuesday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_tuesday);
        if ("Wednesday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_wednesday);
        if ("Thursday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_thursday);
        if ("Friday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_friday);
        if ("Saturday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_saturday);
        if ("Sunday".equalsIgnoreCase(canonicalDay)) return getString(R.string.day_sunday);
        return canonicalDay;
    }

    private String localizeMealType(String canonicalMeal) {
        if ("Breakfast".equalsIgnoreCase(canonicalMeal)) return getString(R.string.meal_breakfast);
        if ("Lunch".equalsIgnoreCase(canonicalMeal)) return getString(R.string.meal_lunch);
        if ("Snacks".equalsIgnoreCase(canonicalMeal)) return getString(R.string.meal_snacks);
        if ("Dinner".equalsIgnoreCase(canonicalMeal)) return getString(R.string.meal_dinner);
        return canonicalMeal;
    }
}
