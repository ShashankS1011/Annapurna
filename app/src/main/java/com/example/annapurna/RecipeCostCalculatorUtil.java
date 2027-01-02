// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Estimates recipe costs from grocery unit prices in a single currency. */
public final class RecipeCostCalculatorUtil {

    private static final Pattern QUALIFIER = Pattern.compile(" (?:to taste|as needed)$");
    private static final Pattern UNPARSED_AMOUNT = Pattern.compile("^[+-]?\\d");

    private RecipeCostCalculatorUtil() {
    }

    /**
     * Prices are keyed by ingredient name and must match the unit written in the recipe.
     * For example, supply the price per cup for "2 cups Rice" and per gram for "200g Paneer".
     * An unquantified item counts once. Missing, negative or non-finite prices use
     * the fallback price. Pass zero as the fallback to omit unpriced items.
     * Use {@link RecipeScalerUtil#parseIngredientLines(String)} for stored recipe text.
     */
    public static double calculateRecipeTotalCost(
            List<String> ingredientLines, Map<String, Double> unitPrices, double defaultPrice) {
        if (ingredientLines == null || unitPrices == null) return 0.0;

        Map<String, Double> prices = new HashMap<>();
        for (Map.Entry<String, Double> entry : unitPrices.entrySet()) {
            Double price = entry.getValue();
            if (entry.getKey() != null && price != null && Double.isFinite(price) && price >= 0) {
                prices.put(GroceryMergeAndAisleHelper.normalizeItemKey(entry.getKey()), price);
            }
        }

        double fallback = Double.isFinite(defaultPrice) && defaultPrice > 0 ? defaultPrice : 0.0;
        BigDecimal total = BigDecimal.ZERO;
        for (String line : ingredientLines) {
            if (line == null || line.trim().isEmpty()) continue;
            GroceryMergeAndAisleHelper.ParsedName item = GroceryMergeAndAisleHelper.parseGroceryName(line);
            // A range or malformed leading amount has no single priceable quantity.
            if (item.quantity == null && UNPARSED_AMOUNT.matcher(item.base).lookingAt()) continue;
            String key = QUALIFIER.matcher(item.key).replaceFirst("");
            // The grocery parser leaves produce sold by the bunch in the item name.
            if (item.quantity != null && key.startsWith("bunch ")) {
                key = key.substring("bunch ".length());
            }
            if (key.isEmpty()) continue;

            double quantity = item.quantity == null ? 1.0 : item.quantity.displayAmount();
            double price = prices.getOrDefault(key, fallback);
            total = total.add(BigDecimal.valueOf(quantity).multiply(BigDecimal.valueOf(price)));
        }
        return total.doubleValue();
    }

    /** Keeps the unrounded share until the caller formats it for display. */
    public static double calculateCostPerServing(double totalCost, int servings) {
        if (servings <= 0 || !Double.isFinite(totalCost) || totalCost <= 0) return 0.0;
        return totalCost / servings;
    }

    public static CostBreakdown calculateCostBreakdown(
            List<String> ingredientLines, Map<String, Double> unitPrices,
            double defaultPrice, int servings) {
        double total = calculateRecipeTotalCost(ingredientLines, unitPrices, defaultPrice);
        return new CostBreakdown(total, calculateCostPerServing(total, servings));
    }

    /**
     * Prefixes the supplied symbol (e.g. ₹, $, €) without converting currencies.
     * Uses comma grouping, a decimal point and 0 to 10 fractional digits.
     */
    public static String formatCurrency(double amount, String currencySymbol, int decimalPlaces) {
        if (!Double.isFinite(amount)) return "";
        int digits = Math.max(0, Math.min(10, decimalPlaces));
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(digits);
        format.setMaximumFractionDigits(digits);
        BigDecimal rounded = BigDecimal.valueOf(amount).setScale(digits, RoundingMode.HALF_UP);
        String symbol = currencySymbol == null ? "" : currencySymbol;
        return (rounded.signum() < 0 ? "-" : "") + symbol + format.format(rounded.abs());
    }

    public static String formatINR(double amount) {
        return formatCurrency(amount, "₹", 2);
    }

    public static String formatUSD(double amount) {
        return formatCurrency(amount, "$", 2);
    }

    public static String formatEUR(double amount) {
        return formatCurrency(amount, "€", 2);
    }

    public static final class CostBreakdown {
        private final double totalCost;
        private final double costPerServing;

        private CostBreakdown(double totalCost, double costPerServing) {
            this.totalCost = totalCost;
            this.costPerServing = costPerServing;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public double getCostPerServing() {
            return costPerServing;
        }
    }
}
