// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Utility for computing macro nutritional chart angles and pie chart arc sweeps for ComposeView.
 */
public final class MacroNutritionalChartHelper {

    private MacroNutritionalChartHelper() {
    }

    public static class ChartAngles {
        private final float proteinSweepAngle;
        private final float carbsSweepAngle;
        private final float fatsSweepAngle;

        public ChartAngles(float proteinSweepAngle, float carbsSweepAngle, float fatsSweepAngle) {
            this.proteinSweepAngle = proteinSweepAngle;
            this.carbsSweepAngle = carbsSweepAngle;
            this.fatsSweepAngle = fatsSweepAngle;
        }

        public float getProteinSweepAngle() {
            return proteinSweepAngle;
        }

        public float getCarbsSweepAngle() {
            return carbsSweepAngle;
        }

        public float getFatsSweepAngle() {
            return fatsSweepAngle;
        }
    }

    public static ChartAngles calculateSweepAngles(double proteinGrams, double carbsGrams, double fatsGrams) {
        double proteinCals = Math.max(0.0, proteinGrams) * 4.0;
        double carbsCals = Math.max(0.0, carbsGrams) * 4.0;
        double fatsCals = Math.max(0.0, fatsGrams) * 9.0;
        double totalCals = proteinCals + carbsCals + fatsCals;

        if (totalCals <= 0.0) {
            return new ChartAngles(0f, 0f, 0f);
        }

        float proteinAngle = (float) ((proteinCals / totalCals) * 360.0);
        float carbsAngle = (float) ((carbsCals / totalCals) * 360.0);
        float fatsAngle = (float) ((fatsCals / totalCals) * 360.0);

        return new ChartAngles(proteinAngle, carbsAngle, fatsAngle);
    }
}
