// Copyright (c) 2026 Shashank Singh 
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Grouped localized dialog menu wiring offline kitchen companion engines into
 * {@link RecipeDetailActivity} across three clear categories.
 */
public final class KitchenToolsDialogHelper {

    private KitchenToolsDialogHelper() {
    }

    public static void showMenu(Activity activity, RecipeEntity recipe, int currentServings) {
        showMenu(activity, recipe, currentServings, 0);
    }

    public static void showMenu(
            Activity activity, RecipeEntity recipe, int currentServings, int currentStepIndex) {
        if (activity == null || recipe == null) return;
        CharSequence[] groups = new CharSequence[] {
                activity.getString(R.string.kitchen_tools_group_cooking),
                activity.getString(R.string.kitchen_tools_group_nutrition),
                activity.getString(R.string.kitchen_tools_group_sharing)
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_title)
                .setItems(groups, (dialog, which) -> {
                    if (which == 0) {
                        showCookingPrepMenu(activity, recipe, currentStepIndex);
                    } else if (which == 1) {
                        showNutritionWellnessMenu(activity, recipe);
                    } else {
                        showSharingExportMenu(activity, recipe, currentServings);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showCookingPrepMenu(
            Activity activity, RecipeEntity recipe, int currentStepIndex) {
        CharSequence[] options = new CharSequence[] {
                activity.getString(R.string.kitchen_tools_opt_substitutes),
                activity.getString(R.string.kitchen_tools_opt_whistle),
                activity.getString(R.string.kitchen_tools_opt_tadka),
                activity.getString(R.string.kitchen_tools_opt_converter),
                activity.getString(R.string.kitchen_tools_opt_leftovers),
                activity.getString(R.string.kitchen_tools_opt_vrat_mild),
                activity.getString(R.string.kitchen_tools_opt_time_breakdown),
                activity.getString(R.string.kitchen_tools_opt_step_note),
                activity.getString(R.string.kitchen_tools_opt_flavor_rescue),
                activity.getString(R.string.kitchen_tools_opt_temp_chart),
                activity.getString(R.string.kitchen_tools_opt_garnish),
                activity.getString(R.string.kitchen_tools_opt_math_guides),
                activity.getString(R.string.kitchen_tools_opt_pairings),
                activity.getString(R.string.smart_lab_title),
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_group_cooking)
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showSubstitutesDialog(activity, recipe);
                            break;
                        case 1:
                            showWhistleTargetPicker(activity);
                            break;
                        case 2:
                            showTadkaOrderDialog(activity);
                            break;
                        case 3:
                            showUnitConverterDialog(activity);
                            break;
                        case 4:
                            showLeftoverPicker(activity);
                            break;
                        case 5:
                            showVratAndMildDialog(activity, recipe);
                            break;
                        case 6:
                            showTimeBreakdownDialog(activity, recipe);
                            break;
                        case 7:
                            showStepApplianceNoteDialog(activity, recipe, currentStepIndex);
                            break;
                        case 8:
                            showFlavorRescuePicker(activity);
                            break;
                        case 9:
                            showTempReferenceDialog(activity);
                            break;
                        case 10:
                            showGarnishChecklistDialog(activity, recipe);
                            break;
                        case 11:
                            showKitchenMathGuidesDialog(activity);
                            break;
                        case 12:
                            showPairingsDialog(activity, recipe);
                            break;
                        case 13:
                            SmartLabDialogHelper.showRecipeLabMenu(activity, recipe, currentStepIndex);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showNutritionWellnessMenu(Activity activity, RecipeEntity recipe) {
        CharSequence[] options = new CharSequence[] {
                activity.getString(R.string.kitchen_tools_opt_dietary_plate),
                activity.getString(R.string.kitchen_tools_opt_portion_calc),
                activity.getString(R.string.kitchen_tools_opt_hydration),
                activity.getString(R.string.kitchen_tools_opt_seasons),
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_group_nutrition)
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showDietaryAndPlateDialog(activity, recipe);
                            break;
                        case 1:
                            showPortionCalculatorDialog(activity, recipe);
                            break;
                        case 2:
                            showHydrationDialog(activity);
                            break;
                        case 3:
                            showSeasonsAndMilestonesDialog(activity);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showSharingExportMenu(
            Activity activity, RecipeEntity recipe, int currentServings) {
        CharSequence[] options = new CharSequence[] {
                activity.getString(R.string.kitchen_tools_opt_share_card_png),
                activity.getString(R.string.kitchen_tools_opt_print_pdf),
                activity.getString(R.string.kitchen_tools_opt_markdown_copy),
                activity.getString(R.string.kitchen_tools_opt_qr_copy),
                activity.getString(R.string.kitchen_tools_opt_export_ics),
                activity.getString(R.string.kitchen_tools_opt_story),
                activity.getString(R.string.kitchen_tools_opt_versions),
                activity.getString(R.string.kitchen_tools_opt_duplicate_check)
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_group_sharing)
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            shareRecipeCardPng(activity, recipe);
                            break;
                        case 1:
                            showPrintOptionsDialog(activity, recipe, currentServings);
                            break;
                        case 2:
                            copyMarkdownRecipe(activity, recipe);
                            break;
                        case 3:
                            copyCompactQrPayload(activity, recipe);
                            break;
                        case 4:
                            copyWeeklyMealPlanIcs(activity);
                            break;
                        case 5:
                            showFamilyStoryDialog(activity, recipe);
                            break;
                        case 6:
                            showVersionHistoryDialog(activity, recipe);
                            break;
                        case 7:
                            showNearDuplicatesDialog(activity, recipe);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void shareRecipeCardPng(Activity activity, RecipeEntity recipe) {
        if (activity == null || recipe == null) return;
        if (!(activity.getApplication() instanceof AnnapurnaApp)) {
            Toast.makeText(activity, R.string.kitchen_tools_card_share_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
            File out = null;
            try {
                Bitmap card = SharingPrivacyBackupAndExportUtil.renderRecipeCardBitmap(recipe, 1080, 620);
                File dir = new File(activity.getCacheDir(), "shared_bundles");
                if (dir.exists() || dir.mkdirs()) {
                    File candidate = new File(dir, "annapurna_recipe_card.png");
                    try (FileOutputStream fos = new FileOutputStream(candidate)) {
                        card.compress(Bitmap.CompressFormat.PNG, 95, fos);
                    }
                    out = candidate;
                }
                card.recycle();
            } catch (Exception e) {
                AppLog.warn("RecipeCardShare", "Failed rendering shareable recipe card PNG", e);
            }
            final File savedFile = out;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (savedFile == null) {
                    Toast.makeText(activity, R.string.kitchen_tools_card_share_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                Uri uri = FileProvider.getUriForFile(
                        activity, activity.getPackageName() + ".fileprovider", savedFile);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("image/png");
                send.putExtra(Intent.EXTRA_STREAM, uri);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                activity.startActivity(Intent.createChooser(
                        send, activity.getString(R.string.kitchen_tools_opt_share_card_png)));
            });
        });
    }

    public static void showStepApplianceNoteDialog(
            Context context, RecipeEntity recipe, int stepIndex) {
        int safeStep = Math.max(0, stepIndex);
        EditText input = new EditText(context);
        input.setHint(R.string.kitchen_tools_step_note_hint);
        input.setText(RecipeCraftMediaAndDiffUtil.getStepNote(context, recipe.getId(), safeStep));
        new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.kitchen_tools_step_note_title_format, safeStep + 1))
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    RecipeCraftMediaAndDiffUtil.saveStepNote(
                            context, recipe.getId(), safeStep, input.getText().toString());
                    Toast.makeText(context, R.string.kitchen_tools_step_note_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showSubstitutesDialog(Context context, RecipeEntity recipe) {
        List<String> lines = RecipeScalerUtil.parseIngredientLines(recipe.getIngredients());
        StringBuilder body = new StringBuilder();
        for (String line : lines) {
            List<String> subs = IndianKitchenCompanionUtil.findSubstitutes(line);
            if (!subs.isEmpty()) {
                body.append(line.trim()).append("\n");
                for (String s : subs) {
                    body.append("  * ").append(s).append("\n");
                }
                body.append("\n");
            }
        }
        String message = body.length() == 0
                ? context.getString(R.string.kitchen_tools_substitutes_none)
                : body.toString().trim();
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_substitutes)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showWhistleTargetPicker(Context context) {
        final int[] targets = new int[] { 2, 3, 4, 5, 6 };
        CharSequence[] labels = new CharSequence[targets.length];
        int i = 0;
        for (int target : targets) {
            labels[i++] = String.valueOf(target);
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_whistle_target_title)
                .setItems(labels, (d, which) ->
                        showWhistleCounterDialog(context, new IndianKitchenCompanionUtil.WhistleCounter(targets[which])))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showWhistleCounterDialog(
            Context context, IndianKitchenCompanionUtil.WhistleCounter counter) {
        int res = counter.isDone()
                ? R.string.kitchen_tools_whistle_done_format
                : R.string.kitchen_tools_whistle_progress_format;
        String message = context.getString(res, counter.getCurrent(), counter.getTarget());
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_whistle)
                .setMessage(message)
                .setPositiveButton(R.string.kitchen_tools_whistle_plus_one, (d, w) -> {
                    counter.increment();
                    showWhistleCounterDialog(context, counter);
                })
                .setNeutralButton(R.string.kitchen_tools_whistle_reset, (d, w) -> {
                    counter.reset();
                    showWhistleCounterDialog(context, counter);
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private static void showTadkaOrderDialog(Context context) {
        String body = TextUtils.join("\n\n", IndianKitchenCompanionUtil.TADKA_ORDER_STEPS);
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_tadka)
                .setMessage(body)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showUnitConverterDialog(Context context) {
        String body = String.format(Locale.ROOT,
                "1 katori = %.0f ml\n"
                        + "1 cup atta = %.0f g\n"
                        + "1 cup rice = %.0f g\n"
                        + "1 tbsp = %.0f ml\n"
                        + "1 tsp = %.0f ml\n"
                        + "1 oz = %.1f g\n"
                        + "1 lb = %.2f kg\n"
                        + "180 C = %.0f F\n"
                        + "350 F = %.0f C",
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "katori", "ml"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "cup_atta", "g"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "cup_rice", "g"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "tbsp", "ml"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "tsp", "ml"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "oz", "g"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(1, "lb", "kg"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(180, "c", "f"),
                BudgetPlanningAndHouseholdUtil.convertKitchenUnit(350, "f", "c"));
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_converter_title)
                .setMessage(body)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showLeftoverPicker(Context context) {
        final String[] keys = new String[] {
                "rice", "dal", "roti", "idli", "paneer", "bread",
                "potato", "rajma", "poha", "curd", "banana", "whey", "sabzi"
        };
        CharSequence[] labels = new CharSequence[] {
                context.getString(R.string.kitchen_tools_leftover_rice),
                context.getString(R.string.kitchen_tools_leftover_dal),
                context.getString(R.string.kitchen_tools_leftover_roti),
                context.getString(R.string.kitchen_tools_leftover_idli),
                context.getString(R.string.kitchen_tools_leftover_paneer),
                context.getString(R.string.kitchen_tools_leftover_bread),
                context.getString(R.string.kitchen_tools_leftover_potato),
                context.getString(R.string.kitchen_tools_leftover_rajma),
                context.getString(R.string.kitchen_tools_leftover_poha),
                context.getString(R.string.kitchen_tools_leftover_curd),
                context.getString(R.string.kitchen_tools_leftover_banana),
                context.getString(R.string.kitchen_tools_leftover_whey),
                context.getString(R.string.kitchen_tools_leftover_sabzi)
        };
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_leftovers_title)
                .setItems(labels, (d, which) -> {
                    String selectedKey = keys[which];
                    CharSequence selectedLabel = labels[which];
                    List<String> genericIdeas = ZeroWasteAndSeasonalUtil.suggestLeftoverIdeas(selectedKey);
                    if (context instanceof Activity
                            && ((Activity) context).getApplication() instanceof AnnapurnaApp) {
                        Activity act = (Activity) context;
                        ((AnnapurnaApp) act.getApplication()).getDiskIOExecutor().execute(() -> {
                            AppDatabase db = AppDatabase.getInstance(act.getApplicationContext());
                            List<RecipeEntity> allRecipes = db.recipeDao().getAllRecipesList();
                            List<PantryItemEntity> pantry = db.pantryDao().getAvailablePantryItemsList();
                            List<PantryMatchIntelligenceUtil.RichRecipeMatch> vaultHits =
                                    ZeroWasteAndSeasonalUtil.findVaultLeftoverRecipes(
                                            allRecipes, pantry, selectedKey);
                            act.runOnUiThread(() -> {
                                if (act.isFinishing() || act.isDestroyed()) return;
                                StringBuilder msg = new StringBuilder();
                                if (!vaultHits.isEmpty()) {
                                    msg.append(act.getString(R.string.pantry_pro_vault_leftovers_header)).append("\n");
                                    int cap = Math.min(5, vaultHits.size());
                                    for (int i = 0; i < cap; i++) {
                                        PantryMatchIntelligenceUtil.RichRecipeMatch hit = vaultHits.get(i);
                                        msg.append("* ").append(hit.recipe.getName())
                                                .append(" (").append(hit.matchPercentage).append("%)\n");
                                    }
                                    msg.append("\n");
                                }
                                msg.append(act.getString(R.string.pantry_pro_generic_ideas_header)).append("\n");
                                for (String idea : genericIdeas) {
                                    msg.append("* ").append(idea).append("\n");
                                }
                                new MaterialAlertDialogBuilder(act)
                                        .setTitle(selectedLabel)
                                        .setMessage(msg.toString().trim())
                                        .setPositiveButton(android.R.string.ok, null)
                                        .show();
                            });
                        });
                    } else {
                        new MaterialAlertDialogBuilder(context)
                                .setTitle(selectedLabel)
                                .setMessage(TextUtils.join("\n* ", prefixFirst(genericIdeas)))
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static List<String> prefixFirst(List<String> items) {
        List<String> out = new ArrayList<>();
        if (items == null || items.isEmpty()) return out;
        out.add("* " + items.get(0));
        for (int i = 1; i < items.size(); i++) {
            out.add(items.get(i));
        }
        return out;
    }

    private static void showVratAndMildDialog(Context context, RecipeEntity recipe) {
        StringBuilder sb = new StringBuilder();
        sb.append(context.getString(R.string.kitchen_tools_vrat_header)).append("\n");
        List<String> swaps = IndianKitchenCompanionUtil.findVratSubstitutions(recipe.getIngredients());
        if (swaps.isEmpty()) {
            sb.append(context.getString(R.string.kitchen_tools_vrat_none)).append("\n");
        } else {
            for (String s : swaps) {
                sb.append("* ").append(s).append("\n");
            }
        }
        sb.append("\n").append(context.getString(R.string.kitchen_tools_mild_header)).append("\n");
        sb.append(IndianKitchenCompanionUtil.buildMildVariantNote(recipe.getIngredients()));
        int soakHours = IndianKitchenCompanionUtil.detectSoakOrFermentHours(
                (recipe.getName() == null ? "" : recipe.getName()) + " "
                        + (recipe.getIngredients() == null ? "" : recipe.getIngredients()) + " "
                        + (recipe.getInstructions() == null ? "" : recipe.getInstructions()));
        if (soakHours > 0) {
            sb.append("\n\n").append(context.getString(R.string.kitchen_tools_soak_header_format, soakHours));
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_vrat_mild)
                .setMessage(sb.toString().trim())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showFamilyStoryDialog(Context context, RecipeEntity recipe) {
        EditText input = new EditText(context);
        input.setHint(R.string.kitchen_tools_story_hint);
        input.setText(SharingCookbookAndVersioningUtil.getFamilyStory(context, recipe.getId()));
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_story)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    SharingCookbookAndVersioningUtil.saveFamilyStory(
                            context, recipe.getId(), input.getText().toString());
                    Toast.makeText(context, R.string.kitchen_tools_story_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showVersionHistoryDialog(Context context, RecipeEntity recipe) {
        List<SharingCookbookAndVersioningUtil.VersionSnapshot> list =
                SharingCookbookAndVersioningUtil.listVersionSnapshots(context, recipe.getId());
        String body;
        if (list.isEmpty()) {
            body = context.getString(R.string.kitchen_tools_versions_empty);
        } else {
            DateFormat fmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
            StringBuilder sb = new StringBuilder();
            for (SharingCookbookAndVersioningUtil.VersionSnapshot v : list) {
                sb.append("* ").append(fmt.format(new Date(v.savedAtMillis)))
                        .append("  ").append(v.name).append("\n");
            }
            body = sb.toString().trim();
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_versions)
                .setMessage(body)
                .setPositiveButton(R.string.kitchen_tools_versions_save, (d, w) -> {
                    SharingCookbookAndVersioningUtil.VersionSnapshot snap =
                            new SharingCookbookAndVersioningUtil.VersionSnapshot(
                                    System.currentTimeMillis(),
                                    recipe.getName(),
                                    recipe.getIngredients(),
                                    recipe.getInstructions(),
                                    recipe.getCookingNotes());
                    SharingCookbookAndVersioningUtil.saveVersionSnapshot(context, recipe.getId(), snap);
                    Toast.makeText(context, R.string.kitchen_tools_versions_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private static void copyCompactQrPayload(Context context, RecipeEntity recipe) {
        String payload = SharingCookbookAndVersioningUtil.encodeCompactQrPayload(recipe);
        if (payload.isEmpty()) {
            Toast.makeText(context, R.string.kitchen_tools_qr_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(recipe.getName(), payload));
        }
        Toast.makeText(context, R.string.kitchen_tools_qr_copied, Toast.LENGTH_SHORT).show();
    }

    private static void showPrintOptionsDialog(
            Activity activity, RecipeEntity recipe, int currentServings) {
        CharSequence[] choices = new CharSequence[] {
                activity.getString(R.string.kitchen_tools_print_single),
                activity.getString(R.string.kitchen_tools_print_mono),
                activity.getString(R.string.kitchen_tools_print_cookbook)
        };
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_opt_print_pdf)
                .setItems(choices, (d, which) -> {
                    if (which == 0) {
                        RecipePrintHelper.printRecipe(activity, recipe, currentServings);
                    } else if (which == 1) {
                        RecipePrintHelper.printMonochromeRecipe(activity, recipe, currentServings);
                    } else {
                        printMiniCookbook(activity, recipe);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void printMiniCookbook(Activity activity, RecipeEntity fallbackRecipe) {
        String title = activity.getString(R.string.app_name);
        String dedication = activity.getString(R.string.kitchen_tools_cookbook_dedication);
        String job = activity.getString(R.string.kitchen_tools_cookbook_job);
        if (activity.getApplication() instanceof AnnapurnaApp) {
            ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
                List<RecipeEntity> all = AppDatabase.getInstance(activity.getApplicationContext())
                        .recipeDao().getAllRecipesList();
                if (all == null || all.isEmpty()) {
                    all = new ArrayList<>();
                    all.add(fallbackRecipe);
                }
                String html = SharingCookbookAndVersioningUtil.buildCookbookHtml(title, dedication, all);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        RecipePrintHelper.printHtml(activity, html, job);
                    }
                });
            });
        } else {
            List<RecipeEntity> single = new ArrayList<>();
            single.add(fallbackRecipe);
            String html = SharingCookbookAndVersioningUtil.buildCookbookHtml(title, dedication, single);
            RecipePrintHelper.printHtml(activity, html, job);
        }
    }

    private static void showSeasonsAndMilestonesDialog(Activity activity) {
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        List<String> produce = DiscoveryDelightAndSeasonsUtil.getSeasonalProduce(month);
        if (activity.getApplication() instanceof AnnapurnaApp) {
            ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
                List<RecipeEntity> all = AppDatabase.getInstance(activity.getApplicationContext())
                        .recipeDao().getAllRecipesList();
                int totalCooked = 0;
                if (all != null) {
                    for (RecipeEntity r : all) {
                        totalCooked += Math.max(0, r.getCookCount());
                    }
                }
                Set<String> cuisines = DiscoveryDelightAndSeasonsUtil.discoverCuisines(all);
                List<String> badges = DiscoveryDelightAndSeasonsUtil.computeMilestones(
                        all == null ? 0 : all.size(), totalCooked, cuisines.size());
                String message = formatSeasonsMessage(activity, produce, cuisines.size(), badges);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        new MaterialAlertDialogBuilder(activity)
                                .setTitle(R.string.kitchen_tools_opt_seasons)
                                .setMessage(message)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                });
            });
        } else {
            String message = formatSeasonsMessage(activity, produce, 0, new ArrayList<>());
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.kitchen_tools_opt_seasons)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
    }

    private static String formatSeasonsMessage(
            Context context, List<String> produce, int cuisinesCount, List<String> badges) {
        StringBuilder sb = new StringBuilder();
        sb.append(context.getString(R.string.kitchen_tools_seasons_header)).append("\n");
        for (String item : produce) {
            sb.append("* ").append(item).append("\n");
        }
        sb.append("\n").append(context.getString(R.string.kitchen_tools_cuisines_header_format, cuisinesCount));
        sb.append("\n\n").append(context.getString(R.string.kitchen_tools_milestones_header)).append("\n");
        if (badges.isEmpty()) {
            sb.append(context.getString(R.string.kitchen_tools_milestones_none));
        } else {
            for (String b : badges) {
                sb.append("* ").append(b).append("\n");
            }
        }
        return sb.toString().trim();
    }

    private static void showDietaryAndPlateDialog(Context context, RecipeEntity recipe) {
        String[] tags = new String[] {
                WellnessNutritionAndGroceryUtil.TAG_JAIN,
                WellnessNutritionAndGroceryUtil.TAG_SATTVIC,
                WellnessNutritionAndGroceryUtil.TAG_VEGAN,
                WellnessNutritionAndGroceryUtil.TAG_NUT_FREE,
                WellnessNutritionAndGroceryUtil.TAG_GLUTEN_FREE,
                WellnessNutritionAndGroceryUtil.TAG_DAIRY_FREE,
                WellnessNutritionAndGroceryUtil.TAG_KETO,
                WellnessNutritionAndGroceryUtil.TAG_DIABETIC
        };
        StringBuilder sb = new StringBuilder();
        sb.append(WellnessNutritionAndGroceryUtil.suggestPlateBalance(recipe)).append("\n\n");
        for (String tag : tags) {
            WellnessNutritionAndGroceryUtil.DietaryAudit audit =
                    WellnessNutritionAndGroceryUtil.auditDietaryTag(recipe, tag);
            String badge = context.getString(
                    audit.passed ? R.string.kitchen_tools_dietary_pass : R.string.kitchen_tools_dietary_fail);
            sb.append("[").append(badge).append("] ").append(audit.tag)
                    .append(": ").append(audit.reason).append("\n");
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_dietary_plate)
                .setMessage(sb.toString().trim())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showPortionCalculatorDialog(Context context, RecipeEntity recipe) {
        final double[] multipliers = new double[] { 0.5, 1.0, 1.25, 1.5, 2.0 };
        CharSequence[] labels = new CharSequence[] { "0.5x", "1x", "1.25x", "1.5x", "2x" };
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_portion_title)
                .setItems(labels, (d, which) -> {
                    WellnessNutritionAndGroceryUtil.PortionMacros pm =
                            WellnessNutritionAndGroceryUtil.scaleMacrosForPortion(recipe, multipliers[which]);
                    String msg = context.getString(R.string.kitchen_tools_portion_result_format,
                            pm.calories, pm.protein, pm.carbs, pm.fats, pm.fiber);
                    new MaterialAlertDialogBuilder(context)
                            .setTitle(labels[which])
                            .setMessage(msg)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showTimeBreakdownDialog(Context context, RecipeEntity recipe) {
        RecipeCraftMediaAndDiffUtil.TimeBreakdown tb =
                RecipeCraftMediaAndDiffUtil.computeTimeBreakdown(recipe);
        String msg = context.getString(R.string.kitchen_tools_time_format,
                tb.prepMinutes, tb.activeCookMinutes, tb.passiveRestMinutes, tb.totalMinutes());
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_time_breakdown)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void copyMarkdownRecipe(Context context, RecipeEntity recipe) {
        String md = SharingPrivacyBackupAndExportUtil.toMarkdownWithFrontmatter(recipe);
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(recipe.getName(), md));
        }
        Toast.makeText(context, R.string.kitchen_tools_markdown_copied, Toast.LENGTH_SHORT).show();
    }

    private static void showHydrationDialog(Context context) {
        int count = WellnessNutritionAndGroceryUtil.getWaterGlasses(context);
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_hydration)
                .setMessage(context.getString(R.string.kitchen_tools_hydration_format, count))
                .setPositiveButton(R.string.kitchen_tools_hydration_plus_one, (d, w) -> {
                    WellnessNutritionAndGroceryUtil.incrementWaterGlasses(context);
                    showHydrationDialog(context);
                })
                .setNeutralButton(R.string.kitchen_tools_whistle_reset, (d, w) -> {
                    WellnessNutritionAndGroceryUtil.resetWaterGlasses(context);
                    showHydrationDialog(context);
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private static void copyWeeklyMealPlanIcs(Activity activity) {
        if (!(activity.getApplication() instanceof AnnapurnaApp)) {
            Toast.makeText(activity, R.string.kitchen_tools_ics_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        Calendar today = Calendar.getInstance();
        int year = today.get(Calendar.YEAR);
        int month = today.get(Calendar.MONTH) + 1;
        int day = today.get(Calendar.DAY_OF_MONTH);
        String calName = activity.getString(R.string.app_name);
        ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
            List<MealPlanEntity> plans = AppDatabase.getInstance(activity.getApplicationContext())
                    .mealPlanDao().getMealPlansForWeek(MealPlanWeekUtil.getCurrentWeekStartDate());
            if (plans == null || plans.isEmpty()) {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        Toast.makeText(activity, R.string.kitchen_tools_ics_empty, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            String ics = HouseholdPlannerAndAutomationUtil.buildMealPlanIcs(plans, calName, year, month, day);
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText(calName, ics));
                    }
                    Toast.makeText(activity, R.string.kitchen_tools_ics_copied, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private static void showNearDuplicatesDialog(Activity activity, RecipeEntity recipe) {
        if (!(activity.getApplication() instanceof AnnapurnaApp)) {
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.kitchen_tools_opt_duplicate_check)
                    .setMessage(R.string.kitchen_tools_duplicates_none)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
            List<RecipeEntity> all = AppDatabase.getInstance(activity.getApplicationContext())
                    .recipeDao().getAllRecipesList();
            List<RecipeCraftMediaAndDiffUtil.DuplicateCandidate> dupes =
                    RecipeCraftMediaAndDiffUtil.findNearDuplicates(recipe, all, 0.45);
            String message;
            if (dupes.isEmpty()) {
                message = activity.getString(R.string.kitchen_tools_duplicates_none);
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(activity.getString(R.string.kitchen_tools_duplicates_header)).append("\n");
                for (RecipeCraftMediaAndDiffUtil.DuplicateCandidate c : dupes) {
                    sb.append(String.format(Locale.ROOT, "* %s (%.0f%%)\n",
                            c.existing.getName(), c.similarity * 100.0));
                }
                message = sb.toString().trim();
            }
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    new MaterialAlertDialogBuilder(activity)
                            .setTitle(R.string.kitchen_tools_opt_duplicate_check)
                            .setMessage(message)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                }
            });
        });
    }

    private static void showFlavorRescuePicker(Context context) {
        final String[] keys = new String[] { "salty", "spicy", "sour", "thin", "burnt" };
        CharSequence[] labels = new CharSequence[] {
                context.getString(R.string.kitchen_tools_rescue_salty),
                context.getString(R.string.kitchen_tools_rescue_spicy),
                context.getString(R.string.kitchen_tools_rescue_sour),
                context.getString(R.string.kitchen_tools_rescue_thin),
                context.getString(R.string.kitchen_tools_rescue_burnt)
        };
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_flavor_rescue)
                .setItems(labels, (d, which) -> {
                    List<String> tips = CookingCraftAndPantryUtil.findFlavorRescueTips(keys[which]);
                    new MaterialAlertDialogBuilder(context)
                            .setTitle(labels[which])
                            .setMessage(TextUtils.join("\n* ", prefixFirst(tips)))
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showTempReferenceDialog(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append(context.getString(R.string.kitchen_tools_temp_oils_header)).append("\n");
        for (String line : CookingCraftAndPantryUtil.OIL_SMOKE_POINTS) {
            sb.append("* ").append(line).append("\n");
        }
        sb.append("\n").append(context.getString(R.string.kitchen_tools_temp_sugar_header)).append("\n");
        for (String line : CookingCraftAndPantryUtil.SUGAR_STAGES) {
            sb.append("* ").append(line).append("\n");
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_temp_chart)
                .setMessage(sb.toString().trim())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showGarnishChecklistDialog(Context context, RecipeEntity recipe) {
        List<String> garnishes = CookingCraftAndPantryUtil.extractGarnishChecklist(recipe.getIngredients());
        String msg = garnishes.isEmpty()
                ? context.getString(R.string.kitchen_tools_garnish_none)
                : TextUtils.join("\n* ", prefixFirst(garnishes));
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_garnish)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showKitchenMathGuidesDialog(Context context) {
        KitchenMathAndGuidesUtil.DoughHydrationResult dough =
                KitchenMathAndGuidesUtil.calculateDoughHydration(500, 325, 10, 100);
        KitchenMathAndGuidesUtil.OvenAirFryerResult af =
                KitchenMathAndGuidesUtil.convertOvenToAirFryer(200, 20);
        KitchenMathAndGuidesUtil.BrewRatioResult chai =
                KitchenMathAndGuidesUtil.calculateChaiRatio(2);
        String body = dough.summaryText() + " (500g flour sample)\n\n"
                + String.format(Locale.ROOT, "200 C / 20m oven -> %d C / %dm air fryer\n", af.tempC, af.minutes)
                + KitchenMathAndGuidesUtil.adaptWhistlesToElectricAndPot(3) + "\n\n"
                + String.format(Locale.ROOT, "2 cups chai: %d ml water, %d ml milk, %.0f tsp tea, %.0f tsp sugar\n\n",
                        chai.waterMl, chai.milkMl, chai.teaOrCoffeeTsp, chai.sugarTsp)
                + "Egg presets:\n* " + TextUtils.join("\n* ", KitchenMathAndGuidesUtil.EGG_TIMING_PRESETS) + "\n\n"
                + "Rice and grain ratios:\n* " + TextUtils.join("\n* ", KitchenMathAndGuidesUtil.GRAIN_WATER_RATIOS);
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_math_guides)
                .setMessage(body)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static void showKitchenSuiteHubDialog(Activity activity, RecipeEntity recipe) {
        HostingPrepAndJournalUtil.GuestMenuQuantities guests =
                HostingPrepAndJournalUtil.calculateGuestPartyQuantities(10, 0);
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        String seasonal = TextUtils.join(", ", ZeroWasteAndSeasonalUtil.getSeasonalProduceForMonth(month));
        String spices = KitchenProblemSolversUtil.formatSpiceBlend("Garam Masala", 100.0);
        String journalList = TextUtils.join("\n* ", HostingPrepAndJournalUtil.loadJournalEntries(activity, recipe.getId()));
        String summary = activity.getString(R.string.kitchen_suite_oil_and_rescue) + "\n"
                + KitchenProblemSolversUtil.OIL_SMOKE_POINTS_GUIDE + "\n\n"
                + "Garam Masala (100g):\n" + spices + "\n\n"
                + "Hosting 10 adults: " + guests.rotis + " rotis, " + guests.riceCups + " cups rice, "
                + guests.paneerGrams + "g paneer, " + guests.dalGrams + "g dal\n\n"
                + "Peak seasonal produce: " + seasonal
                + (journalList.isEmpty() ? "" : "\n\nJournal notes:\n* " + journalList);

        android.widget.EditText noteInput = new android.widget.EditText(activity);
        noteInput.setHint(R.string.kitchen_suite_journal_hint);
        int pad = Math.round(UiPolishHelper.dpToPx(activity, 16));
        android.widget.LinearLayout container = new android.widget.LinearLayout(activity);
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        container.setPadding(pad, 0, pad, 0);
        container.addView(noteInput);

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_opt_suite_hub)
                .setMessage(summary)
                .setView(container)
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String note = noteInput.getText() != null ? noteInput.getText().toString().trim() : "";
                    if (!note.isEmpty()) {
                        HostingPrepAndJournalUtil.addJournalEntry(
                                activity, recipe.getId(), note, System.currentTimeMillis());
                        Toast.makeText(activity, R.string.kitchen_suite_journal_saved, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    public static void showPairingsDialog(Activity activity, RecipeEntity recipe) {
        if (!(activity.getApplication() instanceof AnnapurnaApp)) {
            renderPairingsList(activity, SmartPairingAndSwapUtil.suggestPairings(recipe, null));
            return;
        }
        ((AnnapurnaApp) activity.getApplication()).getDiskIOExecutor().execute(() -> {
            List<RecipeEntity> vault = AppDatabase.getInstance(activity.getApplicationContext())
                    .recipeDao().getAllRecipesList();
            List<SmartPairingAndSwapUtil.PairingSuggestion> suggestions =
                    SmartPairingAndSwapUtil.suggestPairings(recipe, vault);
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    renderPairingsList(activity, suggestions);
                }
            });
        });
    }

    private static void renderPairingsList(
            Activity activity, List<SmartPairingAndSwapUtil.PairingSuggestion> suggestions) {
        if (suggestions.isEmpty()) {
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.kitchen_tools_opt_pairings)
                    .setMessage(R.string.pairing_empty_message)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        CharSequence[] items = new CharSequence[suggestions.size()];
        for (int i = 0; i < suggestions.size(); i++) {
            SmartPairingAndSwapUtil.PairingSuggestion s = suggestions.get(i);
            String title = s.isInVault()
                    ? activity.getString(R.string.pairing_in_vault_label, s.matchedRecipeName, s.category)
                    : activity.getString(R.string.pairing_idea_label, s.label, s.category);
            items[i] = title + "\n" + s.reason;
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_opt_pairings)
                .setItems(items, (dialog, which) -> {
                    SmartPairingAndSwapUtil.PairingSuggestion picked = suggestions.get(which);
                    if (picked.isInVault()) {
                        Intent intent = new Intent(activity, RecipeDetailActivity.class);
                        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, picked.matchedRecipeId);
                        activity.startActivity(intent);
                    }
                })
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    public static void showGrainSwapsDialog(Context context, RecipeEntity recipe) {
        List<SmartPairingAndSwapUtil.GrainSwap> matched =
                SmartPairingAndSwapUtil.findMatchingGrainSwaps(recipe != null ? recipe.getIngredients() : "");
        List<SmartPairingAndSwapUtil.GrainSwap> display =
                matched.isEmpty() ? SmartPairingAndSwapUtil.getAllGrainSwaps() : matched;
        StringBuilder sb = new StringBuilder();
        if (!matched.isEmpty()) {
            sb.append(context.getString(R.string.grain_swap_matched_header)).append("\n\n");
        }
        for (SmartPairingAndSwapUtil.GrainSwap swap : display) {
            sb.append("* ").append(swap.baseItem).append(" -> ").append(swap.swapOption).append("\n");
            sb.append("  ").append(swap.ratioNote).append(". ").append(swap.hydrationAdjustment).append("\n");
            sb.append("  ").append(swap.textureNote).append("\n\n");
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.kitchen_tools_opt_grain_swaps)
                .setMessage(sb.toString().trim())
                .setPositiveButton(android.R.string.ok, null);
        if (!matched.isEmpty()) {
            builder.setNeutralButton(R.string.grain_swap_show_all, (d, w) -> {
                StringBuilder all = new StringBuilder();
                for (SmartPairingAndSwapUtil.GrainSwap swap : SmartPairingAndSwapUtil.getAllGrainSwaps()) {
                    all.append("* ").append(swap.baseItem).append(" -> ").append(swap.swapOption).append("\n");
                    all.append("  ").append(swap.ratioNote).append(". ").append(swap.hydrationAdjustment).append("\n");
                    all.append("  ").append(swap.textureNote).append("\n\n");
                }
                new MaterialAlertDialogBuilder(context)
                        .setTitle(R.string.kitchen_tools_opt_grain_swaps)
                        .setMessage(all.toString().trim())
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            });
        }
        builder.show();
    }

    public static void showRestaurantComparisonDialog(
            Activity activity, RecipeEntity recipe, @Nullable Runnable onSaved) {
        int times = Math.max(1, recipe.getCookCount());
        SmartPairingAndSwapUtil.RestaurantComparison existing =
                SmartPairingAndSwapUtil.loadComparison(activity, recipe.getId(), times);
        int homeCal = 0;
        if (recipe.getCalories() != null && !recipe.getCalories().trim().isEmpty()) {
            try {
                homeCal = (int) Math.round(Double.parseDouble(recipe.getCalories().trim()));
            } catch (NumberFormatException ignored) {
                // Keep 0 when stored calories cannot be parsed as a number.
            }
        }
        android.widget.LinearLayout box = new android.widget.LinearLayout(activity);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = Math.round(18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);

        if (existing != null) {
            SmartPairingAndSwapUtil.ComparisonSummary s =
                    SmartPairingAndSwapUtil.computeComparisonSummary(homeCal, existing);
            android.widget.TextView summaryView = new android.widget.TextView(activity);
            summaryView.setText(activity.getString(
                    R.string.restaurant_compare_summary_format,
                    s.caloriesSavedPerServing,
                    s.caloriesSavedPercent,
                    String.format(Locale.ROOT, "%.0f", s.moneySavedPerServing),
                    s.totalCaloriesSaved,
                    String.format(Locale.ROOT, "%.0f", s.totalMoneySaved)));
            summaryView.setPadding(0, 0, 0, pad / 2);
            box.addView(summaryView);
        }

        EditText etCal = new EditText(activity);
        etCal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etCal.setHint(R.string.restaurant_compare_cal_hint);
        if (existing != null && existing.restaurantCalories > 0) {
            etCal.setText(String.valueOf(existing.restaurantCalories));
        }
        box.addView(etCal);

        EditText etRestPrice = new EditText(activity);
        etRestPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etRestPrice.setHint(R.string.restaurant_compare_price_hint);
        if (existing != null && existing.restaurantPrice > 0) {
            etRestPrice.setText(String.format(Locale.ROOT, "%.0f", existing.restaurantPrice));
        }
        box.addView(etRestPrice);

        EditText etHomePrice = new EditText(activity);
        etHomePrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etHomePrice.setHint(R.string.restaurant_compare_home_price_hint);
        if (existing != null && existing.homemadePrice > 0) {
            etHomePrice.setText(String.format(Locale.ROOT, "%.0f", existing.homemadePrice));
        }
        box.addView(etHomePrice);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.kitchen_tools_opt_restaurant_compare)
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    int rCal = parseSafeInt(etCal.getText().toString());
                    double rPrice = parseSafeDouble(etRestPrice.getText().toString());
                    double hPrice = parseSafeDouble(etHomePrice.getText().toString());
                    if (rCal <= 0 && rPrice <= 0) {
                        SmartPairingAndSwapUtil.clearComparison(activity, recipe.getId());
                    } else {
                        SmartPairingAndSwapUtil.saveComparison(
                                activity,
                                new SmartPairingAndSwapUtil.RestaurantComparison(
                                        recipe.getId(), rCal, rPrice, hPrice, times));
                    }
                    Toast.makeText(activity, R.string.restaurant_compare_saved, Toast.LENGTH_SHORT).show();
                    if (onSaved != null) onSaved.run();
                })
                .setNegativeButton(android.R.string.cancel, null);
        if (existing != null) {
            builder.setNeutralButton(R.string.action_remove, (d, w) -> {
                SmartPairingAndSwapUtil.clearComparison(activity, recipe.getId());
                if (onSaved != null) onSaved.run();
            });
        }
        builder.show();
    }

    private static int parseSafeInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
    private static double parseSafeDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; }
    }
}
