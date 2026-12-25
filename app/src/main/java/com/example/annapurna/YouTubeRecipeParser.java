// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

public class YouTubeRecipeParser implements WebRecipeParserStrategy {

    @Override
    public boolean supports(String url) {
        return LinkParserUtil.isValidYouTubeVideoUrl(url);
    }

    @Override
    public WebRecipeParserUtil.ParsedWebRecipe parse(String url, String html) {
        String videoId = LinkParserUtil.extractYouTubeId(url);
        return WebRecipeParserUtil.parseYouTubeHtml(html, videoId);
    }
}
