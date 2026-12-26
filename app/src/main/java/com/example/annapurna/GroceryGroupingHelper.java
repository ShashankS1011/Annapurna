// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pure grocery list logic lifted out of GroceryListActivity: sorting,
 * purchased snapshots for undo, duplicate checks, and pantry matching.
 */
public final class GroceryGroupingHelper {

    public static final int SORT_DEFAULT = 0;
    public static final int SORT_AZ = 1;

    /** Stored quantity text for pantry items added without a quantity. */
    public static final String PANTRY_IN_STOCK = "In Stock";

    private GroceryGroupingHelper() {
    }

    /**
     * Default mode keeps the stored order. A-Z puts unpurchased items first,
     * then compares trimmed names, newest first on ties. Input is not mutated.
     */
    public static List<GroceryItemEntity> sortGroceryItems(
            List<GroceryItemEntity> items, int sortMode) {
        List<GroceryItemEntity> sorted = items != null ? new ArrayList<>(items) : new ArrayList<>();
        if (sortMode == SORT_AZ) {
            sorted.sort((a, b) -> {
                if (a == null && b == null) return 0;
                if (a == null) return 1;
                if (b == null) return -1;
                int purchasedCmp = Boolean.compare(a.isPurchased(), b.isPurchased());
                if (purchasedCmp != 0) {
                    return purchasedCmp;
                }
                String nameA = a.getName() != null ? a.getName().trim() : "";
                String nameB = b.getName() != null ? b.getName().trim() : "";
                int nameCmp = nameA.compareToIgnoreCase(nameB);
                return nameCmp != 0 ? nameCmp : Integer.compare(b.getId(), a.getId());
            });
        }
        return sorted;
    }

    public static GroceryItemEntity copyItem(GroceryItemEntity item) {
        GroceryItemEntity copy = new GroceryItemEntity();
        copy.setId(item.getId());
        copy.setName(item.getName());
        copy.setSource(item.getSource());
        copy.setPurchased(item.isPurchased());
        copy.setTimestamp(item.getTimestamp());
        return copy;
    }

    /** Detached copy of a pantry item (id, name, quantity, availability, expiry), so removing it can be undone. */
    public static PantryItemEntity copyPantryItem(PantryItemEntity item) {
        if (item == null) {
            return null;
        }
        PantryItemEntity copy = new PantryItemEntity();
        copy.setId(item.getId());
        copy.setName(item.getName());
        copy.setQuantity(item.getQuantity());
        copy.setAvailable(item.isAvailable());
        copy.setExpiryDateMillis(item.getExpiryDateMillis());
        return copy;
    }

    /** Detached copies of the purchased items, so clearing them can be undone. */
    public static List<GroceryItemEntity> snapshotPurchasedItems(List<GroceryItemEntity> items) {
        List<GroceryItemEntity> snapshot = new ArrayList<>();
        if (items != null) {
            for (GroceryItemEntity item : items) {
                if (item != null && item.isPurchased()) {
                    snapshot.add(copyItem(item));
                }
            }
        }
        return snapshot;
    }

    public static int countPurchased(List<GroceryItemEntity> items) {
        int purchased = 0;
        if (items != null) {
            for (GroceryItemEntity item : items) {
                if (item != null && item.isPurchased()) {
                    purchased++;
                }
            }
        }
        return purchased;
    }

    /** Names still to buy, in the given (already sorted) order, blanks dropped. */
    public static List<String> unpurchasedNames(List<GroceryItemEntity> sortedItems) {
        List<String> names = new ArrayList<>();
        if (sortedItems != null) {
            for (GroceryItemEntity item : sortedItems) {
                if (item != null && !item.isPurchased()
                        && item.getName() != null && !item.getName().trim().isEmpty()) {
                    names.add(item.getName());
                }
            }
        }
        return names;
    }

