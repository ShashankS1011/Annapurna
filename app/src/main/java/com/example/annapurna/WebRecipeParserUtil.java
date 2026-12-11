// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses Schema.org JSON-LD Recipe metadata, YouTube oEmbed/watch metadata,
 * Instagram caption metadata, OpenGraph tags, and HTML titles using linear-time scanning.
 */
public class WebRecipeParserUtil {

    public static class ParsedWebRecipe {
        public String name = "";
        public String chef = "";
        public String category = "";
        public String ingredients = "";
        public String instructions = "";
        public String notes = "";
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

        // Fallback to OpenGraph / <meta> / <title> using linear-time scanning
        String ogTitle = extractMetaContent(boundedHtml, lowerHtml, "property", "og:title");
        if (!ogTitle.isEmpty()) {
            result.name = cleanHtmlText(ogTitle);
        }
        if (result.name.isEmpty()) {
            String titleInner = extractTitleTagText(boundedHtml, lowerHtml);
            if (!titleInner.isEmpty()) {
                result.name = cleanHtmlText(titleInner);
            }
        }
        String ogImage = extractMetaContent(boundedHtml, lowerHtml, "property", "og:image");
        if (!ogImage.isEmpty()) {
            result.thumbnailUrl = cleanHtmlText(ogImage);
        }
        String description = extractMetaContent(boundedHtml, lowerHtml, "property", "og:description");
        if (description.isEmpty()) {
            description = extractMetaContent(boundedHtml, lowerHtml, "name", "description");
        }
        if (!description.isEmpty()) {
            extractRecipeFromVideoDescription(cleanHtmlTextPreservingNewlines(description), result);
        }
        return result;
    }

