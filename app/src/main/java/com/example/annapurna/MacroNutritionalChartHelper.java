// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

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
        double pCal = Math.max(0, proteinGrams) * 4.0;
        double cCal = Math.max(0, carbsGrams) * 4.0;
        double fCal = Math.max(0, fatsGrams) * 9.0;
        double totalCal = pCal + cCal + fCal;

        if (totalCal <= 0) {
            return new ChartAngles(0f, 0f, 0f);
        }

        float pAngle = (float) ((pCal / totalCal) * 360.0);
        float cAngle = (float) ((cCal / totalCal) * 360.0);
        float fAngle = Math.max(0f, 360.0f - (pAngle + cAngle));

        return new ChartAngles(pAngle, cAngle, fAngle);
    }

    /**
     * Calculates 5-axis nutritional radar chart vertex ratios relative to RDI targets.
     */
    public static float[] calculateRadarChartAngles(double protein, double carbs, double fats, double fiber, double sodium) {
        float rProtein = (float) Math.min(1.0, Math.max(0.0, protein / 50.0));
        float rCarbs = (float) Math.min(1.0, Math.max(0.0, carbs / 275.0));
        float rFats = (float) Math.min(1.0, Math.max(0.0, fats / 78.0));
        float rFiber = (float) Math.min(1.0, Math.max(0.0, fiber / 28.0));
        float rSodium = (float) Math.min(1.0, Math.max(0.0, sodium / 2300.0));
        return new float[]{rProtein, rCarbs, rFats, rFiber, rSodium};
    }

    public static float[] calculatePieSweepAngles(int proteinPct, int carbsPct, int fatsPct) {
        ChartAngles angles = calculateSweepAngles(proteinPct, carbsPct, fatsPct);
        return new float[]{angles.getProteinSweepAngle(), angles.getCarbsSweepAngle(), angles.getFatsSweepAngle()};
    }
}