    /** True when an unpurchased item already carries this name (case-insensitive). */
    public static boolean hasUnpurchasedDuplicate(List<GroceryItemEntity> items, String name) {
        if (items != null && name != null) {
            for (GroceryItemEntity item : items) {
                if (item != null && !item.isPurchased() && item.getName() != null
                        && item.getName().trim().equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True when a pantry item already carries this name (case-insensitive). */
    public static boolean hasPantryDuplicate(List<PantryItemEntity> items, String name) {
        if (items != null && name != null) {
            for (PantryItemEntity item : items) {
                if (item != null && item.getName() != null
                        && item.getName().trim().equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Ids of unpurchased grocery items found in the pantry, in list order,
     * for the caller to mark purchased.
     */
    public static List<Integer> pantryMatchIds(
            List<GroceryItemEntity> groceryItems, List<PantryItemEntity> pantryItems) {
        List<Integer> matchedIds = new ArrayList<>();
        if (groceryItems == null || pantryItems == null) {
            return matchedIds;
        }
        for (GroceryItemEntity grocery : groceryItems) {
            if (grocery == null || grocery.isPurchased() || grocery.getName() == null) {
                continue;
            }
            for (PantryItemEntity pantry : pantryItems) {
                if (pantry != null
                        && RecipeScalerUtil.matchesPantryItem(grocery.getName(), pantry.getName())) {
                    matchedIds.add(grocery.getId());
                    break;
                }
            }
        }
        return matchedIds;
    }

    /** Row-content equality for list diffing (timestamp deliberately excluded). */
    public static boolean sameItemContents(GroceryItemEntity oldItem, GroceryItemEntity newItem) {
        return oldItem.getId() == newItem.getId()
                && Objects.equals(oldItem.getName(), newItem.getName())
                && Objects.equals(oldItem.getSource(), newItem.getSource())
                && oldItem.isPurchased() == newItem.isPurchased();
    }

    /**
     * Classifies a grocery item into a supermarket aisle category.
     */
    public static String classifyAisleCategory(String itemName) {
        if (itemName == null || itemName.trim().isEmpty()) return "General";
        String lower = itemName.toLowerCase(java.util.Locale.ROOT);

        if (lower.contains("milk") || lower.contains("paneer") || lower.contains("curd") || lower.contains("ghee") || lower.contains("butter") || lower.contains("cheese")) {
            return "Dairy";
        }
        if (lower.contains("onion") || lower.contains("tomato") || lower.contains("potato") || lower.contains("chili") || lower.contains("coriander") || lower.contains("garlic") || lower.contains("ginger")) {
            return "Produce";
        }
        if (lower.contains("turmeric") || lower.contains("salt") || lower.contains("hing") || lower.contains("cumin") || lower.contains("masala") || lower.contains("pepper") || lower.contains("cardamom")) {
            return "Spices";
        }
        if (lower.contains("rice") || lower.contains("dal") || lower.contains("flour") || lower.contains("atta") || lower.contains("poha") || lower.contains("sooji")) {
            return "Grains & Pulses";
        }
        return "General";
    }

    /**
     * Sorts grocery items according to standard supermarket aisle route order.
     */
    public static List<GroceryItemEntity> sortItemsByAisleRoute(List<GroceryItemEntity> items) {
        List<GroceryItemEntity> sorted = items != null ? new ArrayList<>(items) : new ArrayList<>();
        sorted.sort((a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            int orderA = getAisleOrderPriority(classifyAisleCategory(a.getName()));
            int orderB = getAisleOrderPriority(classifyAisleCategory(b.getName()));
            return Integer.compare(orderA, orderB);
        });
        return sorted;
    }

    private static int getAisleOrderPriority(String category) {
        switch (category) {
            case "Produce": return 1;
            case "Dairy": return 2;
            case "Spices": return 3;
            case "Grains & Pulses": return 4;
            default: return 5;
        }
    }

    /**
     * Sorts grocery items dynamically according to custom store aisle walk order.
     */
    public static List<GroceryItemEntity> sortItemsByCustomAisleOrder(
            List<GroceryItemEntity> items, List<String> customAisleSequence) {
        if (items == null || items.isEmpty()) return new ArrayList<>();
        if (customAisleSequence == null || customAisleSequence.isEmpty()) return sortItemsByAisleRoute(items);

        List<GroceryItemEntity> sorted = new ArrayList<>(items);
        sorted.sort((a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            String catA = classifyAisleCategory(a.getName());
            String catB = classifyAisleCategory(b.getName());
            int idxA = customAisleSequence.contains(catA) ? customAisleSequence.indexOf(catA) : 99;
            int idxB = customAisleSequence.contains(catB) ? customAisleSequence.indexOf(catB) : 99;
            return Integer.compare(idxA, idxB);
        });
        return sorted;
    }

    /**
     * Formats unpurchased grocery list items into a clean text checklist for sharing.
     */
    public static String formatBatchGroceryShareText(List<GroceryItemEntity> items) {
        StringBuilder sb = new StringBuilder("*Shopping List*\n\n");
        if (items != null) {
            for (GroceryItemEntity item : items) {
                if (item != null && !item.isPurchased() && item.getName() != null) {
                    sb.append("[ ] ").append(item.getName().trim()).append("\n");
                }
            }
        }
        return sb.toString().trim();
    }
}
