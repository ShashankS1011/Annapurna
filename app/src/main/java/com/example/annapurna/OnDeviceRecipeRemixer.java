// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for generating local AI recipe variations (e.g. Air Fryer adaptation, Vegan substitute).
 */
public class OnDeviceRecipeRemixer {

    private OnDeviceRecipeRemixer() {
    }

    public static String generateVariationPrompt(RecipeEntity recipe, String targetVariationStyle) {
        if (recipe == null) return "System: Recipe Remixer";
        String name = recipe.getName() != null ? recipe.getName() : "Recipe";
        String style = targetVariationStyle != null ? targetVariationStyle : "Air Fryer Mode";
        return String.format(Locale.US, "REMIX_PROMPT|name=%s|style=%s", name, style);
    }
}
