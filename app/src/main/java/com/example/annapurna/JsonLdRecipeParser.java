// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

public class JsonLdRecipeParser implements WebRecipeParserStrategy {

    @Override
    public boolean supports(String url) {
        if (url == null || url.isEmpty()) return false;
        String source = LinkParserUtil.detectSource(url);
        return !LinkParserUtil.isSocialSource(source);
    }

    @Override
    public WebRecipeParserUtil.ParsedWebRecipe parse(String url, String html) {
        return WebRecipeParserUtil.parseHtml(html);
    }
}
