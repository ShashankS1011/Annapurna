// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Activity;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Unified dialog hub wiring all 28 smart offline engines across Recipe Detail,
 * Cooking Mode, Grocery List, Meal Planner, and Vault tools.
 */
public final class SmartLabDialogHelper {

    private SmartLabDialogHelper() {
    }

    public static void showRecipeLabMenu(
            @NonNull Activity activity,
            @NonNull RecipeEntity recipe,
            int currentStepIndex) {
        List<String> steps = RecipeScalerUtil.parseInstructionSteps(
                recipe.getInstructions(), recipe.getCookingNotes());
        String activeStep = (currentStepIndex >= 0 && currentStepIndex < steps.size())
                ? steps.get(currentStepIndex) : "";

        CharSequence[] items = new CharSequence[] {
                activity.getString(R.string.smart_lab_parallel_schedule),
                activity.getString(R.string.smart_lab_env_adjust),
                activity.getString(R.string.smart_lab_heat_doneness),
                activity.getString(R.string.smart_lab_leftover_safety),
                activity.getString(R.string.smart_lab_preheat_guide),
                activity.getString(R.string.smart_lab_satiety_gl),
                activity.getString(R.string.smart_lab_sodium_oil),
                activity.getString(R.string.smart_lab_household_profiles),
                activity.getString(R.string.smart_lab_prereq_outliers),
                activity.getString(R.string.smart_lab_glossary)
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_title)
                .setItems(items, (d, which) -> {
                    switch (which) {
                        case 0:
                            showParallelScheduleDialog(activity, recipe);
                            break;
                        case 1:
                            showEnvironmentAdjustDialog(activity, recipe);
                            break;
                        case 2:
                            showHeatAndDonenessDialog(activity, activeStep);
                            break;
                        case 3:
                            showLeftoverSafetyDialog(activity, recipe);
                            break;
                        case 4:
                            showPreheatDialog(activity);
                            break;
                        case 5:
                            showSatietyAndGlDialog(activity, recipe);
                            break;
                        case 6:
                            showSodiumAndOilDialog(activity, recipe);
                            break;
                        case 7:
                            showHouseholdProfilesDialog(activity, recipe);
                            break;
                        case 8:
                            showPrereqAndOutliersDialog(activity, recipe);
                            break;
                        case 9:
                            showGlossaryDialog(activity, recipe);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showParallelScheduleDialog(Activity activity, RecipeEntity recipe) {
        AdaptiveGuidanceAndCookingEngine.ParallelSchedule s =
                AdaptiveGuidanceAndCookingEngine.buildSingleRecipeParallelSchedule(recipe);
        if (s.entries.isEmpty()) {
            showInfo(activity, R.string.smart_lab_parallel_schedule,
                    activity.getString(R.string.cooking_mode_no_steps));
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "Serial: %d min | Parallel: %d min | Saved: %d min\n\n",
                s.serialMinutes, s.parallelMinutes, s.minutesSaved));
        for (AdaptiveGuidanceAndCookingEngine.ScheduledStep st : s.entries) {
            sb.append(String.format(Locale.ROOT,
                    "T+%dm (%dm) [%s]\nStep %d: %s\n\n",
                    st.startMinute, st.durationMinutes, st.laneLabel, st.stepNumber, st.summary));
        }
        showInfo(activity, R.string.smart_lab_parallel_schedule, sb.toString().trim());
    }

    private static void showEnvironmentAdjustDialog(Activity activity, RecipeEntity recipe) {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) UiPolishHelper.dpToPx(activity, 18);
        form.setPadding(pad, pad / 2, pad, 0);

        EditText inputElev = new EditText(activity);
        inputElev.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputElev.setHint(R.string.smart_lab_hint_elevation);
        form.addView(inputElev);

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_env_adjust)
                .setView(form)
                .setPositiveButton(R.string.smart_lab_btn_humid, (d, w) ->
                        renderEnvResult(activity, recipe, parseInt(inputElev.getText().toString()), true))
                .setNeutralButton(R.string.smart_lab_btn_dry, (d, w) ->
                        renderEnvResult(activity, recipe, parseInt(inputElev.getText().toString()), false))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void renderEnvResult(Activity activity, RecipeEntity recipe, int elev, boolean humid) {
        AdaptiveGuidanceAndCookingEngine.EnvironmentAdjustment adj =
                AdaptiveGuidanceAndCookingEngine.adjustRecipeForEnvironment(recipe, elev, humid);
        StringBuilder sb = new StringBuilder();
        sb.append("Fermentation guide: ").append(adj.fermentationWindow).append("\n\n");
        for (String n : adj.notes) {
            sb.append("* ").append(n).append("\n");
        }
        showInfo(activity, R.string.smart_lab_env_adjust, sb.toString().trim());
    }

    private static void showHeatAndDonenessDialog(Activity activity, String activeStep) {
        AdaptiveGuidanceAndCookingEngine.HeatZoneAdvice heat =
                AdaptiveGuidanceAndCookingEngine.suggestHeatZone(activeStep);
        List<AdaptiveGuidanceAndCookingEngine.DonenessCue> cues =
                AdaptiveGuidanceAndCookingEngine.detectDonenessCues(activeStep);
        StringBuilder sb = new StringBuilder();
        sb.append("Heat: ").append(heat.shortBadge()).append("\n")
                .append(heat.reason).append("\n");
        if (!cues.isEmpty()) {
            sb.append("\nDoneness cues:\n");
            for (AdaptiveGuidanceAndCookingEngine.DonenessCue c : cues) {
                sb.append("* ").append(c.cueTitle).append(": ").append(c.visualTest).append("\n");
            }
        }
        showInfo(activity, R.string.smart_lab_heat_doneness, sb.toString().trim());
    }

    private static void showLeftoverSafetyDialog(Activity activity, RecipeEntity recipe) {
        AdaptiveGuidanceAndCookingEngine.LeftoverSafetyAdvice a =
                AdaptiveGuidanceAndCookingEngine.adviseLeftoverCoolingAndReheating(recipe);
        String msg = "Cooling: " + a.coolingWindow + "\n"
                + "Fridge: " + a.fridgeDays + " days | Freezer: " + a.freezerDays + " days\n"
                + "Reheat: " + a.reheatMethod + "\n"
                + "Tip: " + a.textureTip;
        showInfo(activity, R.string.smart_lab_leftover_safety, msg);
    }

    private static void showPreheatDialog(Activity activity) {
        final String[] pans = {"Cast Iron", "Stainless Steel", "Nonstick Pan", "Clay Handi"};
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_preheat_guide)
                .setItems(pans, (d, idx) -> {
                    AdaptiveGuidanceAndCookingEngine.PreheatEstimate est =
                            AdaptiveGuidanceAndCookingEngine.estimateCookwarePreheat(pans[idx], "ghee");
                    String msg = est.cookware + ": " + est.secondsRange + "\n"
                            + est.readinessCue + "\n\n" + est.oilGuard;
                    showInfo(activity, R.string.smart_lab_preheat_guide, msg);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showSatietyAndGlDialog(Activity activity, RecipeEntity recipe) {
        SmartNutritionAndHabitsEngine.SatietyAndGlycemicEstimate est =
                SmartNutritionAndHabitsEngine.estimateSatietyAndGlycemicLoad(recipe);
        showInfo(activity, R.string.smart_lab_satiety_gl, est.explanation);
    }

    private static void showSodiumAndOilDialog(Activity activity, RecipeEntity recipe) {
        SmartNutritionAndHabitsEngine.SodiumAndOilReport rep =
                SmartNutritionAndHabitsEngine.spotSodiumAndHiddenOil(recipe);
        StringBuilder sb = new StringBuilder();
        sb.append("High sodium cues: ")
                .append(rep.sodiumBoosters.isEmpty() ? "None" : String.join(", ", rep.sodiumBoosters))
                .append("\nOil/ghee stages: ")
                .append(rep.oilStages.isEmpty() ? "None" : String.join(", ", rep.oilStages))
                .append("\n\nTip: ").append(rep.lighterTip);
        showInfo(activity, R.string.smart_lab_sodium_oil, sb.toString());
    }

    private static void showHouseholdProfilesDialog(Activity activity, RecipeEntity recipe) {
        List<SmartNutritionAndHabitsEngine.MemberProfile> profiles =
                SmartNutritionAndHabitsEngine.loadHouseholdProfiles(activity);
        if (profiles.isEmpty()) {
            profiles = Arrays.asList(
                    new SmartNutritionAndHabitsEngine.MemberProfile("Kids", true, false, false, false),
                    new SmartNutritionAndHabitsEngine.MemberProfile("Elders", false, true, false, true),
                    new SmartNutritionAndHabitsEngine.MemberProfile("High protein", false, false, true, false)
            );
            SmartNutritionAndHabitsEngine.saveHouseholdProfiles(activity, profiles);
        }
        List<String> notes = SmartNutritionAndHabitsEngine.annotateRecipeForProfiles(recipe, profiles);
        StringBuilder sb = new StringBuilder();
        if (notes.isEmpty()) {
            sb.append(activity.getString(R.string.smart_lab_profiles_ok));
        } else {
            for (String n : notes) {
                sb.append("* ").append(n).append("\n");
            }
        }
        showInfo(activity, R.string.smart_lab_household_profiles, sb.toString().trim());
    }

    private static void showPrereqAndOutliersDialog(Activity activity, RecipeEntity recipe) {
        SmartVaultQualityAndGlossaryEngine.PrerequisiteReport pre =
                SmartVaultQualityAndGlossaryEngine.checkStepPrerequisites(recipe);
        List<String> outliers = SmartVaultQualityAndGlossaryEngine.detectQuantityOutliers(recipe);
        StringBuilder sb = new StringBuilder();
        if (pre.isClean() && outliers.isEmpty()) {
            sb.append(activity.getString(R.string.smart_lab_checks_clean));
        } else {
            if (!pre.unusedListedIngredients.isEmpty()) {
                sb.append("Listed but unused in steps: ")
                        .append(String.join(", ", pre.unusedListedIngredients)).append("\n");
            }
            if (!pre.unlistedStepIngredients.isEmpty()) {
                sb.append("Mentioned in steps but unlisted: ")
                        .append(String.join(", ", pre.unlistedStepIngredients)).append("\n");
            }
            for (String o : outliers) {
                sb.append("* ").append(o).append("\n");
            }
        }
        showInfo(activity, R.string.smart_lab_prereq_outliers, sb.toString().trim());
    }

    public static void showGlossaryDialog(@NonNull Activity activity, @Nullable RecipeEntity recipe) {
        String text = recipe != null ? (safe(recipe.getIngredients()) + " " + safe(recipe.getInstructions())) : "";
        List<SmartVaultQualityAndGlossaryEngine.GlossaryEntry> hits =
                recipe != null ? SmartVaultQualityAndGlossaryEngine.findGlossaryTerms(text)
                        : SmartVaultQualityAndGlossaryEngine.getAllGlossaryEntries();
        if (hits.isEmpty()) {
            hits = SmartVaultQualityAndGlossaryEngine.getAllGlossaryEntries();
        }
        String locale = activity.getResources().getConfiguration().getLocales().get(0).getLanguage();
        CharSequence[] labels = new CharSequence[hits.size()];
        for (int i = 0; i < hits.size(); i++) {
            SmartVaultQualityAndGlossaryEngine.GlossaryEntry e = hits.get(i);
            labels[i] = e.en + " / " + e.labelForLocale(locale);
        }
        List<SmartVaultQualityAndGlossaryEngine.GlossaryEntry> finalHits = hits;
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_glossary)
                .setItems(labels, (d, idx) ->
                        showInfo(activity, R.string.smart_lab_glossary, finalHits.get(idx).fullCardText()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void showPlannerSmartMenu(
            @NonNull Activity activity,
            @Nullable List<MealPlanEntity> plans,
            @Nullable List<RecipeEntity> vault,
            @Nullable List<PantryItemEntity> pantry) {
        CharSequence[] options = new CharSequence[] {
                activity.getString(R.string.smart_lab_auto_fill),
                activity.getString(R.string.smart_lab_zero_decision_week),
                activity.getString(R.string.smart_lab_protein_diversity),
                activity.getString(R.string.smart_lab_festival_filter),
                activity.getString(R.string.smart_lab_carryover),
                activity.getString(R.string.smart_lab_overnight_prep),
                activity.getString(R.string.smart_lab_hydration_cue),
                activity.getString(R.string.smart_lab_taste_drift),
                activity.getString(R.string.smart_lab_meal_note_log),
                activity.getString(R.string.smart_lab_vault_health),
                activity.getString(R.string.smart_lab_nl_qa)
        };
        Map<Integer, RecipeEntity> byId = mapRecipes(vault);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_title)
                .setItems(options, (d, which) -> {
                    switch (which) {
                        case 0:
                            List<SmartMealPlanningAndPantryEngine.MacroAutoFillCandidate> fills =
                                    SmartMealPlanningAndPantryEngine.findMacroBudgetAutoFill(vault, 450, 22, 7, 5);
                            showSimpleList(activity, R.string.smart_lab_auto_fill, formatAutoFills(fills));
                            break;
                        case 1:
                            Set<String> vegDays = new HashSet<>(Arrays.asList("Tuesday", "Thursday", "Saturday"));
                            SmartMealPlanningAndPantryEngine.WeekConstraints wc =
                                    new SmartMealPlanningAndPantryEngine.WeekConstraints(vegDays, 35, 35, true);
                            List<MealPlanEntity> generated = SmartMealPlanningAndPantryEngine.generateZeroDecisionWeek(
                                    vault, pantry, wc, System.currentTimeMillis());
                            StringBuilder gsb = new StringBuilder();
                            for (MealPlanEntity mp : generated) {
                                gsb.append(mp.getDayOfWeek()).append(" ").append(mp.getMealType())
                                        .append(": ").append(mp.getRecipeName()).append("\n");
                            }
                            showInfo(activity, R.string.smart_lab_zero_decision_week, gsb.toString().trim());
                            break;
                        case 2:
                            SmartMealPlanningAndPantryEngine.ProteinDiversityReport pr =
                                    SmartMealPlanningAndPantryEngine.auditWeeklyProteinDiversity(plans, byId);
                            StringBuilder psb = new StringBuilder();
                            psb.append("Score: ").append(pr.scoreOutOf100).append("/100\nFamilies: ")
                                    .append(String.join(", ", pr.familiesCovered)).append("\n\n");
                            for (String n : pr.pairingNotes) psb.append("* ").append(n).append("\n");
                            showInfo(activity, R.string.smart_lab_protein_diversity, psb.toString().trim());
                            break;
                        case 3:
                            showFestivalPicker(activity, vault);
                            break;
                        case 4:
                            List<SmartMealPlanningAndPantryEngine.CarryoverSuggestion> carry =
                                    SmartMealPlanningAndPantryEngine.planCarryoverMeals(plans, byId);
                            StringBuilder csb = new StringBuilder();
                            for (SmartMealPlanningAndPantryEngine.CarryoverSuggestion c : carry) {
                                csb.append(c.sourceDay).append(" -> ").append(c.nextDay)
                                        .append(": ").append(c.recipeName).append("\n").append(c.transformationTip).append("\n\n");
                            }
                            showInfo(activity, R.string.smart_lab_carryover,
                                    csb.length() == 0 ? activity.getString(R.string.smart_lab_none_found) : csb.toString().trim());
                            break;
                        case 5:
                            List<String> prep = SmartMealPlanningAndPantryEngine.buildOvernightPrepChecklist(plans, byId);
                            showSimpleList(activity, R.string.smart_lab_overnight_prep, prep);
                            break;
                        case 6:
                            int glasses = WellnessNutritionAndGroceryUtil.getWaterGlasses(activity);
                            SmartNutritionAndHabitsEngine.HydrationCue hc =
                                    SmartNutritionAndHabitsEngine.estimateHydrationAndFiberCue(plans, byId, true, glasses);
                            showInfo(activity, R.string.smart_lab_hydration_cue, hc.pacingMessage);
                            break;
                        case 7:
                            SmartNutritionAndHabitsEngine.TasteDriftReport td =
                                    SmartNutritionAndHabitsEngine.analyzeTasteDrift(vault, System.currentTimeMillis());
                            showInfo(activity, R.string.smart_lab_taste_drift, td.suggestion);
                            break;
                        case 8:
                            showMealNoteDialog(activity, vault);
                            break;
                        case 9:
                            SmartVaultQualityAndGlossaryEngine.VaultHealthReport vh =
                                    SmartVaultQualityAndGlossaryEngine.auditVaultHealth(vault);
                            StringBuilder vsb = new StringBuilder();
                            vsb.append("Healthy: ").append(vh.healthyRecipes).append(" / ").append(vh.totalRecipes).append("\n\n");
                            for (int i = 0; i < Math.min(15, vh.issues.size()); i++) {
                                SmartVaultQualityAndGlossaryEngine.VaultHealthIssue iss = vh.issues.get(i);
                                vsb.append("* ").append(iss.recipeName).append(": ").append(iss.issue).append("\n");
                            }
                            showInfo(activity, R.string.smart_lab_vault_health, vsb.toString().trim());
                            break;
                        case 10:
                            showNaturalQaDialog(activity, vault);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void showGrocerySmartMenu(@NonNull Context context) {
        CharSequence[] options = new CharSequence[] {
                context.getString(R.string.smart_lab_pantry_health),
                context.getString(R.string.smart_lab_pack_optimizer),
                context.getString(R.string.smart_lab_reorder_lead)
        };
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.smart_lab_title)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        SmartMealPlanningAndPantryEngine.PantryHealthReport r =
                                SmartMealPlanningAndPantryEngine.computePantryHealthScore(
                                        context, new ArrayList<>(), System.currentTimeMillis());
                        String msg = "Score: " + r.scoreOutOf100 + "/100\nUsed: " + r.usedCount
                                + " | Wasted/Expired: " + r.wastedCount + "\n\n" + r.advice;
                        new MaterialAlertDialogBuilder(context)
                                .setTitle(R.string.smart_lab_pantry_health)
                                .setMessage(msg)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    } else if (which == 1) {
                        SmartMealPlanningAndPantryEngine.PackSizeRecommendation rec =
                                SmartMealPlanningAndPantryEngine.optimizeGroceryPackSize(
                                        "Paneer", 400, 200, 90, 1000, 380, 10);
                        new MaterialAlertDialogBuilder(context)
                                .setTitle(R.string.smart_lab_pack_optimizer)
                                .setMessage(rec.explanation)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    } else {
                        SmartMealPlanningAndPantryEngine.ReorderAdvice ra =
                                SmartMealPlanningAndPantryEngine.predictReorderForShoppingDay(
                                        context, "Milk", Calendar.SUNDAY, 0L, System.currentTimeMillis());
                        new MaterialAlertDialogBuilder(context)
                                .setTitle(R.string.smart_lab_reorder_lead)
                                .setMessage(ra.message)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showFestivalPicker(Activity activity, @Nullable List<RecipeEntity> vault) {
        SmartMealPlanningAndPantryEngine.FestivalMode[] modes =
                SmartMealPlanningAndPantryEngine.FestivalMode.values();
        CharSequence[] labels = new CharSequence[modes.length];
        for (int i = 0; i < modes.length; i++) labels[i] = modes[i].name().replace('_', ' ');
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_festival_filter)
                .setItems(labels, (d, idx) -> {
                    List<RecipeEntity> hits = SmartMealPlanningAndPantryEngine.filterRecipesForFestivalMode(vault, modes[idx]);
                    List<String> names = new ArrayList<>();
                    for (RecipeEntity r : hits) names.add(r.getName());
                    showSimpleList(activity, R.string.smart_lab_festival_filter, names);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showMealNoteDialog(Activity activity, @Nullable List<RecipeEntity> vault) {
        EditText input = new EditText(activity);
        input.setHint(R.string.smart_lab_hint_meal_note);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_meal_note_log)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    SmartNutritionAndHabitsEngine.LoggedMealEstimate est =
                            SmartNutritionAndHabitsEngine.parseAndLogMealNote(input.getText().toString(), vault);
                    if (est.matchedItems.isEmpty()) {
                        Toast.makeText(activity, R.string.smart_lab_none_found, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String msg = String.format(Locale.ROOT,
                            "%s\n\nTotal: %d kcal | %.1fg P | %.1fg C | %.1fg F | %.1fg Fiber",
                            String.join(", ", est.matchedItems),
                            est.totalCalories, est.totalProtein, est.totalCarbs, est.totalFats, est.totalFiber);
                    showInfo(activity, R.string.smart_lab_meal_note_log, msg);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showNaturalQaDialog(Activity activity, @Nullable List<RecipeEntity> vault) {
        EditText input = new EditText(activity);
        input.setHint(R.string.smart_lab_hint_nl_qa);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.smart_lab_nl_qa)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    List<RecipeEntity> hits = SmartVaultQualityAndGlossaryEngine.answerNaturalVaultQuery(
                            input.getText().toString(), vault, System.currentTimeMillis());
                    List<String> names = new ArrayList<>();
                    for (RecipeEntity r : hits) names.add(r.getName());
                    showSimpleList(activity, R.string.smart_lab_nl_qa, names);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static List<String> formatAutoFills(List<SmartMealPlanningAndPantryEngine.MacroAutoFillCandidate> list) {
        List<String> out = new ArrayList<>();
        for (SmartMealPlanningAndPantryEngine.MacroAutoFillCandidate c : list) {
            out.add(c.recipe.getName() + ": " + c.fitReason);
        }
        return out;
    }

    private static Map<Integer, RecipeEntity> mapRecipes(@Nullable List<RecipeEntity> vault) {
        Map<Integer, RecipeEntity> map = new HashMap<>();
        if (vault != null) {
            for (RecipeEntity r : vault) {
                if (r != null) map.put(r.getId(), r);
            }
        }
        return map;
    }

    private static void showSimpleList(Activity activity, int titleRes, List<String> lines) {
        String msg = lines.isEmpty()
                ? activity.getString(R.string.smart_lab_none_found)
                : String.join("\n* ", lines);
        if (!lines.isEmpty()) msg = "* " + msg;
        showInfo(activity, titleRes, msg);
    }

    private static void showInfo(Activity activity, int titleRes, String msg) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(titleRes)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static int parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static String safe(@Nullable String s) {
        return s == null ? "" : s;
    }
}
