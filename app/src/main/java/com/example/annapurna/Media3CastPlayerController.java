// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Controller helper for Media3 Chromecast kitchen TV display streaming.
 */
public class Media3CastPlayerController {

    private Media3CastPlayerController() {
    }

    public static String formatCastSessionPayload(String recipeTitle, String videoUrl, long currentPositionMs) {
        String title = recipeTitle != null ? recipeTitle : "Recipe";
        String url = videoUrl != null ? videoUrl : "";
        return String.format(Locale.US, "MEDIA3_CAST|title=%s|url=%s|pos=%d", title, url, Math.max(0L, currentPositionMs));
    }
}
