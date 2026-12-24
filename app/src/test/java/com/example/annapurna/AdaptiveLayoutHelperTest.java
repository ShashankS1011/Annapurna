// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AdaptiveLayoutHelperTest {

    @Test
    public void classifyWindowWidth_classifiesCompactMediumExpanded() {
        assertEquals(AdaptiveLayoutHelper.WindowSizeClass.COMPACT, AdaptiveLayoutHelper.classifyWindowWidth(411));
        assertEquals(AdaptiveLayoutHelper.WindowSizeClass.MEDIUM, AdaptiveLayoutHelper.classifyWindowWidth(700));
        assertEquals(AdaptiveLayoutHelper.WindowSizeClass.EXPANDED, AdaptiveLayoutHelper.classifyWindowWidth(1024));
    }

    @Test
    public void isDualPaneSupported_respectsFoldState() {
        assertTrue(AdaptiveLayoutHelper.isDualPaneSupported(AdaptiveLayoutHelper.WindowSizeClass.MEDIUM, false));
        assertFalse(AdaptiveLayoutHelper.isDualPaneSupported(AdaptiveLayoutHelper.WindowSizeClass.MEDIUM, true));
        assertFalse(AdaptiveLayoutHelper.isDualPaneSupported(AdaptiveLayoutHelper.WindowSizeClass.COMPACT, false));
    }
}
