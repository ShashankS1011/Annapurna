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
import java.util.Locale;
import java.util.Map;

public class MealPlannerActivity extends BaseActivity {

    private ChipGroup cgDaysOfWeek;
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

    private MaterialButton btnGenerateGroceryList;
    private MaterialButton btnShareMealPlan;

    private String currentDay = "Monday";
    private AppDatabase db;
    private final Map<String, MealPlanEntity> currentDayPlans = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_planner);

        db = AppDatabase.getInstance(getApplicationContext());

        ImageView btnBack = findViewById(R.id.btnMealPlannerBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        cgDaysOfWeek = findViewById(R.id.cgDaysOfWeek);
        tvSelectedDayHeader = findViewById(R.id.tvSelectedDayHeader);

        tvBreakfastRecipeName = findViewById(R.id.tvBreakfastRecipeName);
        btnPlanBreakfast = findViewById(R.id.btnPlanBreakfast);

        tvLunchRecipeName = findViewById(R.id.tvLunchRecipeName);
        btnPlanLunch = findViewById(R.id.btnPlanLunch);

        tvSnacksRecipeName = findViewById(R.id.tvSnacksRecipeName);
        btnPlanSnacks = findViewById(R.id.btnPlanSnacks);

        tvDinnerRecipeName = findViewById(R.id.tvDinnerRecipeName);
        btnPlanDinner = findViewById(R.id.btnPlanDinner);

        btnGenerateGroceryList = findViewById(R.id.btnGenerateGroceryList);
        btnShareMealPlan = findViewById(R.id.btnShareMealPlan);
        tvDailyNutritionSummary = findViewById(R.id.tvDailyNutritionSummary);

        setupDaySelector();
        setupSlotListeners();

        if (btnGenerateGroceryList != null) {
            btnGenerateGroceryList.setOnClickListener(v -> generateGroceryListFromWeekPlan());
        }

        if (btnShareMealPlan != null) {
            btnShareMealPlan.setOnClickListener(v -> shareWeeklyMealPlan());
        }

        loadMealPlansForDay(currentDay);
    }

    private void setupDaySelector() {
        if (cgDaysOfWeek == null) return;

        cgDaysOfWeek.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipMonday) currentDay = "Monday";
            else if (checkedId == R.id.chipTuesday) currentDay = "Tuesday";
            else if (checkedId == R.id.chipWednesday) currentDay = "Wednesday";
            else if (checkedId == R.id.chipThursday) currentDay = "Thursday";
            else if (checkedId == R.id.chipFriday) currentDay = "Friday";
            else if (checkedId == R.id.chipSaturday) currentDay = "Saturday";
            else if (checkedId == R.id.chipSunday) currentDay = "Sunday";

            tvSelectedDayHeader.setText(currentDay + "'s Meal Schedule");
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
        new Thread(() -> {
            List<MealPlanEntity> plans = db.mealPlanDao().getMealPlansForDay(day);
            Map<String, MealPlanEntity> planMap = new HashMap<>();
            for (MealPlanEntity p : plans) {
                planMap.put(p.getMealType(), p);
            }

            runOnUiThread(() -> {
                currentDayPlans.clear();
                currentDayPlans.putAll(planMap);

                updateSlotUI("Breakfast", tvBreakfastRecipeName, btnPlanBreakfast);
                updateSlotUI("Lunch", tvLunchRecipeName, btnPlanLunch);
                updateSlotUI("Snacks", tvSnacksRecipeName, btnPlanSnacks);
                updateSlotUI("Dinner", tvDinnerRecipeName, btnPlanDinner);

                calculateDailyNutrition(plans);
            });
        }).start();
    }

    private void updateSlotUI(String mealType, TextView tvRecipeName, MaterialButton btnPlan) {
        MealPlanEntity plan = currentDayPlans.get(mealType);
        if (plan != null && plan.getRecipeName() != null && !plan.getRecipeName().isEmpty()) {
            tvRecipeName.setText(plan.getRecipeName());
            tvRecipeName.setTextColor(getResources().getColor(android.R.color.white));
            btnPlan.setText("Change");
        } else {
            tvRecipeName.setText("No meal planned");
            tvRecipeName.setTextColor(getResources().getColor(android.R.color.darker_gray));
            btnPlan.setText("+ Plan");
        }
    }

    private void openRecipePickerDialog(String mealType) {
        new Thread(() -> {
            List<RecipeEntity> recipes = db.recipeDao().getAllRecipesList();
            runOnUiThread(() -> {
                if (recipes.isEmpty()) {
                    Toast.makeText(this, "No recipes found. Add recipes first!", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<String> recipeOptions = new ArrayList<>();
                recipeOptions.add("Clear Meal Plan");
                for (RecipeEntity r : recipes) {
                    recipeOptions.add(r.getName() + " (" + r.getCategory() + ")");
                }

                CharSequence[] items = recipeOptions.toArray(new CharSequence[0]);

                new AlertDialog.Builder(this)
                        .setTitle("Select Recipe for " + currentDay + " " + mealType)
                        .setItems(items, (dialog, which) -> {
                            if (which == 0) {
                                clearMealSlot(currentDay, mealType);
                            } else {
                                RecipeEntity selectedRecipe = recipes.get(which - 1);
                                assignRecipeToSlot(currentDay, mealType, selectedRecipe);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }).start();
    }

    private void assignRecipeToSlot(String day, String mealType, RecipeEntity recipe) {
        new Thread(() -> {
            MealPlanEntity plan = new MealPlanEntity(day, mealType, recipe.getId(), recipe.getName());
            db.mealPlanDao().insertOrUpdateMealPlan(plan);
            runOnUiThread(() -> {
                Toast.makeText(this, "Planned " + recipe.getName() + " for " + day + " " + mealType, Toast.LENGTH_SHORT).show();
                loadMealPlansForDay(day);
            });
        }).start();
    }

    private void clearMealSlot(String day, String mealType) {
        new Thread(() -> {
            db.mealPlanDao().deleteMealPlan(day, mealType);
            runOnUiThread(() -> {
                Toast.makeText(this, "Cleared " + day + " " + mealType, Toast.LENGTH_SHORT).show();
                loadMealPlansForDay(day);
            });
        }).start();
    }

    private void generateGroceryListFromWeekPlan() {
        new Thread(() -> {
            List<MealPlanEntity> allPlans = db.mealPlanDao().getAllMealPlansList();
            if (allPlans.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(this, "No meals planned for the week yet!", Toast.LENGTH_SHORT).show());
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
                new AlertDialog.Builder(this)
                        .setTitle("Grocery List Generated")
                        .setMessage("Added " + addedCount + " ingredient items from your weekly meal plan to the grocery list.")
                        .setPositiveButton("View Grocery List", (dialog, which) -> {
                            Intent intent = new Intent(this, GroceryListActivity.class);
                            startActivity(intent);
                        })
                        .setNegativeButton("OK", null)
                        .show();
            });
        }).start();
    }

    private void calculateDailyNutrition(List<MealPlanEntity> plans) {
        new Thread(() -> {
            int totalCal = 0, totalProt = 0, totalCarb = 0, totalFat = 0;
            for (MealPlanEntity p : plans) {
                RecipeEntity r = db.recipeDao().getRecipeByIdDirect(p.getRecipeId());
                if (r != null) {
                    try { if (r.getCalories() != null) totalCal += Integer.parseInt(r.getCalories().trim()); } catch (Exception ignored) {}
                    try { if (r.getProtein() != null) totalProt += Integer.parseInt(r.getProtein().trim()); } catch (Exception ignored) {}
                    try { if (r.getCarbs() != null) totalCarb += Integer.parseInt(r.getCarbs().trim()); } catch (Exception ignored) {}
                    try { if (r.getFats() != null) totalFat += Integer.parseInt(r.getFats().trim()); } catch (Exception ignored) {}
                }
            }
            final String summary = String.format(Locale.getDefault(),
                    "Calories: %d kcal | Protein: %dg | Carbs: %dg | Fats: %dg",
                    totalCal, totalProt, totalCarb, totalFat);
            runOnUiThread(() -> {
                if (tvDailyNutritionSummary != null) {
                    tvDailyNutritionSummary.setText(summary);
                }
            });
        }).start();
    }

    private void shareWeeklyMealPlan() {
        new Thread(() -> {
            List<MealPlanEntity> plans = db.mealPlanDao().getAllMealPlansList();
            if (plans.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(this, "No meals planned to share", Toast.LENGTH_SHORT).show());
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("📅 *Weekly Meal Schedule*\n\n");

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
                    sb.append(" • Flexible / Rest\n");
                }
                sb.append("\n");
            }

            sb.append("Planned with Annapurna App ❤️");

            runOnUiThread(() -> {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
                startActivity(Intent.createChooser(shareIntent, "Share Weekly Meal Plan via"));
            });
        }).start();
    }
}
