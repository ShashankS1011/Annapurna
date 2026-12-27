// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for ARCore countertop step instruction and timer projection overlays.
 */
public class ArStepProjectionOverlay {

    private ArStepProjectionOverlay() {
    }

    public static String formatArProjectionPayload(int stepNumber, String instruction, String timerText) {
        String step = instruction != null ? instruction.trim() : "";
        String timer = timerText != null ? timerText : "--:--";
        return String.format(Locale.US, "AR_PROJECTION|step=%d|text=%s|timer=%s", stepNumber, step, timer);
    }
}
