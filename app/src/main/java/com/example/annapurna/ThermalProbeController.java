// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Controller helper for BLE food thermometer probe internal temperature monitoring.
 */
public class ThermalProbeController {

    private ThermalProbeController() {
    }

    public static boolean isTargetTemperatureReached(double currentTempF, double targetTempF) {
        return currentTempF >= targetTempF && targetTempF > 0.0;
    }

    public static String formatProbeTemperatureDisplay(double tempF, boolean useCelsius) {
        if (tempF <= 0.0) {
            return "--";
        }
        if (useCelsius) {
            double tempC = (tempF - 32.0) * (5.0 / 9.0);
            return String.format(Locale.US, "%.1f C", tempC);
        }
        return String.format(Locale.US, "%.1f F", tempF);
    }
}
