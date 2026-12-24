// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for formatting home screen widget interactive checklist and meal plan state.
 */
public final class GlanceWidgetHelper {

    private GlanceWidgetHelper() {
    }

    public static String formatWidgetTitle(String recipeName, int dayOfWeek) {
        if (recipeName == null || recipeName.trim().isEmpty()) {
            return "No meal planned";
        }
        return recipeName.trim();
    }

    public static String formatItemChecklistSummary(int completedItems, int totalItems) {
        if (totalItems <= 0) {
            return "No items";
        }
        return String.format(Locale.US, "%d of %d items checked", completedItems, totalItems);
    }
}
