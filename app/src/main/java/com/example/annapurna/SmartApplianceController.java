// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for smart oven preheat and Matter / Home Assistant appliance automation commands.
 */
public class SmartApplianceController {

    private SmartApplianceController() {
    }

    public static String formatPreheatCommandPayload(String applianceName, int targetTempF) {
        String name = applianceName != null ? applianceName : "Smart Oven";
        int temp = Math.max(100, Math.min(550, targetTempF));
        return String.format(Locale.US, "MATTER_PREHEAT|appliance=%s|tempF=%d", name, temp);
    }
}
