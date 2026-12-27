// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for Bluetooth Low Energy (BLE) smart kitchen scale live weight sync.
 */
public class BluetoothWeightScaleHelper {

    private BluetoothWeightScaleHelper() {
    }

    public static String formatLiveWeightDisplay(double weightGrams, boolean useMetric) {
        if (weightGrams <= 0.0) {
            return "0 g";
        }
        if (useMetric) {
            if (weightGrams >= 1000.0) {
                return String.format(Locale.US, "%.2f kg", weightGrams / 1000.0);
            }
            return String.format(Locale.US, "%.0f g", weightGrams);
        } else {
            double oz = weightGrams * 0.035274;
            if (oz >= 16.0) {
                return String.format(Locale.US, "%.2f lb", oz / 16.0);
            }
            return String.format(Locale.US, "%.1f oz", oz);
        }
    }
}
