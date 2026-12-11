// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class WebRecipeParserUtilTest {

    @Test
    public void testParseSchemaOrgJsonLdGraphRecipe() {
        String html = "<html><head>" +
                "<script type=\"application/ld+json\">" +
                "{" +
                "  \"@context\": \"https://schema.org\"," +
                "  \"@graph\": [" +
                "    { \"@type\": \"WebPage\", \"name\": \"Blog\" }," +
                "    {" +
                "      \"@type\": \"Recipe\"," +
                "      \"name\": \"Masala Chai\"," +
                "      \"author\": { \"@type\": \"Person\", \"name\": \"Chef Asha\" }," +
                "      \"recipeCategory\": \"Beverage\"," +
                "      \"prepTime\": \"PT5M\"," +
                "      \"cookTime\": \"PT10M\"," +
                "      \"recipeYield\": \"4 servings\"," +
                "      \"recipeIngredient\": [\"2 cups Water\", \"1 cup Milk\", \"2 tsp Tea Leaves\"]," +
                "      \"recipeInstructions\": [" +
                "        { \"@type\": \"HowToStep\", \"text\": \"Boil water with spices.\" }," +
                "        { \"@type\": \"HowToStep\", \"text\": \"Add tea leaves and milk.\" }" +
                "      ]," +
                "      \"nutrition\": {" +
                "        \"calories\": \"120 kcal\"," +
                "        \"proteinContent\": \"4 g\"," +
                "        \"carbohydrateContent\": \"14 g\"," +
                "        \"fatContent\": \"5 g\"" +
                "      }," +
                "      \"image\": [\"https://example.com/chai.jpg\"]" +
                "    }" +
                "  ]" +
                "}" +
                "</script>" +
                "</head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertTrue(parsed.hasRichDetails);
        assertEquals("Masala Chai", parsed.name);
        assertEquals("Chef Asha", parsed.chef);
        assertEquals("Beverages", WebRecipeParserUtil.mapWebCategoryToAppCategory(parsed.category));
        assertEquals(5, parsed.prepTimeMinutes);
        assertEquals(10, parsed.cookTimeMinutes);
        assertEquals(4, parsed.servings);
        assertEquals("2 cups Water\n1 cup Milk\n2 tsp Tea Leaves", parsed.ingredients);
        assertEquals("1. Boil water with spices.\n2. Add tea leaves and milk.", parsed.instructions);
        assertEquals("120", parsed.calories);
        assertEquals("4", parsed.protein);
        assertEquals("14", parsed.carbs);
        assertEquals("5", parsed.fats);
        assertEquals("https://example.com/chai.jpg", parsed.thumbnailUrl);
    }

    @Test
    public void testOpenGraphFallbackWithoutJsonLd() {
        String html = "<html><head>" +
                "<meta property=\"og:title\" content=\"Homemade Gulab Jamun &amp; Syrup\" />" +
                "<meta property=\"og:image\" content=\"https://example.com/jamun.jpg\" />" +
                "</head><body></body></html>";

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(html);

        assertFalse(parsed.hasRichDetails);
        assertEquals("Homemade Gulab Jamun & Syrup", parsed.name);
        assertEquals("https://example.com/jamun.jpg", parsed.thumbnailUrl);
    }

    @Test
    public void testTitleFallbackReversedMetaAndAdversarialHtml() {
        StringBuilder adversarial = new StringBuilder("<html><head>");
        for (int i = 0; i < 500; i++) {
            adversarial.append("<script type='text/plain'><meta property='og:title' ").append(i);
        }
        adversarial.append("<meta content=\"<b>Palak</b>   Paneer\" property=\"og:title\" />");
        adversarial.append("</head><body></body></html>");

        WebRecipeParserUtil.ParsedWebRecipe parsed = WebRecipeParserUtil.parseHtml(adversarial.toString());
        assertEquals("Palak Paneer", parsed.name);

        WebRecipeParserUtil.ParsedWebRecipe titleOnly = WebRecipeParserUtil.parseHtml(
                "<html><head><title>  Dal   Tadka Recipe </title></head></html>"
        );
        assertEquals("Dal Tadka Recipe", titleOnly.name);
    }
}
