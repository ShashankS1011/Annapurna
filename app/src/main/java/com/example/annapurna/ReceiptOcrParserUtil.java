// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility helper for parsing scanned paper grocery store receipts into pantry items.
 */
public class ReceiptOcrParserUtil {

    private ReceiptOcrParserUtil() {
    }

    public static List<PantryItemEntity> parseReceiptTextLines(String rawOcrText) {
        List<PantryItemEntity> items = new ArrayList<>();
        if (rawOcrText == null || rawOcrText.trim().isEmpty()) {
            return items;
        }
        String[] lines = rawOcrText.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.length() > 3 && !trimmed.matches(".*\\d+\\.\\d{2}.*")) {
                items.add(new PantryItemEntity(trimmed, "1 pack", System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)));
            }
        }
        return items;
    }
}
