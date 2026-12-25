// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure filtering, searching, and sorting for the recipe list, lifted out of
 * MainActivity. Category keys are the stored/filter values, not display text.
 */
public final class RecipeFilterHelper {

    public static final String CATEGORY_ALL = "ALL";
    public static final String CATEGORY_FAVORITES = "FAVORITES";
    public static final String CATEGORY_QUICK = "QUICK";
    public static final String CATEGORY_BREAKFAST = "Breakfast";
    public static final String CATEGORY_MAIN_COURSE = "Main Course";
    public static final String CATEGORY_SWEETS = "Sweets";
    public static final String CATEGORY_SNACKS = "Snacks";
    public static final String CATEGORY_BEVERAGES = "Beverages";
    public static final String CATEGORY_SIDE_DISH = "Side Dish";

    /** Older stored spellings that still count towards their chip. */
    static final String LEGACY_CATEGORY_DESSERT = "Dessert";
    static final String LEGACY_CATEGORY_BEVERAGE = "Beverage";

    /** A recipe counts as quick at or under this many total minutes. */
    public static final int QUICK_MAX_MINUTES = 30;

    public static final int SORT_NEWEST = 0;
    public static final int SORT_AZ = 1;
    public static final int SORT_QUICKEST = 2;
    public static final int SORT_FAVORITES = 3;

    private RecipeFilterHelper() {
    }

    public static boolean matchesCategory(RecipeEntity recipe, String category) {
        if (recipe == null || category == null) {
            return false;
        }
        if (CATEGORY_ALL.equals(category)) {
            return true;
        }
        if (CATEGORY_FAVORITES.equals(category)) {
            return recipe.isFavorite();
        }
        if (CATEGORY_QUICK.equals(category)) {
            int totalTime = recipe.getPrepTimeMinutes() + recipe.getCookTimeMinutes();
            return totalTime > 0 && totalTime <= QUICK_MAX_MINUTES;
        }
        String stored = recipe.getCategory();
        if (stored == null) {
            return false;
        }
        if (CATEGORY_SWEETS.equals(category) && LEGACY_CATEGORY_DESSERT.equalsIgnoreCase(stored)) {
            return true;
        }
        if (CATEGORY_BEVERAGES.equals(category)
                && LEGACY_CATEGORY_BEVERAGE.equalsIgnoreCase(stored)) {
            return true;
        }
        return stored.equalsIgnoreCase(category);
    }

