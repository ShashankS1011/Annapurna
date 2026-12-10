package com.example.annapurna;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses Schema.org JSON-LD Recipe metadata, OpenGraph tags, and HTML titles
 * from recipe web pages without requiring external HTML parsing libraries.
 */
public class WebRecipeParserUtil {

    public static class ParsedWebRecipe {
        public String name = "";
        public String chef = "";
        public String category = "";
        public String ingredients = "";
        public String instructions = "";
        public int prepTimeMinutes = 0;
        public int cookTimeMinutes = 0;
        public int servings = 0;
        public String calories = "";
        public String protein = "";
        public String carbs = "";
        public String fats = "";
        public String thumbnailUrl = "";
        public boolean hasRichDetails = false;
    }

    private static final int MAX_HTML_LENGTH = 2_000_000;

    private static final Pattern ISO_DURATION_PATTERN = Pattern.compile(
            "P(?:\\d+D)?T?(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?",
            Pattern.CASE_INSENSITIVE
    );

    public static ParsedWebRecipe parseHtml(String html) {
        ParsedWebRecipe result = new ParsedWebRecipe();
        if (html == null || html.trim().isEmpty()) {
            return result;
        }
        String boundedHtml = html.length() > MAX_HTML_LENGTH ? html.substring(0, MAX_HTML_LENGTH) : html;
        String lowerHtml = boundedHtml.toLowerCase(Locale.ROOT);

        int searchFrom = 0;
        while (searchFrom < lowerHtml.length()) {
            int scriptStart = lowerHtml.indexOf("<script", searchFrom);
            if (scriptStart < 0) break;
            int tagEnd = boundedHtml.indexOf('>', scriptStart + 7);
            if (tagEnd < 0) break;

            String openTagLower = lowerHtml.substring(scriptStart, tagEnd + 1);
            int scriptClose = lowerHtml.indexOf("</script", tagEnd + 1);
            if (scriptClose < 0) break;
            int scriptCloseEnd = boundedHtml.indexOf('>', scriptClose + 8);
            searchFrom = scriptCloseEnd >= 0 ? scriptCloseEnd + 1 : scriptClose + 8;

            if (openTagLower.contains("application/ld+json")) {
                String jsonBlock = boundedHtml.substring(tagEnd + 1, scriptClose).trim();
                JSONObject recipeObj = findRecipeNode(jsonBlock);
                if (recipeObj != null) {
                    populateFromJsonLd(recipeObj, result);
                    if (!result.name.isEmpty()) {
                        return result;
                    }
                }
            }
        }

        // Fallback to OpenGraph / <title> using linear-time scanning
        String ogTitle = extractMetaPropertyContent(boundedHtml, lowerHtml, "og:title");
        if (!ogTitle.isEmpty()) {
            result.name = cleanHtmlText(ogTitle);
        }
        if (result.name.isEmpty()) {
            String titleInner = extractTitleTagText(boundedHtml, lowerHtml);
            if (!titleInner.isEmpty()) {
                result.name = cleanHtmlText(titleInner);
            }
        }
        String ogImage = extractMetaPropertyContent(boundedHtml, lowerHtml, "og:image");
        if (!ogImage.isEmpty()) {
            result.thumbnailUrl = cleanHtmlText(ogImage);
        }
        return result;
    }

    private static String extractMetaPropertyContent(String html, String lowerHtml, String propertyValue) {
        int searchFrom = 0;
        while (searchFrom < lowerHtml.length()) {
            int metaStart = lowerHtml.indexOf("<meta", searchFrom);
            if (metaStart < 0) break;
            int tagEnd = findTagCloseIndex(html, metaStart + 5);
            if (tagEnd < 0) break;
            searchFrom = tagEnd + 1;

            String tag = html.substring(metaStart, tagEnd + 1);
            String lowerTag = lowerHtml.substring(metaStart, tagEnd + 1);
            String prop = extractHtmlAttribute(tag, lowerTag, "property");
            if (propertyValue.equalsIgnoreCase(prop)) {
                String content = extractHtmlAttribute(tag, lowerTag, "content");
                if (!content.isEmpty()) {
                    return content;
                }
            }
        }
        return "";
    }

    private static String extractTitleTagText(String html, String lowerHtml) {
        String openPrefix = "<title";
        String closePrefix = "</title";
        int searchFrom = 0;
        while (searchFrom < lowerHtml.length()) {
            int start = lowerHtml.indexOf(openPrefix, searchFrom);
            if (start < 0) break;
            int afterName = start + openPrefix.length();
            if (afterName >= lowerHtml.length()) break;
            char boundary = lowerHtml.charAt(afterName);
            if (boundary != '>' && !Character.isWhitespace(boundary)) {
                searchFrom = afterName;
                continue;
            }
            int tagEnd = findTagCloseIndex(html, afterName);
            if (tagEnd < 0) break;
            int closeStart = lowerHtml.indexOf(closePrefix, tagEnd + 1);
            if (closeStart < 0) break;
            return html.substring(tagEnd + 1, closeStart);
        }
        return "";
    }

