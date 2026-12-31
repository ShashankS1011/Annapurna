// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;
import android.content.Intent;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dialog helper providing multi shop grocery splitting and bulk buy unit price
 * comparison inside {@link GroceryListActivity}.
 */
public final class GroceryToolsDialogHelper {

    private GroceryToolsDialogHelper() {
    }

    public static void showMenu(Context context, List<GroceryItemEntity> items) {
        showMenu(context, items, null);
    }

    public static void showMenu(Context context, List<GroceryItemEntity> items, Runnable onScanBill) {
        if (context == null) return;
        List<CharSequence> optionsList = new ArrayList<>();
        optionsList.add(context.getString(R.string.grocery_tools_opt_split_shop));
        optionsList.add(context.getString(R.string.grocery_tools_opt_bulk_calc));
        optionsList.add(context.getString(R.string.grocery_tools_opt_export_csv));
        optionsList.add(context.getString(R.string.smart_opt_nl_command));
        optionsList.add(context.getString(R.string.smart_lab_title));
        if (onScanBill != null) {
            optionsList.add(context.getString(R.string.action_import_from_bill));
        }
        CharSequence[] options = optionsList.toArray(new CharSequence[0]);
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.grocery_tools_title)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        showSplitByShopDialog(context, items);
                    } else if (which == 1) {
                        showBulkCalculatorDialog(context);
                    } else if (which == 2) {
                        String csv = CookingCraftAndPantryUtil.toGroceryCsv(items);
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("text/csv");
                        share.putExtra(Intent.EXTRA_TEXT, csv);
                        context.startActivity(Intent.createChooser(
                                share, context.getString(R.string.grocery_tools_opt_export_csv)));
                    } else if (which == 3) {
                        SmartIntelligenceDialogHelper.showNaturalCommandDialog(context);
                    } else if (which == 4) {
                        SmartLabDialogHelper.showGrocerySmartMenu(context);
                    } else if (which == 5 && onScanBill != null) {
                        onScanBill.run();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void showSplitByShopDialog(Context context, List<GroceryItemEntity> items) {
        List<GroceryItemEntity> unchecked = new ArrayList<>();
        if (items != null) {
            for (GroceryItemEntity g : items) {
                if (g != null && !g.isPurchased()) unchecked.add(g);
            }
        }
        if (unchecked.isEmpty()) {
            Toast.makeText(context, R.string.grocery_tools_no_unchecked, Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, List<GroceryItemEntity>> grouped =
                WellnessNutritionAndGroceryUtil.splitGroceryByShop(unchecked);
        List<String> nonEmptyShops = new ArrayList<>();
        List<CharSequence> labels = new ArrayList<>();
        for (Map.Entry<String, List<GroceryItemEntity>> entry : grouped.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                nonEmptyShops.add(entry.getKey());
                labels.add(entry.getKey() + " (" + entry.getValue().size() + ")");
            }
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.grocery_tools_opt_split_shop)
                .setItems(labels.toArray(new CharSequence[0]), (d, idx) -> {
                    String shop = nonEmptyShops.get(idx);
                    List<GroceryItemEntity> shopItems = grouped.get(shop);
                    StringBuilder sb = new StringBuilder(shop).append(":\n");
                    if (shopItems != null) {
                        for (GroceryItemEntity g : shopItems) {
                            sb.append("* ").append(g.getName()).append("\n");
                        }
                    }
                    String text = sb.toString().trim();
                    new MaterialAlertDialogBuilder(context)
                            .setTitle(shop)
                            .setMessage(text)
                            .setPositiveButton(R.string.grocery_tools_share_btn, (sd, sw) -> {
                                Intent share = new Intent(Intent.ACTION_SEND);
                                share.setType("text/plain");
                                share.putExtra(Intent.EXTRA_TEXT, text);
                                context.startActivity(Intent.createChooser(share, shop));
                            })
                            .setNegativeButton(android.R.string.ok, null)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void showBulkCalculatorDialog(Context context) {
        int pad = (int) (16 * context.getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);

        EditText edtGramsA = makeDecimalInput(context, R.string.grocery_bulk_weight_a_hint);
        EditText edtPriceA = makeDecimalInput(context, R.string.grocery_bulk_price_a_hint);
        EditText edtGramsB = makeDecimalInput(context, R.string.grocery_bulk_weight_b_hint);
        EditText edtPriceB = makeDecimalInput(context, R.string.grocery_bulk_price_b_hint);
        box.addView(edtGramsA);
        box.addView(edtPriceA);
        box.addView(edtGramsB);
        box.addView(edtPriceB);

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.grocery_tools_opt_bulk_calc)
                .setView(box)
                .setPositiveButton(R.string.grocery_bulk_compare_btn, (d, w) -> {
                    double ga = parsePositive(edtGramsA);
                    double pa = parsePositive(edtPriceA);
                    double gb = parsePositive(edtGramsB);
                    double pb = parsePositive(edtPriceB);
                    if (ga <= 0 || pa <= 0 || gb <= 0 || pb <= 0) {
                        Toast.makeText(context, R.string.grocery_bulk_invalid_input, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String packA = context.getString(R.string.grocery_bulk_pack_a);
                    String packB = context.getString(R.string.grocery_bulk_pack_b);
                    WellnessNutritionAndGroceryUtil.BulkComparison cmp =
                            WellnessNutritionAndGroceryUtil.compareBulkPrices(packA, ga, pa, packB, gb, pb);
                    String msg = context.getString(
                            R.string.grocery_bulk_result_format,
                            cmp.winnerLabel,
                            cmp.percentSaved,
                            cmp.unitPriceAPer100g,
                            cmp.unitPriceBPer100g);
                    new MaterialAlertDialogBuilder(context)
                            .setTitle(R.string.grocery_tools_opt_bulk_calc)
                            .setMessage(msg)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static EditText makeDecimalInput(Context context, int hintRes) {
        EditText edit = new EditText(context);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        edit.setHint(hintRes);
        return edit;
    }

    private static double parsePositive(EditText edit) {
        String raw = edit.getText() == null ? "" : edit.getText().toString().trim();
        if (raw.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
