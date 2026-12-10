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
}
