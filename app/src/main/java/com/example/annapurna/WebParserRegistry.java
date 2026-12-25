// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;

public class WebParserRegistry {

    private static final List<WebRecipeParserStrategy> strategies = new ArrayList<>();

    static {
        strategies.add(new YouTubeRecipeParser());
        strategies.add(new InstagramRecipeParser());
        strategies.add(new JsonLdRecipeParser());
    }

    public static WebRecipeParserStrategy getStrategyForUrl(String url) {
        for (WebRecipeParserStrategy strategy : strategies) {
            if (strategy.supports(url)) {
                return strategy;
            }
        }
        return new JsonLdRecipeParser(); // fallback
    }

    public static WebRecipeParserUtil.ParsedWebRecipe parseUrl(String url, String html) {
        WebRecipeParserStrategy strategy = getStrategyForUrl(url);
        return strategy.parse(url, html);
    }
}