    public static ParsedWebRecipe parseYouTubeOEmbedJson(String json, String videoId) {
        ParsedWebRecipe result = new ParsedWebRecipe();
        if (videoId != null && !videoId.isEmpty()) {
            String fallbackThumb = LinkParserUtil.getYouTubeThumbnailUrl(videoId);
            if (fallbackThumb != null) {
                result.thumbnailUrl = fallbackThumb;
            }
        }
        if (json == null || json.trim().isEmpty()) {
            return result;
        }
        try {
            JSONObject obj = new JSONObject(json);
            String title = cleanHtmlText(obj.optString("title", ""));
            String author = cleanHtmlText(obj.optString("author_name", ""));
            String thumb = cleanHtmlText(obj.optString("thumbnail_url", ""));

            if (!title.isEmpty()) {
                result.name = title;
            }
            if (!author.isEmpty()) {
                result.chef = author;
            }
            if (!thumb.isEmpty()) {
                result.thumbnailUrl = thumb;
            }
            if (result.category.isEmpty() && !result.name.isEmpty()) {
                result.category = mapWebCategoryToAppCategory(result.name);
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public static ParsedWebRecipe parseYouTubeHtml(String html, String videoId) {
        ParsedWebRecipe result = new ParsedWebRecipe();
        if (videoId != null && !videoId.isEmpty()) {
            String fallbackThumb = LinkParserUtil.getYouTubeThumbnailUrl(videoId);
            if (fallbackThumb != null) {
                result.thumbnailUrl = fallbackThumb;
            }
        }
        if (html == null || html.trim().isEmpty()) {
            return result;
        }

        String boundedHtml = html.length() > MAX_HTML_LENGTH ? html.substring(0, MAX_HTML_LENGTH) : html;
        String lowerHtml = boundedHtml.toLowerCase(Locale.ROOT);

        String ogTitle = extractMetaContent(boundedHtml, lowerHtml, "property", "og:title");
        if (ogTitle.isEmpty()) {
            ogTitle = extractTitleTagText(boundedHtml, lowerHtml);
        }
        String cleanedTitle = stripSuffixIgnoreCase(cleanHtmlText(ogTitle), " - YouTube");
        if (!cleanedTitle.isEmpty() && !"YouTube".equalsIgnoreCase(cleanedTitle)) {
            result.name = cleanedTitle;
        }

        String ogImage = extractMetaContent(boundedHtml, lowerHtml, "property", "og:image");
        if (!ogImage.isEmpty()) {
            result.thumbnailUrl = cleanHtmlText(ogImage);
        }

        String authorName = extractTagAttributeContent(boundedHtml, lowerHtml, "<link", "itemprop", "name");
        if (authorName.isEmpty()) {
            authorName = extractMetaContent(boundedHtml, lowerHtml, "itemprop", "name");
        }
        if (authorName.isEmpty()) {
            authorName = extractJsonStringProperty(boundedHtml, "\"ownerChannelName\"");
        }
        if (authorName.isEmpty()) {
            authorName = extractJsonStringProperty(boundedHtml, "\"author\"");
        }
        if (!authorName.isEmpty()) {
            result.chef = cleanHtmlText(authorName);
        }

        String description = extractJsonStringProperty(boundedHtml, "\"shortDescription\"");
        if (description.isEmpty()) {
            description = extractMetaContent(boundedHtml, lowerHtml, "property", "og:description");
        }
        if (description.isEmpty()) {
            description = extractMetaContent(boundedHtml, lowerHtml, "name", "description");
        }
        if (!description.isEmpty()) {
            extractRecipeFromVideoDescription(description, result);
        }

        if (result.category.isEmpty() && (!result.name.isEmpty() || !result.notes.isEmpty())) {
            result.category = mapWebCategoryToAppCategory(result.name + " " + result.notes);
        }
        return result;
    }

    public static ParsedWebRecipe parseInstagramHtml(String html) {
        ParsedWebRecipe result = new ParsedWebRecipe();
        if (html == null || html.trim().isEmpty()) {
            return result;
        }

        String boundedHtml = html.length() > MAX_HTML_LENGTH ? html.substring(0, MAX_HTML_LENGTH) : html;
        String lowerHtml = boundedHtml.toLowerCase(Locale.ROOT);

        String ogTitle = cleanHtmlTextPreservingNewlines(
                extractMetaContent(boundedHtml, lowerHtml, "property", "og:title"));
        String ogDesc = cleanHtmlTextPreservingNewlines(
                extractMetaContent(boundedHtml, lowerHtml, "property", "og:description"));
        if (ogDesc.isEmpty()) {
            ogDesc = cleanHtmlTextPreservingNewlines(
                    extractMetaContent(boundedHtml, lowerHtml, "name", "description"));
        }
        ogDesc = unescapeLiteralNewlines(ogDesc);
        ogTitle = unescapeLiteralNewlines(ogTitle);
        String ogImage = extractMetaContent(boundedHtml, lowerHtml, "property", "og:image");
        if (!ogImage.isEmpty()) {
            result.thumbnailUrl = cleanHtmlText(ogImage);
        }

        // Common Instagram og:title / og:description header formats:
        // "Chef Name on Instagram: \"Recipe caption...\""
        // "12K likes, 50 comments - username on Month Day, Year: \"Recipe caption...\""
        String captionSource = !ogDesc.isEmpty() ? ogDesc : ogTitle;
        String extractedCaption = captionSource;

        int colonQuote = captionSource.indexOf(": \"");
        if (colonQuote > 0 && colonQuote < 180) {
            String header = captionSource.substring(0, colonQuote).trim();
            extractedCaption = captionSource.substring(colonQuote + 3);
            if (extractedCaption.endsWith("\"")) {
                extractedCaption = extractedCaption.substring(0, extractedCaption.length() - 1);
            }
            String chefCandidate = extractInstagramAuthorFromHeader(header);
            if (!chefCandidate.isEmpty()) {
                result.chef = chefCandidate;
            }
        } else if (!ogTitle.isEmpty()) {
            String titleChef = extractInstagramAuthorFromHeader(ogTitle);
            if (!titleChef.isEmpty()) {
                result.chef = titleChef;
                if (ogDesc.isEmpty()) {
                    extractedCaption = "";
                }
            }
        }

        // Fallback for /embed/captioned/ HTML pages when login wall omits OpenGraph tags
        if (result.chef.isEmpty()) {
            String embedAuthor = extractInstagramEmbedUsernameText(boundedHtml, lowerHtml);
            if (embedAuthor.isEmpty()) {
                embedAuthor = extractJsonStringProperty(boundedHtml, "\"full_name\"");
            }
            if (embedAuthor.isEmpty()) {
                embedAuthor = extractJsonStringProperty(boundedHtml, "\"username\"");
            }
            if (!embedAuthor.isEmpty()) {
                result.chef = cleanHtmlText(embedAuthor);
            }
        }

        String embedCaption = "";
        int captionClassIdx = lowerHtml.indexOf("class=\"caption\"");
        if (captionClassIdx < 0) {
            captionClassIdx = lowerHtml.indexOf("class='caption'");
        }
        if (captionClassIdx >= 0) {
            embedCaption = extractInstagramEmbedCaption(boundedHtml, lowerHtml, captionClassIdx, result.chef);
        }
        if ((extractedCaption.isEmpty() || isInstagramLoginNoise(extractedCaption)) && !embedCaption.isEmpty()) {
            extractedCaption = embedCaption;
        }

        if (result.thumbnailUrl.isEmpty()) {
            String embedImg = extractInstagramEmbedImage(boundedHtml, lowerHtml);
            if (!embedImg.isEmpty()) {
                result.thumbnailUrl = embedImg;
            }
        }

        if (!extractedCaption.isEmpty() && !isInstagramLoginNoise(extractedCaption)) {
            extractRecipeFromVideoDescription(extractedCaption, result);
            String firstLine = firstMeaningfulLine(extractedCaption);
            if (!firstLine.isEmpty() && !isInstagramLoginNoise(firstLine)) {
                result.name = firstLine.length() > 70 ? firstLine.substring(0, 70).trim() : firstLine;
            }
        }

        if (result.name.isEmpty() && !ogTitle.isEmpty() && !isInstagramLoginNoise(ogTitle)
                && extractInstagramAuthorFromHeader(ogTitle).isEmpty()) {
            String fallbackTitle = stripSuffixIgnoreCase(cleanHtmlText(ogTitle), " on Instagram");
            if (!fallbackTitle.isEmpty() && !isInstagramLoginNoise(fallbackTitle)
                    && !fallbackTitle.equalsIgnoreCase(result.chef)) {
                result.name = fallbackTitle.length() > 70 ? fallbackTitle.substring(0, 70).trim() : fallbackTitle;
            }
        }

        if (result.category.isEmpty() && (!result.name.isEmpty() || !result.notes.isEmpty())) {
            result.category = mapWebCategoryToAppCategory(result.name + " " + result.notes);
        }
        return result;
    }

    /**
     * Parses structured recipe sections ("Ingredients:", "Method:", "Instructions:", "Steps:")
     * from a YouTube video description or Instagram Reel caption in linear time.
     */
    public static void extractRecipeFromVideoDescription(String description, ParsedWebRecipe result) {
        if (description == null || description.trim().isEmpty() || result == null) {
            return;
        }

        String normalized = description.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n");

        StringBuilder ingredientsSb = new StringBuilder();
        StringBuilder instructionsSb = new StringBuilder();
        StringBuilder notesSb = new StringBuilder();

        int mode = 0; // 0 = general, 1 = ingredients, 2 = instructions
        int stepCounter = 1;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                if (mode == 1 && ingredientsSb.length() > 0) {
                    mode = 0;
                }
                continue;
            }

            if (result.servings == 0) {
                int parsedServings = extractServingsHint(line);
                if (parsedServings > 0) {
                    result.servings = parsedServings;
                }
            }
            extractTimeHints(line, result);

            String lowerNoColon = stripTrailingColonAndPunctuation(line).toLowerCase(Locale.ROOT);
            if (isIngredientsHeader(lowerNoColon)) {
                mode = 1;
                String inlineRest = extractTextAfterFirstColon(line);
                if (!inlineRest.isEmpty()) {
                    appendLine(ingredientsSb, cleanBulletPrefix(inlineRest));
                }
                continue;
            }

            if (isInstructionsHeader(lowerNoColon)) {
                mode = 2;
                String inlineRest = extractTextAfterFirstColon(line);
                if (!inlineRest.isEmpty()) {
                    appendInstructionStep(instructionsSb, stepCounter++, inlineRest);
                }
                continue;
            }

            if (isStopSectionHeader(lowerNoColon)) {
                mode = 0;
                continue;
            }

            if (mode == 1) {
                String cleanIng = cleanBulletPrefix(line);
                if (!cleanIng.isEmpty()) {
                    appendLine(ingredientsSb, cleanIng);
                }
            } else if (mode == 2) {
                appendInstructionStep(instructionsSb, stepCounter++, line);
            } else if (!isSocialPromoLine(line) && notesSb.length() < 600) {
                appendLine(notesSb, line);
            }
        }

        if (result.ingredients.isEmpty() && ingredientsSb.length() > 0) {
            result.ingredients = ingredientsSb.toString();
        }
        if (result.instructions.isEmpty() && instructionsSb.length() > 0) {
            result.instructions = instructionsSb.toString();
        }
        if (result.notes.isEmpty() && notesSb.length() > 0) {
            result.notes = notesSb.toString();
        }

        result.hasRichDetails = !result.ingredients.isEmpty()
                || !result.instructions.isEmpty()
                || result.prepTimeMinutes > 0
                || result.cookTimeMinutes > 0;
    }

    private static boolean isIngredientsHeader(String lowerLine) {
        String key = lowerLine;
        int colonIdx = key.indexOf(':');
        if (colonIdx > 0) key = key.substring(0, colonIdx).trim();
        return key.equals("ingredients")
                || key.equals("ingredients needed")
                || key.equals("what you need")
                || key.equals("you will need")
                || key.equals("samagri")
                || key.equals("सामग्री");
    }

    private static boolean isInstructionsHeader(String lowerLine) {
        String key = lowerLine;
        int colonIdx = key.indexOf(':');
        if (colonIdx > 0) key = key.substring(0, colonIdx).trim();
        return key.equals("instructions")
                || key.equals("method")
                || key.equals("directions")
                || key.equals("steps")
                || key.equals("preparation")
                || key.equals("how to make")
                || key.equals("procedure")
                || key.equals("विधि");
    }

    private static boolean isStopSectionHeader(String lowerLine) {
        return lowerLine.startsWith("follow me")
                || lowerLine.startsWith("subscribe")
                || lowerLine.startsWith("music:")
                || lowerLine.startsWith("camera")
                || lowerLine.startsWith("gear")
                || lowerLine.startsWith("business inquiries")
                || lowerLine.startsWith("disclaimer");
    }

    private static boolean isSocialPromoLine(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("#")
                || lower.contains("subscribe to")
                || lower.contains("follow us on");
    }

    private static String extractTextAfterFirstColon(String line) {
        int colon = line.indexOf(':');
        if (colon < 0 || colon + 1 >= line.length()) return "";
        return line.substring(colon + 1).trim();
    }

    private static String stripTrailingColonAndPunctuation(String s) {
        int end = s.length();
        while (end > 0) {
            char c = s.charAt(end - 1);
            if (c == ':' || c == '-' || c == '—' || Character.isWhitespace(c)) {
                end--;
            } else {
                break;
            }
        }
        return s.substring(0, end).trim();
    }

    private static String cleanBulletPrefix(String s) {
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '-' || c == '*' || c == '•' || Character.isWhitespace(c)) {
                i++;
            } else {
                break;
            }
        }
        return s.substring(i).trim();
    }

    private static void appendLine(StringBuilder sb, String line) {
        if (sb.length() > 0) sb.append('\n');
        sb.append(line);
    }

    private static void appendInstructionStep(StringBuilder sb, int stepNum, String rawStep) {
        String cleaned = cleanBulletPrefix(rawStep);
        if (cleaned.isEmpty()) return;
        // Strip leading "1." or "1)" if already numbered so numbering stays clean
        int pos = 0;
        while (pos < cleaned.length() && Character.isDigit(cleaned.charAt(pos))) pos++;
        if (pos > 0 && pos < cleaned.length() && (cleaned.charAt(pos) == '.' || cleaned.charAt(pos) == ')')) {
            cleaned = cleaned.substring(pos + 1).trim();
        }
        if (cleaned.isEmpty()) return;
        if (sb.length() > 0) sb.append('\n');
        sb.append(stepNum).append(". ").append(cleaned);
    }

    static int extractServingsHint(String line) {
        if (line == null || line.isEmpty()) return 0;
        String lower = line.toLowerCase(Locale.ROOT);
        if (!lower.contains("serv")) return 0;

        int searchFrom = 0;
        while (searchFrom < lower.length()) {
            int servesIdx = lower.indexOf("serves", searchFrom);
            if (servesIdx < 0) break;
            boolean leftBoundary = servesIdx == 0 || !Character.isLetterOrDigit(lower.charAt(servesIdx - 1));
            int after = servesIdx + 6;
            boolean rightBoundary = after >= lower.length() || !Character.isLetterOrDigit(lower.charAt(after));
            if (leftBoundary && rightBoundary) {
                int pos = after;
                while (pos < lower.length() && Character.isWhitespace(lower.charAt(pos))) pos++;
                if (pos < lower.length() && lower.charAt(pos) == ':') {
                    pos++;
                    while (pos < lower.length() && Character.isWhitespace(lower.charAt(pos))) pos++;
                }
                int digitStart = pos;
                while (pos < lower.length() && Character.isDigit(lower.charAt(pos))) pos++;
                if (pos > digitStart) {
                    int parsed = Math.min(50, Math.max(0, safeParseInt(lower.substring(digitStart, pos))));
                    if (parsed > 0) return parsed;
                }
            }
            searchFrom = after;
        }

        int srvSearchFrom = 0;
        while (srvSearchFrom < lower.length()) {
            int srvIdx = lower.indexOf("serving", srvSearchFrom);
            if (srvIdx < 0) break;
            int afterWord = srvIdx + 7;
            if (afterWord < lower.length() && lower.charAt(afterWord) == 's') {
                afterWord++;
            }
            boolean rightBoundary = afterWord >= lower.length() || !Character.isLetterOrDigit(lower.charAt(afterWord));
            if (rightBoundary && srvIdx > 0 && Character.isWhitespace(lower.charAt(srvIdx - 1))) {
                int pos = srvIdx - 1;
                while (pos >= 0 && Character.isWhitespace(lower.charAt(pos))) pos--;
                int digitEnd = pos + 1;
                while (pos >= 0 && Character.isDigit(lower.charAt(pos))) pos--;
                int digitStart = pos + 1;
                if (digitEnd > digitStart && (digitStart == 0 || !Character.isLetterOrDigit(lower.charAt(digitStart - 1)))) {
                    int parsed = Math.min(50, Math.max(0, safeParseInt(lower.substring(digitStart, digitEnd))));
                    if (parsed > 0) return parsed;
                }
            }
            srvSearchFrom = afterWord;
        }
        return 0;
    }

    private static String extractInstagramAuthorFromHeader(String header) {
        if (header == null || header.isEmpty()) return "";
        String lower = header.toLowerCase(Locale.ROOT);
        int onIg = lower.indexOf(" on instagram");
        if (onIg > 0) {
            return header.substring(0, onIg).trim();
        }
        int bulletIg = lower.indexOf("instagram");
        if (bulletIg > 0 && header.contains("(") && header.contains(")")) {
            int parenStart = header.indexOf('(');
            String beforeParen = header.substring(0, parenStart).trim();
            if (!beforeParen.isEmpty()) {
                return beforeParen;
            }
        }
        int dash = header.indexOf(" - ");
        int onDate = lower.lastIndexOf(" on ");
        if (dash > 0 && onDate > dash) {
            return header.substring(dash + 3, onDate).trim();
        }
        return "";
    }

    private static boolean isInstagramLoginNoise(String text) {
        if (text == null) return true;
        String lower = text.trim().toLowerCase(Locale.ROOT);
        return lower.isEmpty()
                || lower.equals("instagram")
                || lower.startsWith("login")
                || lower.startsWith("log in")
                || lower.startsWith("create an account");
    }

    static void extractTimeHints(String line, ParsedWebRecipe result) {
        if (line == null || line.isEmpty() || result == null) return;
        String lower = line.toLowerCase(Locale.ROOT);
        if (result.prepTimeMinutes == 0 && lower.contains("prep")) {
            int mins = extractMinutesAfterKeyword(lower, "prep");
            if (mins > 0) result.prepTimeMinutes = mins;
        }
        if (result.cookTimeMinutes == 0 && lower.contains("cook")) {
            int mins = extractMinutesAfterKeyword(lower, "cook");
            if (mins > 0) result.cookTimeMinutes = mins;
        }
    }

    private static int extractMinutesAfterKeyword(String lower, String keyword) {
        int idx = lower.indexOf(keyword);
        while (idx >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(lower.charAt(idx - 1));
            int pos = idx + keyword.length();
            if (leftOk) {
                int scanLimit = Math.min(lower.length(), pos + 18);
                while (pos < scanLimit && !Character.isDigit(lower.charAt(pos))) {
                    if (lower.charAt(pos) == '\n') break;
                    pos++;
                }
                int digitStart = pos;
                while (pos < lower.length() && Character.isDigit(lower.charAt(pos))) pos++;
                if (pos > digitStart) {
                    int val = safeParseInt(lower.substring(digitStart, pos));
                    while (pos < lower.length() && Character.isWhitespace(lower.charAt(pos))) pos++;
                    String tail = lower.substring(pos, Math.min(lower.length(), pos + 8));
                    if (tail.startsWith("h")) {
                        return Math.min(600, val * 60);
                    }
                    if (tail.startsWith("m")) {
                        return Math.min(600, val);
                    }
                }
            }
            idx = lower.indexOf(keyword, idx + keyword.length());
        }
        return 0;
    }

    private static String extractInstagramEmbedUsernameText(String html, String lowerHtml) {
        String classToken = "usernametext";
        int idx = lowerHtml.indexOf(classToken);
        while (idx >= 0) {
            int openEnd = html.indexOf('>', idx);
            if (openEnd >= 0) {
                int closeStart = html.indexOf('<', openEnd + 1);
                if (closeStart > openEnd + 1) {
                    String candidate = cleanHtmlText(html.substring(openEnd + 1, closeStart));
                    if (!candidate.isEmpty()) return candidate;
                }
            }
            idx = lowerHtml.indexOf(classToken, idx + classToken.length());
        }
        return "";
    }

    private static String extractInstagramEmbedCaption(String html, String lowerHtml, int captionClassIdx, String chef) {
        int openEnd = html.indexOf('>', captionClassIdx);
        if (openEnd < 0) return "";
        int limit = Math.min(html.length(), openEnd + 8000);
        int depth = 1;
        int pos = openEnd + 1;
        int endIdx = -1;
        while (pos < limit && depth > 0) {
            int nextDivOpen = lowerHtml.indexOf("<div", pos);
            int nextDivClose = lowerHtml.indexOf("</div>", pos);
            if (nextDivClose < 0 || nextDivClose >= limit) break;
            if (nextDivOpen >= 0 && nextDivOpen < nextDivClose) {
                depth++;
                pos = nextDivOpen + 4;
            } else {
                depth--;
                if (depth == 0) {
                    endIdx = nextDivClose;
                    break;
                }
                pos = nextDivClose + 6;
            }
        }
        if (endIdx <= openEnd) return "";
        String rawBlock = html.substring(openEnd + 1, endIdx)
                .replace("<br>", "\n")
                .replace("<br/>", "\n")
                .replace("<br />", "\n")
                .replace("<BR>", "\n")
                .replace("<BR/>", "\n")
                .replace("<BR />", "\n")
                .replace("</p>", "\n")
                .replace("</P>", "\n");
        String cleaned = unescapeLiteralNewlines(cleanHtmlTextPreservingNewlines(rawBlock));
        if (chef != null && !chef.isEmpty() && cleaned.startsWith(chef)) {
            cleaned = cleaned.substring(chef.length()).trim();
        }
        return cleaned;
    }

    private static String extractInstagramEmbedImage(String html, String lowerHtml) {
        int idx = lowerHtml.indexOf("embeddedmediaimage");
        if (idx < 0) return "";
        int tagStart = lowerHtml.lastIndexOf("<img", idx);
        if (tagStart < 0) return "";
        int tagEnd = findTagCloseIndex(html, tagStart + 4);
        if (tagEnd < 0) return "";
        String tag = html.substring(tagStart, tagEnd + 1);
        String lowerTag = lowerHtml.substring(tagStart, tagEnd + 1);
        return cleanHtmlText(extractHtmlAttribute(tag, lowerTag, "src"));
    }

    private static String firstMeaningfulLine(String text) {
        for (String raw : text.split("\n")) {
            String trimmed = raw.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("http")) {
                return trimmed;
            }
        }
        return "";
    }

    private static String stripSuffixIgnoreCase(String value, String suffix) {
        if (value == null) return "";
        if (value.toLowerCase(Locale.ROOT).endsWith(suffix.toLowerCase(Locale.ROOT))) {
            return value.substring(0, value.length() - suffix.length()).trim();
        }
        return value.trim();
    }

    private static String extractJsonStringProperty(String html, String quotedKey) {
        int keyIdx = html.indexOf(quotedKey);
        while (keyIdx >= 0) {
            int pos = keyIdx + quotedKey.length();
            while (pos < html.length() && Character.isWhitespace(html.charAt(pos))) pos++;
            if (pos < html.length() && html.charAt(pos) == ':') {
                pos++;
                while (pos < html.length() && Character.isWhitespace(html.charAt(pos))) pos++;
                if (pos < html.length() && html.charAt(pos) == '"') {
                    int endQuote = findJsonStringEnd(html, pos + 1);
                    if (endQuote > pos) {
                        return unescapeJsonString(html.substring(pos + 1, endQuote));
                    }
                }
            }
            keyIdx = html.indexOf(quotedKey, keyIdx + quotedKey.length());
        }
        return "";
    }

    private static String unescapeJsonString(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 4 < raw.length()) {
                            try {
                                int code = Integer.parseInt(raw.substring(i + 1, i + 5), 16);
                                sb.append((char) code);
                                i += 4;
                            } catch (NumberFormatException ignored) {
                                sb.append("\\u");
                            }
                        } else {
                            sb.append("\\u");
                        }
                        break;
                    default:
                        sb.append(next);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String unescapeLiteralNewlines(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.replace("\\n", "\n");
    }

    private static int findJsonStringEnd(String s, int fromIdx) {
        boolean escaped = false;
        int limit = Math.min(s.length(), fromIdx + 20_000);
        for (int i = fromIdx; i < limit; i++) {
            char c = s.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private static String extractMetaContent(String html, String lowerHtml, String attrKey, String attrValue) {
        return extractTagAttributeContent(html, lowerHtml, "<meta", attrKey, attrValue);
    }

    private static String extractTagAttributeContent(String html, String lowerHtml, String tagPrefix, String attrKey, String attrValue) {
        int searchFrom = 0;
        while (searchFrom < lowerHtml.length()) {
            int tagStart = lowerHtml.indexOf(tagPrefix, searchFrom);
            if (tagStart < 0) break;
            int tagEnd = findTagCloseIndex(html, tagStart + tagPrefix.length());
            if (tagEnd < 0) break;
            searchFrom = tagEnd + 1;

            String tag = html.substring(tagStart, tagEnd + 1);
            String lowerTag = lowerHtml.substring(tagStart, tagEnd + 1);
            String val = extractHtmlAttribute(tag, lowerTag, attrKey);
            if (attrValue.equalsIgnoreCase(val)) {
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

    private static String cleanHtmlTextPreservingNewlines(String text) {
        if (text == null || text.isEmpty()) return "";
        String normalizedEntities = text.replace("&#10;", "\n")
                .replace("&#xA;", "\n")
                .replace("&#xa;", "\n")
                .replace("&#13;", "");
        String[] rawLines = normalizedEntities.replace("\r\n", "\n").replace('\r', '\n').split("\n");
        StringBuilder out = new StringBuilder();
        for (String line : rawLines) {
            String cleaned = cleanHtmlText(line);
            if (!cleaned.isEmpty()) {
                if (out.length() > 0) out.append('\n');
                out.append(cleaned);
            }
        }
        return out.toString();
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
                .replace("&#x27;", "'")
                .replace("&#x2F;", "/")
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
        if (lower.contains("breakfast") || lower.contains("brunch") || lower.contains("poha")
                || lower.contains("upma") || lower.contains("idli") || lower.contains("dosa")
                || lower.contains("paratha")) return "Breakfast";
        if (lower.contains("snack") || lower.contains("appetizer") || lower.contains("starter")
                || lower.contains("samosa") || lower.contains("pakora") || lower.contains("chaat")) return "Snacks";
        if (lower.contains("dessert") || lower.contains("sweet") || lower.contains("cake")
                || lower.contains("mithai") || lower.contains("kheer") || lower.contains("halwa")
                || lower.contains("ladoo") || lower.contains("gulab jamun") || lower.contains("barfi")) return "Sweets";
        if (lower.contains("drink") || lower.contains("beverage") || lower.contains("smoothie")
                || lower.contains("tea") || lower.contains("chai") || lower.contains("coffee")
                || lower.contains("lassi") || lower.contains("juice") || lower.contains("milkshake")) return "Beverages";
        if (lower.contains("side") || lower.contains("salad") || lower.contains("chutney")
                || lower.contains("raita") || lower.contains("achar")) return "Side Dish";
        return "Main Course";
    }
}
