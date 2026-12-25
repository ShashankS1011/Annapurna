// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

public interface WebRecipeParserStrategy {

    /**
     * Returns true if this parser strategy can handle the given URL.
     */
    boolean supports(String url);

    /**
     * Parses the HTML content and returns a ParsedWebRecipe object.
     */
    WebRecipeParserUtil.ParsedWebRecipe parse(String url, String html);
}
