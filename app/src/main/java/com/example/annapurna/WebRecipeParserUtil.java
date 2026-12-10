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

    private static final Pattern JSON_LD_PATTERN = Pattern.compile(
            "(?is)<script[^>]*type=[\"']application/ld\\+json[\"'][^>]*>(.*?)</script>"
    );
    private static final Pattern OG_TITLE_PATTERN = Pattern.compile(
            "(?is)<meta[^>]*property=[\"']og:title[\"'][^>]*content=[\"'](.*?)[\"'][^>]*>"
    );
    private static final Pattern OG_IMAGE_PATTERN = Pattern.compile(
            "(?is)<meta[^>]*property=[\"']og:image[\"'][^>]*content=[\"'](.*?)[\"'][^>]*>"
    );
    private static final Pattern TITLE_TAG_PATTERN = Pattern.compile(
            "(?is)<title[^>]*>(.*?)</title>"
    );
    private static final Pattern ISO_DURATION_PATTERN = Pattern.compile(
            "P(?:\\d+D)?T?(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?",
            Pattern.CASE_INSENSITIVE
    );

    public static ParsedWebRecipe parseHtml(String html) {
        ParsedWebRecipe result = new ParsedWebRecipe();
        if (html == null || html.trim().isEmpty()) {
            return result;
        }

        Matcher ldMatcher = JSON_LD_PATTERN.matcher(html);
        while (ldMatcher.find()) {
            String jsonBlock = ldMatcher.group(1);
            if (jsonBlock == null) continue;
            JSONObject recipeObj = findRecipeNode(jsonBlock.trim());
            if (recipeObj != null) {
                populateFromJsonLd(recipeObj, result);
                if (!result.name.isEmpty()) {
                    return result;
                }
            }
        }

        // Fallback to OpenGraph / <title>
        Matcher ogTitleMatcher = OG_TITLE_PATTERN.matcher(html);
        if (ogTitleMatcher.find()) {
            result.name = cleanHtmlText(ogTitleMatcher.group(1));
        }
        if (result.name.isEmpty()) {
            Matcher titleMatcher = TITLE_TAG_PATTERN.matcher(html);
            if (titleMatcher.find()) {
                result.name = cleanHtmlText(titleMatcher.group(1));
            }
        }
        Matcher ogImgMatcher = OG_IMAGE_PATTERN.matcher(html);
        if (ogImgMatcher.find()) {
            result.thumbnailUrl = cleanHtmlText(ogImgMatcher.group(1));
        }
        return result;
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
        if (text == null) return "";
        return text.replaceAll("(?i)<[^>]*>", " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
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
