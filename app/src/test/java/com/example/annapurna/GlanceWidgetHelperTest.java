// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GlanceWidgetHelperTest {

    @Test
    public void formatWidgetTitle_formatsRecipeTitle() {
        assertEquals("Dal Tadka", GlanceWidgetHelper.formatWidgetTitle("Dal Tadka", 1));
        assertEquals("No meal planned", GlanceWidgetHelper.formatWidgetTitle(null, 1));
    }

    @Test
    public void formatItemChecklistSummary_formatsCounts() {
        assertEquals("3 of 5 items checked", GlanceWidgetHelper.formatItemChecklistSummary(3, 5));
        assertEquals("No items", GlanceWidgetHelper.formatItemChecklistSummary(0, 0));
    }
}
