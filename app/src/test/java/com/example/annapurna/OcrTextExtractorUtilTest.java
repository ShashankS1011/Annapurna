// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class OcrTextExtractorUtilTest {

    @Test
    public void parseScannedText_extractsTitleIngredientsAndInstructions() {
        String raw = "Paneer Tikka\n\nIngredients:\n• 200g Paneer\n• 1 cup Yogurt\n\nInstructions:\n1. Marinate paneer in yogurt.\n2. Grill for 15 mins.";
        OcrTextExtractorUtil.ParsedOcrRecipe recipe = OcrTextExtractorUtil.parseScannedText(raw);

        assertEquals("Paneer Tikka", recipe.getTitle());
        assertEquals(2, recipe.getIngredients().size());
        assertEquals("200g Paneer", recipe.getIngredients().get(0));
        assertEquals(2, recipe.getInstructions().size());
        assertEquals("Marinate paneer in yogurt.", recipe.getInstructions().get(0));
    }

    @Test
    public void parseScannedText_handlesNullAndEmptyInput() {
        OcrTextExtractorUtil.ParsedOcrRecipe empty = OcrTextExtractorUtil.parseScannedText(null);
        assertEquals("", empty.getTitle());
        assertTrue(empty.getIngredients().isEmpty());
        assertTrue(empty.getInstructions().isEmpty());
    }
}