    private static int findTagCloseIndex(String html, int fromIndex) {
        char activeQuote = 0;
        for (int i = fromIndex; i < html.length(); i++) {
            char c = html.charAt(i);
            if (activeQuote != 0) {
                if (c == activeQuote) activeQuote = 0;
            } else {
                if (c == '"' || c == '\'') {
                    activeQuote = c;
                } else if (c == '>') {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String extractHtmlAttribute(String tag, String lowerTag, String attrName) {
        int searchFrom = 0;
        while (searchFrom < lowerTag.length()) {
            int idx = lowerTag.indexOf(attrName, searchFrom);
            if (idx < 0) return "";
            if (idx > 0 && Character.isLetterOrDigit(lowerTag.charAt(idx - 1))) {
                searchFrom = idx + attrName.length();
                continue;
            }
            int pos = idx + attrName.length();
            while (pos < lowerTag.length() && Character.isWhitespace(lowerTag.charAt(pos))) pos++;
            if (pos >= lowerTag.length() || lowerTag.charAt(pos) != '=') {
                searchFrom = pos;
                continue;
            }
            pos++;
            while (pos < lowerTag.length() && Character.isWhitespace(lowerTag.charAt(pos))) pos++;
            if (pos >= tag.length()) return "";

            char quote = tag.charAt(pos);
            if (quote == '"' || quote == '\'') {
                int end = tag.indexOf(quote, pos + 1);
                return end > pos ? tag.substring(pos + 1, end) : "";
            } else {
                int end = pos;
                while (end < tag.length() && !Character.isWhitespace(tag.charAt(end)) && tag.charAt(end) != '>') {
                    end++;
                }
                return tag.substring(pos, end);
            }
        }
        return "";
    }

    private static JSONObject findRecipeNode(String rawJson) {
        try {
            if (rawJson.startsWith("[")) {
                return findRecipeInArray(new JSONArray(rawJson));
            } else if (rawJson.startsWith("{")) {
                return findRecipeInObject(new JSONObject(rawJson));
            }
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static JSONObject findRecipeInArray(JSONArray array) {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj != null) {
                JSONObject found = findRecipeInObject(obj);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JSONObject findRecipeInObject(JSONObject obj) {
        if (isRecipeType(obj.opt("@type"))) {
            return obj;
        }
        JSONArray graph = obj.optJSONArray("@graph");
        if (graph != null) {
            return findRecipeInArray(graph);
        }
        return null;
    }

    private static boolean isRecipeType(Object typeObj) {
        if (typeObj instanceof String) {
            return "Recipe".equalsIgnoreCase(((String) typeObj).trim());
        }
        if (typeObj instanceof JSONArray) {
            JSONArray arr = (JSONArray) typeObj;
            for (int i = 0; i < arr.length(); i++) {
                if ("Recipe".equalsIgnoreCase(arr.optString(i, "").trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void populateFromJsonLd(JSONObject obj, ParsedWebRecipe result) {
        result.name = cleanHtmlText(obj.optString("name", ""));
        result.chef = extractAuthor(obj.opt("author"));
        result.category = extractFirstString(obj.opt("recipeCategory"));
        result.prepTimeMinutes = parseIsoDurationMinutes(obj.optString("prepTime", ""));
        result.cookTimeMinutes = parseIsoDurationMinutes(obj.optString("cookTime", ""));
        result.servings = parseLeadingPositiveInt(extractFirstString(obj.opt("recipeYield")));
        result.thumbnailUrl = extractImageUrl(obj.opt("image"));

        JSONArray ingArray = obj.optJSONArray("recipeIngredient");
        if (ingArray != null) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ingArray.length(); i++) {
                String item = cleanHtmlText(ingArray.optString(i, ""));
                if (!item.isEmpty()) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(item);
                }
            }
            result.ingredients = sb.toString();
        }

        result.instructions = extractInstructions(obj.opt("recipeInstructions"));

        JSONObject nutrition = obj.optJSONObject("nutrition");
        if (nutrition != null) {
            result.calories = extractNumericString(nutrition.optString("calories", ""));
            result.protein = extractNumericString(nutrition.optString("proteinContent", ""));
            result.carbs = extractNumericString(nutrition.optString("carbohydrateContent", ""));
            result.fats = extractNumericString(nutrition.optString("fatContent", ""));
        }

        result.hasRichDetails = !result.ingredients.isEmpty()
                || !result.instructions.isEmpty()
                || result.prepTimeMinutes > 0
                || result.cookTimeMinutes > 0;
    }

    private static String extractAuthor(Object authorObj) {
        if (authorObj instanceof String) {
            return cleanHtmlText((String) authorObj);
        }
        if (authorObj instanceof JSONObject) {
            return cleanHtmlText(((JSONObject) authorObj).optString("name", ""));
        }
        if (authorObj instanceof JSONArray) {
            JSONArray arr = (JSONArray) authorObj;
            if (arr.length() > 0) {
                return extractAuthor(arr.opt(0));
            }
        }
        return "";
    }

    private static String extractFirstString(Object val) {
        if (val instanceof String) {
            return cleanHtmlText((String) val);
        }
        if (val instanceof Number) {
            return String.valueOf(val);
        }
        if (val instanceof JSONArray && ((JSONArray) val).length() > 0) {
            return cleanHtmlText(((JSONArray) val).optString(0, ""));
        }
        return "";
    }

    private static String extractImageUrl(Object imageObj) {
        if (imageObj instanceof String) {
            return cleanHtmlText((String) imageObj);
        }
        if (imageObj instanceof JSONObject) {
            return cleanHtmlText(((JSONObject) imageObj).optString("url", ""));
        }
        if (imageObj instanceof JSONArray && ((JSONArray) imageObj).length() > 0) {
            return extractImageUrl(((JSONArray) imageObj).opt(0));
        }
        return "";
    }

    private static String extractInstructions(Object instrObj) {
        if (instrObj == null) return "";
        if (instrObj instanceof String) {
            return cleanHtmlText((String) instrObj);
        }
        if (instrObj instanceof JSONArray) {
            JSONArray arr = (JSONArray) instrObj;
            StringBuilder sb = new StringBuilder();
            int stepIndex = 1;
            for (int i = 0; i < arr.length(); i++) {
                Object element = arr.opt(i);
                if (element instanceof String) {
                    String text = cleanHtmlText((String) element);
                    if (!text.isEmpty()) {
                        if (sb.length() > 0) sb.append("\n");
                        sb.append(stepIndex++).append(". ").append(text);
                    }
                } else if (element instanceof JSONObject) {
                    JSONObject stepObj = (JSONObject) element;
                    if (stepObj.has("itemListElement")) {
                        String nested = extractInstructions(stepObj.opt("itemListElement"));
                        if (!nested.isEmpty()) {
                            if (sb.length() > 0) sb.append("\n");
                            sb.append(nested);
                        }
                    } else {
                        String text = cleanHtmlText(stepObj.optString("text", ""));
                        if (text.isEmpty()) text = cleanHtmlText(stepObj.optString("name", ""));
                        if (!text.isEmpty()) {
                            if (sb.length() > 0) sb.append("\n");
                            sb.append(stepIndex++).append(". ").append(text);
                        }
                    }
                }
            }
            return sb.toString();
        }
        return "";
    }

    public static int parseIsoDurationMinutes(String isoDuration) {
        if (isoDuration == null || isoDuration.trim().isEmpty()) return 0;
        Matcher m = ISO_DURATION_PATTERN.matcher(isoDuration.trim());
        if (!m.matches()) return 0;
        int hours = m.group(1) != null ? safeParseInt(m.group(1)) : 0;
        int mins = m.group(2) != null ? safeParseInt(m.group(2)) : 0;
        int secs = m.group(3) != null ? safeParseInt(m.group(3)) : 0;
        int total = hours * 60 + mins + (secs >= 30 ? 1 : 0);
        return Math.max(0, total);
    }

    private static int parseLeadingPositiveInt(String text) {
        if (text == null) return 0;
        Matcher m = Pattern.compile("(\\d+)").matcher(text);
        if (m.find()) {
            return Math.max(0, safeParseInt(m.group(1)));
        }
        return 0;
    }

    private static String extractNumericString(String text) {
        if (text == null) return "";
        Matcher m = Pattern.compile("(\\d+(?:\\.\\d+)?)").matcher(text.trim());
        return m.find() ? m.group(1) : "";
    }

    private static int safeParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static String cleanHtmlText(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder stripped = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '<') {
                int close = text.indexOf('>', i + 1);
                if (close >= 0) {
                    stripped.append(' ');
                    i = close;
                    continue;
                }
            }
            stripped.append(c);
        }

        String decoded = stripped.toString()
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ");

        StringBuilder normalized = new StringBuilder(decoded.length());
        boolean lastWasSpace = true;
        for (int i = 0; i < decoded.length(); i++) {
            char c = decoded.charAt(i);
            if (Character.isWhitespace(c)) {
                if (!lastWasSpace) {
                    normalized.append(' ');
                    lastWasSpace = true;
                }
            } else {
                normalized.append(c);
                lastWasSpace = false;
            }
        }
        int len = normalized.length();
        if (len > 0 && normalized.charAt(len - 1) == ' ') {
            normalized.setLength(len - 1);
        }
        return normalized.toString();
    }

    public static String mapWebCategoryToAppCategory(String webCategory) {
        if (webCategory == null || webCategory.trim().isEmpty()) return "Main Course";
        String lower = webCategory.toLowerCase(Locale.ROOT);
        if (lower.contains("breakfast") || lower.contains("brunch")) return "Breakfast";
        if (lower.contains("snack") || lower.contains("appetizer") || lower.contains("starter")) return "Snacks";
        if (lower.contains("dessert") || lower.contains("sweet") || lower.contains("cake") || lower.contains("mithai")) return "Sweets";
        if (lower.contains("drink") || lower.contains("beverage") || lower.contains("smoothie") || lower.contains("tea")) return "Beverages";
        if (lower.contains("side") || lower.contains("salad") || lower.contains("chutney")) return "Side Dish";
        return "Main Course";
    }
}