    public static int countForCategory(List<RecipeEntity> recipes, String category) {
        if (recipes == null || category == null) {
            return 0;
        }
        int count = 0;
        for (RecipeEntity recipe : recipes) {
            if (matchesCategory(recipe, category)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Category chip, label chip, and search text applied together, then
     * sorted. Returns a new list; the input order is left untouched.
     */
    public static List<RecipeEntity> filterRecipes(
            List<RecipeEntity> recipes, String query, String selectedCategory,
            int selectedLabelId, List<RecipeLabelCrossRef> labelCrossRefs,
            List<RecipeLabelEntity> allLabels, int sortMode, Locale locale) {
        String lowerQuery = query != null ? query.toLowerCase(locale).trim() : "";
        List<RecipeEntity> filtered = new ArrayList<>();
        if (recipes != null) {
            for (RecipeEntity recipe : recipes) {
                boolean matchesCategory = matchesCategory(recipe, selectedCategory)
                        && RecipeLabelUtil.recipeHasLabel(
                                recipe.getId(), selectedLabelId, labelCrossRefs);
                boolean matchesSearch = lowerQuery.isEmpty()
                        || containsIgnoreCase(recipe.getName(), lowerQuery, locale)
                        || containsIgnoreCase(recipe.getChef(), lowerQuery, locale)
                        || containsIgnoreCase(recipe.getCategory(), lowerQuery, locale)
                        || containsIgnoreCase(recipe.getOccasion(), lowerQuery, locale)
                        || containsIgnoreCase(recipe.getIngredients(), lowerQuery, locale)
                        || matchesLabelName(recipe.getId(), lowerQuery,
                                labelCrossRefs, allLabels, locale);
                if (matchesCategory && matchesSearch) {
                    filtered.add(recipe);
                }
            }
        }
        sortRecipes(filtered, sortMode);
        return filtered;
    }

    static boolean matchesLabelName(
            int recipeId, String lowerQuery, List<RecipeLabelCrossRef> labelCrossRefs,
            List<RecipeLabelEntity> allLabels, Locale locale) {
        if (lowerQuery.isEmpty() || labelCrossRefs == null || allLabels == null) {
            return false;
        }
        for (RecipeLabelCrossRef ref : labelCrossRefs) {
            if (ref == null || ref.getRecipeId() != recipeId) {
                continue;
            }
            for (RecipeLabelEntity label : allLabels) {
                if (label != null && label.getId() == ref.getLabelId()
                        && containsIgnoreCase(label.getName(), lowerQuery, locale)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean containsIgnoreCase(String value, String lowerQuery, Locale locale) {
        return value != null && value.toLowerCase(locale).contains(lowerQuery);
    }

    /** Sorts in place; unknown modes fall back to newest first. */
    public static void sortRecipes(List<RecipeEntity> list, int sortMode) {
        if (sortMode == SORT_AZ) {
            list.sort((a, b) -> {
                String nameA = a.getName() != null ? a.getName() : "";
                String nameB = b.getName() != null ? b.getName() : "";
                return nameA.compareToIgnoreCase(nameB);
            });
        } else if (sortMode == SORT_QUICKEST) {
            list.sort((a, b) -> {
                int totalA = a.getPrepTimeMinutes() + a.getCookTimeMinutes();
                int totalB = b.getPrepTimeMinutes() + b.getCookTimeMinutes();
                int scoreA = totalA > 0 ? totalA : Integer.MAX_VALUE;
                int scoreB = totalB > 0 ? totalB : Integer.MAX_VALUE;
                return Integer.compare(scoreA, scoreB);
            });
        } else if (sortMode == SORT_FAVORITES) {
            list.sort((a, b) -> {
                int favoriteCmp = Boolean.compare(b.isFavorite(), a.isFavorite());
                return favoriteCmp != 0 ? favoriteCmp : Integer.compare(b.getId(), a.getId());
            });
        } else {
            list.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        }
    }

    public static RecipeEntity findRecipeById(List<RecipeEntity> recipes, int recipeId) {
        if (recipes != null) {
            for (RecipeEntity recipe : recipes) {
                if (recipe != null && recipe.getId() == recipeId) {
                    return recipe;
                }
            }
        }
        return null;
    }

    /**
     * Evaluates if a recipe is diabetic-friendly based on low sugar and carbs.
     */
    public static boolean isDiabeticFriendly(RecipeEntity recipe) {
        if (recipe == null) return false;
        String ingredients = recipe.getIngredients() != null ? recipe.getIngredients().toLowerCase(Locale.ROOT) : "";
        if (ingredients.contains("sugar") || ingredients.contains("jaggery") || ingredients.contains("maida")) {
            return false;
        }
        return true;
    }

    /**
     * Calculates similar recipes using ingredient and category token similarity.
     */
    public static List<RecipeEntity> calculateSimilarRecipes(
            RecipeEntity target, List<RecipeEntity> allRecipes, int limit) {
        List<RecipeEntity> results = new ArrayList<>();
        if (target == null || allRecipes == null || allRecipes.isEmpty()) {
            return results;
        }

        String targetIngredients = target.getIngredients() != null ? target.getIngredients().toLowerCase(Locale.ROOT) : "";
        String targetCategory = target.getCategory() != null ? target.getCategory().toLowerCase(Locale.ROOT) : "";

        List<RecipeEntity> candidates = new ArrayList<>();
        for (RecipeEntity recipe : allRecipes) {
            if (recipe != null && recipe.getId() != target.getId()) {
                candidates.add(recipe);
            }
        }

        candidates.sort((a, b) -> {
            double scoreA = computeSimilarityScore(targetIngredients, targetCategory, a);
            double scoreB = computeSimilarityScore(targetIngredients, targetCategory, b);
            return Double.compare(scoreB, scoreA);
        });

        for (int i = 0; i < Math.min(limit, candidates.size()); i++) {
            results.add(candidates.get(i));
        }
        return results;
    }

    private static double computeSimilarityScore(String targetIngredients, String targetCategory, RecipeEntity candidate) {
        if (candidate == null) return 0.0;
        double score = 0.0;

        if (targetCategory != null && !targetCategory.isEmpty()
                && candidate.getCategory() != null
                && targetCategory.equalsIgnoreCase(candidate.getCategory())) {
            score += 0.4;
        }

        String candIngredients = candidate.getIngredients() != null ? candidate.getIngredients().toLowerCase(Locale.ROOT) : "";
        if (!targetIngredients.isEmpty() && !candIngredients.isEmpty()) {
            String[] targetTokens = targetIngredients.split("\\s+");
            String[] candTokens = candIngredients.split("\\s+");
            int matches = 0;
            for (String t : targetTokens) {
                if (t.length() > 3 && candIngredients.contains(t)) {
                    matches++;
                }
            }
            score += (matches * 0.1);
        }
        return score;
    }
}
