// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

public class InstagramRecipeParser implements WebRecipeParserStrategy {

    @Override
    public boolean supports(String url) {
        return LinkParserUtil.isValidInstagramPostUrl(url);
    }

    @Override
    public WebRecipeParserUtil.ParsedWebRecipe parse(String url, String html) {
        return WebRecipeParserUtil.parseInstagramHtml(html);
    }
}
