// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for camera meal photo volume and macro calorie estimations.
 */
public class MealPhotoNutritionEstimator {

    private MealPhotoNutritionEstimator() {
    }

    public static String formatEstimatedMealCalorieSummary(double estimatedVolumeMl, int baseCalories) {
        double vol = Math.max(50.0, estimatedVolumeMl);
        int totalCal = (int) Math.round(baseCalories * (vol / 250.0));
        return String.format(Locale.US, "Estimated Portion: %.0f ml (~%d kcal)", vol, totalCal);
    }
}
