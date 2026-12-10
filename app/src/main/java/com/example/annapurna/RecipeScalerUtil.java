package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure utility for scaling recipe ingredient quantities and nutrition values
 * based on the selected serving count.
 */
public class RecipeScalerUtil {

    public static final int DEFAULT_BASE_SERVINGS = 2;

    // Matches leading mixed fraction ("1 1/2"), simple fraction ("1/2"), or decimal/integer ("2", "1.5")
    private static final Pattern LEADING_QUANTITY_PATTERN =
            Pattern.compile("^\\s*(\\d+\\s+\\d+/\\d+|\\d+/\\d+|\\d+(?:\\.\\d+)?)(.*)$");

    public static String scaleIngredientLine(String line, int baseServings, int targetServings) {
        if (line == null) return "";
        String trimmed = line.trim();
        if (trimmed.isEmpty() || baseServings <= 0 || targetServings <= 0 || baseServings == targetServings) {
            return trimmed;
        }

        Matcher matcher = LEADING_QUANTITY_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            return trimmed;
        }

        String quantityToken = matcher.group(1);
        String remainder = matcher.group(2) != null ? matcher.group(2) : "";
        Double parsed = parseQuantity(quantityToken);
        if (parsed == null) {
            return trimmed;
        }

        double scaled = parsed * ((double) targetServings / baseServings);
        return formatQuantity(scaled) + remainder;
    }

    public static String scaleNutritionValue(String rawValue, int baseServings, int targetServings) {
        if (rawValue == null) return "";
        String trimmed = rawValue.trim();
        if (trimmed.isEmpty() || baseServings <= 0 || targetServings <= 0 || baseServings == targetServings) {
            return trimmed;
        }
        try {
            double val = Double.parseDouble(trimmed);
            double scaled = val * ((double) targetServings / baseServings);
            return formatQuantity(scaled);
        } catch (NumberFormatException e) {
            return trimmed;
        }
    }

    static Double parseQuantity(String token) {
        if (token == null) return null;
        String clean = token.trim().replaceAll("\\s+", " ");
        try {
            if (clean.contains(" ") && clean.contains("/")) {
                String[] parts = clean.split(" ");
                double whole = Double.parseDouble(parts[0]);
                String[] frac = parts[1].split("/");
                double denom = Double.parseDouble(frac[1]);
                if (denom == 0) return null;
                return whole + (Double.parseDouble(frac[0]) / denom);
            } else if (clean.contains("/")) {
                String[] frac = clean.split("/");
                double denom = Double.parseDouble(frac[1]);
                if (denom == 0) return null;
                return Double.parseDouble(frac[0]) / denom;
            } else {
                return Double.parseDouble(clean);
            }
        } catch (Exception e) {
            return null;
        }
    }

    static String formatQuantity(double value) {
        long roundedInt = Math.round(value);
        if (Math.abs(value - roundedInt) < 0.01) {
            return String.valueOf(roundedInt);
        }
        double roundedTenths = Math.round(value * 100.0) / 100.0;
        String formatted = String.format(Locale.US, "%.2f", roundedTenths);
        if (formatted.endsWith("0")) {
            formatted = formatted.substring(0, formatted.length() - 1);
        }
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted;
    }

    /**
     * Whole-word case-insensitive pantry matching (prevents e.g. "oil" matching "boiled eggs").
     */
    public static boolean matchesPantryItem(String groceryItemName, String pantryItemName) {
        if (groceryItemName == null || pantryItemName == null) return false;
        String g = groceryItemName.trim().toLowerCase(Locale.ROOT);
        String p = pantryItemName.trim().toLowerCase(Locale.ROOT);
        if (g.isEmpty() || p.isEmpty()) return false;
        Pattern wordPattern = Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(p) + "(?![\\p{L}\\p{N}])");
        return wordPattern.matcher(g).find();
    }

    /**
     * Formats unpurchased grocery item names into a clean shareable checklist.
     */
    public static String formatGroceryShareBody(List<String> unpurchasedNames, String header, String footer) {
        if (unpurchasedNames == null || unpurchasedNames.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (header != null && !header.trim().isEmpty()) {
            sb.append("*").append(header.trim()).append("*\n\n");
        }
        int added = 0;
        for (String name : unpurchasedNames) {
            if (name != null && !name.trim().isEmpty()) {
                sb.append("[ ] ").append(name.trim()).append("\n");
                added++;
            }
        }
        if (added == 0) {
            return "";
        }
        if (footer != null && !footer.trim().isEmpty()) {
            sb.append("\n").append(footer.trim());
        }
        return sb.toString().trim();
    }

    /**
     * Splits recipe instructions (or fallback notes) into non-empty trim-cleaned lines for step-by-step TTS.
     */
    public static List<String> parseInstructionSteps(String instructions, String fallbackNotes) {
        List<String> steps = new ArrayList<>();
        String raw = (instructions != null && !instructions.trim().isEmpty()) ? instructions : fallbackNotes;
        if (raw == null || raw.trim().isEmpty()) {
            return steps;
        }
        for (String line : raw.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                steps.add(trimmed);
            }
        }
        return steps;
    }
}
