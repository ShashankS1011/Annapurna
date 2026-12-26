// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.List;
import java.util.Locale;

/**
 * Engine helper for comparing grocery store chain prices and calculating price per serving.
 */
public class GroceryPriceComparer {

    private GroceryPriceComparer() {
    }

    public static double calculateEstimatedRecipeCost(List<GroceryItemEntity> items, double averagePricePerItem) {
        if (items == null || items.isEmpty()) return 0.0;
        int count = 0;
        for (GroceryItemEntity item : items) {
            if (item != null && !item.isPurchased()) {
                count++;
            }
        }
        return count * Math.max(0.50, averagePricePerItem);
    }

    public static String formatCostPerServingDisplay(double totalCost, int servings) {
        int s = Math.max(1, servings);
        double costPerServing = totalCost / s;
        return String.format(Locale.US, "$%.2f / serving", costPerServing);
    }
}
