// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Utility for parsing raw OCR scanned text from cookbook pages or recipe cards
 * into structured recipe title, ingredients, and step-by-step instructions.
 */
public final class OcrTextExtractorUtil {

    private OcrTextExtractorUtil() {
    }

    public static class ParsedOcrRecipe {
        private final String title;
        private final List<String> ingredients;
        private final List<String> instructions;

        public ParsedOcrRecipe(String title, List<String> ingredients, List<String> instructions) {
            this.title = title != null ? title.trim() : "";
            this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
            this.instructions = instructions != null ? instructions : new ArrayList<>();
        }

        public String getTitle() {
            return title;
        }

        public List<String> getIngredients() {
            return ingredients;
        }

        public List<String> getInstructions() {
            return instructions;
        }

        public String getJoinedIngredients() {
            return String.join("\n", ingredients);
        }

        public String getJoinedInstructions() {
            return String.join("\n", instructions);
        }
    }

    public static ParsedOcrRecipe parseScannedText(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return new ParsedOcrRecipe("", new ArrayList<>(), new ArrayList<>());
        }

        String[] lines = rawText.split("\\r?\\n");
        String title = "";
        List<String> ingredients = new ArrayList<>();
        List<String> instructions = new ArrayList<>();

        boolean parsingIngredients = false;
        boolean parsingInstructions = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            String lower = line.toLowerCase(Locale.US);

            if (lower.contains("ingredient") || lower.equals("सामग्री") || lower.equals("સામગ્રી")) {
                parsingIngredients = true;
                parsingInstructions = false;
                continue;
            }

            if (lower.contains("instruction") || lower.contains("method") || lower.contains("step") || lower.contains("preparation") || lower.equals("विधि") || lower.equals("રીત")) {
                parsingInstructions = true;
                parsingIngredients = false;
                continue;
            }

            if (title.isEmpty() && !parsingIngredients && !parsingInstructions) {
                title = line;
                continue;
            }

            if (parsingIngredients) {
                ingredients.add(cleanBulletPrefix(line));
            } else if (parsingInstructions) {
                instructions.add(cleanBulletPrefix(line));
            } else {
                ingredients.add(cleanBulletPrefix(line));
            }
        }

        return new ParsedOcrRecipe(title, ingredients, instructions);
    }

    private static String cleanBulletPrefix(String text) {
        if (text == null) return "";
        String cleaned = text.replaceAll("^[•\\-*\\d+\\.\\)]+\\s*", "").trim();
        return cleaned.isEmpty() ? text.trim() : cleaned;
    }
}
