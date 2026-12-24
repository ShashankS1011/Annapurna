// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

/**
 * Utility for window size classification and adaptive two-pane layout support.
 */
public final class AdaptiveLayoutHelper {

    public static final int COMPACT_MAX_DP = 599;
    public static final int MEDIUM_MAX_DP = 839;

    public enum WindowSizeClass {
        COMPACT,
        MEDIUM,
        EXPANDED
    }

    private AdaptiveLayoutHelper() {
    }

    public static WindowSizeClass classifyWindowWidth(int widthDp) {
        if (widthDp < 600) {
            return WindowSizeClass.COMPACT;
        } else if (widthDp < 840) {
            return WindowSizeClass.MEDIUM;
        } else {
            return WindowSizeClass.EXPANDED;
        }
    }

    public static boolean isDualPaneSupported(WindowSizeClass sizeClass, boolean isFolded) {
        if (isFolded) {
            return false;
        }
        return sizeClass == WindowSizeClass.MEDIUM || sizeClass == WindowSizeClass.EXPANDED;
    }
}
