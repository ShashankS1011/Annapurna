// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WebRecipeParserCleanTest {

    @Test
    public void testCleanHtmlTextNormalizesAndStripsTags() {
        assertEquals("Palak Paneer & Roti", WebRecipeParserUtil.cleanHtmlText("  <b>Palak</b>   Paneer &amp; Roti  "));
        assertEquals("Dal Tadka", WebRecipeParserUtil.cleanHtmlText("<p>Dal</p>\n\t<span>Tadka</span>"));
        assertEquals("A < B", WebRecipeParserUtil.cleanHtmlText("A < B"));
        assertEquals("", WebRecipeParserUtil.cleanHtmlText(null));
    }

    @Test
    public void testCleanHtmlTextLinearTimeOnUnclosedAndRepeatedTags() {
        StringBuilder sb = new StringBuilder();
        for (int idx = 0; idx < 2000; idx++) {
            sb.append("<tag ");
        }
        sb.append("Chai");
        String cleaned = WebRecipeParserUtil.cleanHtmlText(sb.toString());
        assertEquals(sb.toString().trim(), cleaned);
    }

    @Test
    public void testParseIsoDurationAndCategoryMapping() {
        assertEquals(75, WebRecipeParserUtil.parseIsoDurationMinutes("PT1H15M"));
        assertEquals(16, WebRecipeParserUtil.parseIsoDurationMinutes("PT15M45S"));
        assertEquals(0, WebRecipeParserUtil.parseIsoDurationMinutes("invalid"));
        assertEquals("Beverages", WebRecipeParserUtil.mapWebCategoryToAppCategory("Indian Tea / Beverage"));
        assertEquals("Sweets", WebRecipeParserUtil.mapWebCategoryToAppCategory("Festival Mithai"));
    }

    @Test
    public void testParseYouTubeHtmlAndDescriptionSections() {
        String html = "<html><head>"
                + "<meta property=\"og:title\" content=\"Masala Chai Recipe - YouTube\">"
                + "<link itemprop=\"name\" content=\"Chef Ranveer\">"
                + "</head><body><script>var yt = {\"shortDescription\":\"Quick evening chai! Serves 4\\n\\nIngredients:\\n- 2 cups water\\n- 2 tsp tea leaves\\n\\nMethod:\\n1. Boil water with ginger.\\n2. Add milk and simmer.\"};</script></body></html>";
        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseYouTubeHtml(html, "abc123");
        assertEquals("Masala Chai Recipe", parsed.name);
        assertEquals("Chef Ranveer", parsed.chef);
        assertEquals(4, parsed.servings);
        assertEquals("Beverages", parsed.category);
        assertEquals("2 cups water\n2 tsp tea leaves", parsed.ingredients);
        assertEquals("1. Boil water with ginger.\n2. Add milk and simmer.", parsed.instructions);
        assertEquals("https://img.youtube.com/vi/abc123/hqdefault.jpg", parsed.thumbnailUrl);
    }

    @Test
    public void testParseInstagramHtmlCaption() {
        String html = "<html><head>"
                + "<meta property=\"og:title\" content=\"Grandma Kitchen on Instagram: &quot;Crispy Poha Recipe&quot;\">"
                + "<meta property=\"og:description\" content=\"10K likes, 45 comments - grandmakitchen on June 1, 2026: &quot;Crispy Poha Breakfast\\nIngredients:\\n- 2 cups flattened rice\\n- 1 tsp mustard seeds\\nInstructions:\\nRinse poha and temper spices.&quot;\">"
                + "<meta property=\"og:image\" content=\"https://cdn.example.com/poha.jpg\">"
                + "</head></html>";
        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseInstagramHtml(html);
        assertEquals("grandmakitchen", parsed.chef);
        assertEquals("Crispy Poha Breakfast", parsed.name);
        assertEquals("Breakfast", parsed.category);
        assertEquals("https://cdn.example.com/poha.jpg", parsed.thumbnailUrl);
        assertEquals("2 cups flattened rice\n1 tsp mustard seeds", parsed.ingredients);
        assertEquals("1. Rinse poha and temper spices.", parsed.instructions);
    }

    @Test
    public void testExtractServingsHintAndLinearTimeSafety() {
        assertEquals(4, WebRecipeParserUtil.extractServingsHint("Serves 4"));
        assertEquals(6, WebRecipeParserUtil.extractServingsHint("Serves: 6 people"));
        assertEquals(3, WebRecipeParserUtil.extractServingsHint("Makes 3 servings"));
        assertEquals(1, WebRecipeParserUtil.extractServingsHint("1 serving"));
        assertEquals(0, WebRecipeParserUtil.extractServingsHint("No count here"));

        StringBuilder evilServes = new StringBuilder("serves");
        StringBuilder evilDigits = new StringBuilder();
        for (int i = 0; i < 20000; i++) {
            evilServes.append(' ');
            evilDigits.append('9');
        }
        evilDigits.append("servings");
        assertEquals(0, WebRecipeParserUtil.extractServingsHint(evilServes.toString()));
        assertEquals(0, WebRecipeParserUtil.extractServingsHint(evilDigits.toString()));
    }

    @Test
    public void testYouTubeOwnerChannelAndTimeHints() {
        String html = "<html><head><meta property=\"og:title\" content=\"Aloo Paratha - YouTube\"></head>"
                + "<body><script>var ytInitialPlayerResponse = {\"ownerChannelName\":\"Mom Kitchen\","
                + "\"shortDescription\":\"Prep time: 15 mins\\nCook time: 20 min\\nServes 4\"};</script></body></html>";
        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseYouTubeHtml(html, "vid99");
        assertEquals("Aloo Paratha", parsed.name);
        assertEquals("Mom Kitchen", parsed.chef);
        assertEquals(15, parsed.prepTimeMinutes);
        assertEquals(20, parsed.cookTimeMinutes);
        assertEquals(4, parsed.servings);
        assertEquals("Breakfast", parsed.category);
    }

    @Test
    public void testInstagramEmbedCaptionedAndLoginWallNoise() {
        String embedHtml = "<html><body>"
                + "<img class=\"EmbeddedMediaImage\" src=\"https://cdn.example.com/reel_cover.jpg\"/>"
                + "<span class=\"UsernameText\">chef_ananya</span>"
                + "<div class=\"Caption\"><a class=\"CaptionUsername\">chef_ananya</a>"
                + "Crispy Sabudana Vada<br/>Prep: 20 mins<br/>Ingredients:<br/>- 1 cup sabudana<br/>Method:<br/>1. Fry until golden.</div>"
                + "</body></html>";
        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseInstagramHtml(embedHtml);
        assertEquals("chef_ananya", parsed.chef);
        assertEquals("Crispy Sabudana Vada", parsed.name);
        assertEquals("https://cdn.example.com/reel_cover.jpg", parsed.thumbnailUrl);
        assertEquals(20, parsed.prepTimeMinutes);
        assertEquals("1 cup sabudana", parsed.ingredients);
        assertEquals("1. Fry until golden.", parsed.instructions);

        String loginHtml = "<html><head><meta property=\"og:title\" content=\"Login • Instagram\"></head></html>";
        WebRecipeParserUtil.ParsedWebRecipe loginParsed = WebRecipeParserUtil.parseInstagramHtml(loginHtml);
        assertEquals("", loginParsed.name);

        String authorOnlyHtml = "<html><head><meta property=\"og:title\" content=\"Ranveer Brar on Instagram\"></head></html>";
        WebRecipeParserUtil.ParsedWebRecipe authorOnlyParsed = WebRecipeParserUtil.parseInstagramHtml(authorOnlyHtml);
        assertEquals("Ranveer Brar", authorOnlyParsed.chef);
        assertEquals("", authorOnlyParsed.name);
        assertEquals("", authorOnlyParsed.notes);
    }
}
