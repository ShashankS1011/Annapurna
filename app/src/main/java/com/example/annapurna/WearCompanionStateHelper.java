// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Utility for formatting smartwatch active step titles and timer state for Wear OS companion tiles.
 */
public final class WearCompanionStateHelper {

    private WearCompanionStateHelper() {
    }

    public static String formatWearStepTitle(int stepIndex, int totalSteps, String stepText) {
        if (stepText == null || stepText.trim().isEmpty()) {
            return "No instruction";
        }
        if (totalSteps <= 0) {
            return stepText.trim();
        }
        return String.format(Locale.US, "Step %d/%d: %s", Math.max(1, stepIndex), totalSteps, stepText.trim());
    }

    public static String formatWearTimerStatus(long remainingSeconds) {
        if (remainingSeconds <= 0L) {
            return "00:00";
        }
        long mins = remainingSeconds / 60L;
        long secs = remainingSeconds % 60L;
        return String.format(Locale.US, "%02d:%02d", mins, secs);
    }

    /**
     * Formats smartwatch active cooking step payload for Wear OS wrist display sync.
     */
    public static String formatWearStepChecklistPayload(String recipeName, int currentStep, int totalSteps, String stepText) {
        String name = recipeName != null ? recipeName : "Recipe";
        String formattedStep = formatWearStepTitle(currentStep, totalSteps, stepText);
        return "WEAR_SYNC|recipe=" + name + "|" + formattedStep;
    }
}
