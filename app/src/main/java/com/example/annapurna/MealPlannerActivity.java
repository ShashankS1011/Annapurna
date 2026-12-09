package com.example.annapurna;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class MealPlannerActivity extends BaseActivity {

    private TextView tvSelectedDayHeader;
    private TextView tvDailyNutritionSummary;

    private TextView tvBreakfastRecipeName;
    private MaterialButton btnPlanBreakfast;

    private TextView tvLunchRecipeName;
    private MaterialButton btnPlanLunch;

    private TextView tvSnacksRecipeName;
    private MaterialButton btnPlanSnacks;

    private TextView tvDinnerRecipeName;
    private MaterialButton btnPlanDinner;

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

        tvBreakfastRecipeName = findViewById(R.id.tvBreakfastRecipeName);
        btnPlanBreakfast = findViewById(R.id.btnPlanBreakfast);

        tvLunchRecipeName = findViewById(R.id.tvLunchRecipeName);
        btnPlanLunch = findViewById(R.id.btnPlanLunch);

        tvSnacksRecipeName = findViewById(R.id.tvSnacksRecipeName);
        btnPlanSnacks = findViewById(R.id.btnPlanSnacks);

        tvDinnerRecipeName = findViewById(R.id.tvDinnerRecipeName);
        btnPlanDinner = findViewById(R.id.btnPlanDinner);

        MaterialButton btnGenerateGroceryList = findViewById(R.id.btnGenerateGroceryList);
        MaterialButton btnShareMealPlan = findViewById(R.id.btnShareMealPlan);
        tvDailyNutritionSummary = findViewById(R.id.tvDailyNutritionSummary);

        setupDaySelector(cgDaysOfWeek);
        setupSlotListeners();

        if (btnGenerateGroceryList != null) {
            btnGenerateGroceryList.setOnClickListener(v -> generateGroceryListFromWeekPlan());
        }

        if (btnShareMealPlan != null) {
            btnShareMealPlan.setOnClickListener(v -> shareWeeklyMealPlan());
        }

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

            tvSelectedDayHeader.setText(getString(R.string.day_meal_schedule, currentDay));
            loadMealPlansForDay(currentDay);
        });
    }

    private void setupSlotListeners() {
        btnPlanBreakfast.setOnClickListener(v -> openRecipePickerDialog("Breakfast"));
        btnPlanLunch.setOnClickListener(v -> openRecipePickerDialog("Lunch"));
        btnPlanSnacks.setOnClickListener(v -> openRecipePickerDialog("Snacks"));
        btnPlanDinner.setOnClickListener(v -> openRecipePickerDialog("Dinner"));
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

            final String summary = getString(R.string.daily_nutrition_format, totalCal, totalProt, totalCarb, totalFat);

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
                    recipeOptions.add(r.getName() + " (" + r.getCategory() + ")");
                }

                CharSequence[] items = recipeOptions.toArray(new CharSequence[0]);

                new AlertDialog.Builder(this)
                        .setTitle(getString(R.string.dialog_select_recipe_slot, currentDay, mealType))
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
                            getString(R.string.toast_meal_planned, recipe.getName(), day, mealType),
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
                            getString(R.string.toast_meal_cleared, day, mealType),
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

            List<GroceryItemEntity> itemsToAdd = new ArrayList<>();
            int count = 0;

            for (MealPlanEntity plan : allPlans) {
                RecipeEntity r = db.recipeDao().getRecipeByIdDirect(plan.getRecipeId());
                if (r != null && r.getIngredients() != null && !r.getIngredients().trim().isEmpty()) {
                    String[] lines = r.getIngredients().split("\n|,");
                    for (String line : lines) {
                        String clean = line.trim().replaceAll("^[•\\-\\*]\\s*", "");
                        if (!clean.isEmpty()) {
                            itemsToAdd.add(new GroceryItemEntity(clean, plan.getRecipeName() + " (" + plan.getDayOfWeek() + ")"));
                            count++;
                        }
                    }
                }
            }

            if (!itemsToAdd.isEmpty()) {
                db.groceryDao().insertGroceryItems(itemsToAdd);
            }

            final int addedCount = count;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_grocery_generated_title)
                        .setMessage(getString(R.string.dialog_grocery_generated_message, addedCount))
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
            sb.append("📅 *").append(getString(R.string.title_meal_planner)).append("*\n\n");

            String[] days = new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
            for (String d : days) {
                sb.append("*").append(d).append("*\n");
                boolean hasAny = false;
                for (MealPlanEntity p : plans) {
                    if (d.equalsIgnoreCase(p.getDayOfWeek())) {
                        sb.append(" • ").append(p.getMealType()).append(": ").append(p.getRecipeName()).append("\n");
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
}
