// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Dialog helper providing ICS calendar export, weekly macro adherence summary,
 * and day shifting inside {@link MealPlannerActivity}.
 */
public final class MealPlannerToolsDialogHelper {

    public interface ShiftWeekCallback {
        void onPlanShifted(List<MealPlanEntity> shiftedPlans);
    }

    private MealPlannerToolsDialogHelper() {
    }

    public static void showMenu(
            Activity activity,
            List<MealPlanEntity> allPlans,
            List<RecipeEntity> allRecipes,
            ShiftWeekCallback shiftCallback) {
        if (activity == null) return;
        CharSequence[] options = new CharSequence[] {
                activity.getString(R.string.planner_tools_opt_ics_share),
                activity.getString(R.string.planner_tools_opt_macros),
                activity.getString(R.string.planner_tools_opt_shift_day),
                activity.getString(R.string.smart_lab_title),
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.planner_tools_title)
                .setItems(options, (d, which) -> {
                    switch (which) {
                        case 0:
                            exportAndShareIcs(activity, allPlans);
                            break;
                        case 1:
                            showMacroAdherenceDialog(activity, allPlans, allRecipes);
                            break;
                        case 2:
                            if (allPlans == null || allPlans.isEmpty()) {
                                Toast.makeText(activity, R.string.toast_no_meals_planned_week, Toast.LENGTH_SHORT).show();
                            } else {
                                List<MealPlanEntity> shifted =
                                        HouseholdPlannerAndAutomationUtil.shiftMealPlanDays(allPlans, 1);
                                shiftCallback.onPlanShifted(shifted);
                            }
                            break;
                        case 3:
                            SmartLabDialogHelper.showPlannerSmartMenu(
                                    activity, allPlans, allRecipes, new java.util.ArrayList<>());
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void exportAndShareIcs(Activity activity, List<MealPlanEntity> allPlans) {
        if (activity == null || allPlans == null || allPlans.isEmpty()) {
            if (activity != null) {
                Toast.makeText(activity, R.string.toast_no_meals_planned_week, Toast.LENGTH_SHORT).show();
            }
            return;
        }
        Calendar today = Calendar.getInstance();
        String ics = HouseholdPlannerAndAutomationUtil.buildMealPlanIcs(
                allPlans,
                activity.getString(R.string.app_name),
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH) + 1,
                today.get(Calendar.DAY_OF_MONTH));
        try {
            File dir = new File(activity.getCacheDir(), "shared_bundles");
            if (!dir.exists() && !dir.mkdirs()) {
                Toast.makeText(activity, R.string.planner_tools_ics_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            File out = new File(dir, "annapurna_meal_plan.ics");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(ics.getBytes(StandardCharsets.UTF_8));
            }
            Uri uri = FileProvider.getUriForFile(
                    activity, activity.getPackageName() + ".fileprovider", out);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/calendar");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(
                    send, activity.getString(R.string.planner_tools_opt_ics_share)));
        } catch (Exception e) {
            AppLog.warn("PlannerIcs", "Failed exporting ICS calendar file", e);
            Toast.makeText(activity, R.string.planner_tools_ics_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private static void showMacroAdherenceDialog(
            Activity activity, List<MealPlanEntity> allPlans, List<RecipeEntity> allRecipes) {
        if (allPlans == null || allPlans.isEmpty()) {
            Toast.makeText(activity, R.string.toast_no_meals_planned_week, Toast.LENGTH_SHORT).show();
            return;
        }
        java.util.Map<Integer, RecipeEntity> byId = new java.util.HashMap<>();
        if (allRecipes != null) {
            for (RecipeEntity r : allRecipes) {
                if (r != null) byId.put(r.getId(), r);
            }
        }
        MealPlannerNutritionHelper.NutritionTotals totals =
                MealPlannerNutritionHelper.computeTotals(allPlans, byId);
        WellnessNutritionAndGroceryUtil.MacroTargets avgDaily =
                new WellnessNutritionAndGroceryUtil.MacroTargets(
                        totals.calories / 7.0,
                        totals.protein / 7.0,
                        totals.carbs / 7.0,
                        totals.fats / 7.0,
                        totals.fiber / 7.0);
        WellnessNutritionAndGroceryUtil.MacroTargets refTarget =
                new WellnessNutritionAndGroceryUtil.MacroTargets(2000.0, 60.0, 250.0, 65.0, 28.0);
        String adherence = WellnessNutritionAndGroceryUtil.evaluateWeeklyAdherence(avgDaily, refTarget);
        String msg = String.format(Locale.ROOT,
                "Weekly total: %.0f kcal | P %.0fg | C %.0fg | F %.0fg | Fib %.0fg\n\nDaily avg vs 2000 kcal ref:\n%s",
                totals.calories, totals.protein, totals.carbs, totals.fats, totals.fiber, adherence);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.planner_tools_opt_macros)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
