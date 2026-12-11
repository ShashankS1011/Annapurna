// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BackupHelper {

    public static final int BACKUP_VERSION = 3;

    public static class BackupBundle {
        public final List<RecipeEntity> recipes = new ArrayList<>();
        public final List<MealPlanEntity> mealPlans = new ArrayList<>();
        public final List<GroceryItemEntity> groceryItems = new ArrayList<>();
        public final List<PantryItemEntity> pantryItems = new ArrayList<>();
    }

    public static boolean exportRecipesToJson(Context context, Uri destinationUri, List<RecipeEntity> recipes) {
        BackupBundle bundle = new BackupBundle();
        if (recipes != null) bundle.recipes.addAll(recipes);
        return exportFullBackupToJson(context, destinationUri, bundle);
    }

    public static boolean exportFullBackupToJson(Context context, Uri destinationUri, BackupBundle bundle) {
        try {
            String json = serializeBackupBundleToJsonString(bundle);
            try (OutputStream outputStream = context.getContentResolver().openOutputStream(destinationUri)) {
                if (outputStream != null) {
                    outputStream.write(json.getBytes(StandardCharsets.UTF_8));
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<RecipeEntity> importRecipesFromJson(Context context, Uri sourceUri) {
        return importFullBackupFromJson(context, sourceUri).recipes;
    }

    public static BackupBundle importFullBackupFromJson(Context context, Uri sourceUri) {
        try (InputStream inputStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (inputStream == null) return new BackupBundle();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return parseBackupBundleFromJsonString(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new BackupBundle();
    }

    public static String serializeRecipesToJsonString(List<RecipeEntity> recipes) throws JSONException {
        BackupBundle bundle = new BackupBundle();
        if (recipes != null) bundle.recipes.addAll(recipes);
        return serializeBackupBundleToJsonString(bundle);
    }

    public static String serializeBackupBundleToJsonString(BackupBundle bundle) throws JSONException {
        JSONArray recipesArray = new JSONArray();
        if (bundle != null) {
            for (RecipeEntity recipe : bundle.recipes) {
                JSONObject obj = new JSONObject();
                obj.put("name", nonNull(recipe.getName()));
                obj.put("chef", nonNull(recipe.getChef()));
                obj.put("category", nonNull(recipe.getCategory()));
                obj.put("secretTip", nonNull(recipe.getSecretTip()));
                obj.put("occasion", nonNull(recipe.getOccasion()));
                obj.put("cookingNotes", nonNull(recipe.getCookingNotes()));
                obj.put("ingredients", nonNull(recipe.getIngredients()));
                obj.put("instructions", nonNull(recipe.getInstructions()));
                obj.put("calories", nonNull(recipe.getCalories()));
                obj.put("protein", nonNull(recipe.getProtein()));
                obj.put("carbs", nonNull(recipe.getCarbs()));
                obj.put("fats", nonNull(recipe.getFats()));
                obj.put("prepTimeMinutes", recipe.getPrepTimeMinutes());
                obj.put("cookTimeMinutes", recipe.getCookTimeMinutes());
                obj.put("difficulty", nonNull(recipe.getDifficulty()));
                obj.put("servings", recipe.getServings());
                obj.put("isFavorite", recipe.isFavorite());
                obj.put("videoPath", nonNull(recipe.getVideoPath()));
                obj.put("videoSource", nonNull(recipe.getVideoSource()));
                obj.put("thumbnailUrl", nonNull(recipe.getThumbnailUrl()));
                obj.put("videoPlaybackPosition", recipe.getVideoPlaybackPosition());
                recipesArray.put(obj);
            }
        }

        JSONArray mealPlansArray = new JSONArray();
        if (bundle != null) {
            for (MealPlanEntity plan : bundle.mealPlans) {
                JSONObject obj = new JSONObject();
                obj.put("dayOfWeek", nonNull(plan.getDayOfWeek()));
                obj.put("mealType", nonNull(plan.getMealType()));
                obj.put("recipeId", plan.getRecipeId());
                obj.put("recipeName", nonNull(plan.getRecipeName()));
                mealPlansArray.put(obj);
            }
        }

        JSONArray groceryArray = new JSONArray();
        if (bundle != null) {
            for (GroceryItemEntity item : bundle.groceryItems) {
                JSONObject obj = new JSONObject();
                obj.put("name", nonNull(item.getName()));
                obj.put("source", nonNull(item.getSource()));
                obj.put("isPurchased", item.isPurchased());
                groceryArray.put(obj);
            }
        }

        JSONArray pantryArray = new JSONArray();
        if (bundle != null) {
            for (PantryItemEntity item : bundle.pantryItems) {
                JSONObject obj = new JSONObject();
                obj.put("name", nonNull(item.getName()));
                obj.put("quantity", nonNull(item.getQuantity()));
                obj.put("isAvailable", item.isAvailable());
                pantryArray.put(obj);
            }
        }

        JSONObject root = new JSONObject();
        root.put("version", BACKUP_VERSION);
        root.put("appName", "Annapurna");
        root.put("recipes", recipesArray);
        root.put("mealPlans", mealPlansArray);
        root.put("groceryItems", groceryArray);
        root.put("pantryItems", pantryArray);
        return root.toString(2);
    }

    public static List<RecipeEntity> parseRecipesFromJsonString(String rawJson) throws JSONException {
        return parseBackupBundleFromJsonString(rawJson).recipes;
    }

    public static BackupBundle parseBackupBundleFromJsonString(String rawJson) throws JSONException {
        BackupBundle bundle = new BackupBundle();
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return bundle;
        }

        String trimmed = rawJson.trim();
        JSONArray recipesArray;
        JSONObject root = null;
        if (trimmed.startsWith("[")) {
            recipesArray = new JSONArray(trimmed);
        } else {
            root = new JSONObject(trimmed);
            recipesArray = root.optJSONArray("recipes");
            if (recipesArray == null) {
                recipesArray = new JSONArray();
            }
        }

        for (int i = 0; i < recipesArray.length(); i++) {
            JSONObject obj = recipesArray.getJSONObject(i);
            String name = obj.optString("name", "").trim();
            String chef = obj.optString("chef", "").trim();
            if (chef.isEmpty()) {
                chef = obj.optString("chefName", "").trim();
            }
            String category = obj.optString("category", "Main Course").trim();
            if (category.isEmpty()) {
                category = "Main Course";
            }

            if (!name.isEmpty() && !chef.isEmpty()) {
                RecipeEntity recipe = new RecipeEntity(name, chef, category, obj.optString("videoPath", ""));
                recipe.setSecretTip(obj.optString("secretTip", ""));
                recipe.setOccasion(obj.optString("occasion", ""));
                recipe.setCookingNotes(obj.optString("cookingNotes", ""));
                recipe.setIngredients(obj.optString("ingredients", ""));
                recipe.setInstructions(obj.optString("instructions", ""));
                recipe.setCalories(obj.optString("calories", ""));
                recipe.setProtein(obj.optString("protein", ""));
                recipe.setCarbs(obj.optString("carbs", ""));
                recipe.setFats(obj.optString("fats", ""));
                recipe.setPrepTimeMinutes(obj.optInt("prepTimeMinutes", 0));
                recipe.setCookTimeMinutes(obj.optInt("cookTimeMinutes", 0));
                recipe.setDifficulty(obj.optString("difficulty", ""));
                recipe.setServings(obj.optInt("servings", RecipeScalerUtil.DEFAULT_BASE_SERVINGS));
                recipe.setFavorite(obj.optBoolean("isFavorite", false));
                String source = obj.optString("videoSource", "");
                recipe.setVideoSource(source.isEmpty() ? LinkParserUtil.detectSource(recipe.getVideoPath()) : source);
                recipe.setThumbnailUrl(obj.optString("thumbnailUrl", ""));
                recipe.setVideoPlaybackPosition(obj.optLong("videoPlaybackPosition", 0L));
                bundle.recipes.add(recipe);
            }
        }

        if (root != null) {
            JSONArray mealPlansArray = root.optJSONArray("mealPlans");
            if (mealPlansArray != null) {
                for (int i = 0; i < mealPlansArray.length(); i++) {
                    JSONObject obj = mealPlansArray.getJSONObject(i);
                    String day = obj.optString("dayOfWeek", "").trim();
                    String mealType = obj.optString("mealType", "").trim();
                    String recipeName = obj.optString("recipeName", "").trim();
                    int recipeId = obj.optInt("recipeId", 0);
                    if (!day.isEmpty() && !mealType.isEmpty() && !recipeName.isEmpty()) {
                        bundle.mealPlans.add(new MealPlanEntity(day, mealType, recipeId, recipeName));
                    }
                }
            }

            JSONArray groceryArray = root.optJSONArray("groceryItems");
            if (groceryArray != null) {
                for (int i = 0; i < groceryArray.length(); i++) {
                    JSONObject obj = groceryArray.getJSONObject(i);
                    String name = obj.optString("name", "").trim();
                    String source = obj.optString("source", "").trim();
                    if (!name.isEmpty()) {
                        GroceryItemEntity item = new GroceryItemEntity(name, source);
                        item.setPurchased(obj.optBoolean("isPurchased", false));
                        bundle.groceryItems.add(item);
                    }
                }
            }

            JSONArray pantryArray = root.optJSONArray("pantryItems");
            if (pantryArray != null) {
                for (int i = 0; i < pantryArray.length(); i++) {
                    JSONObject obj = pantryArray.getJSONObject(i);
                    String name = obj.optString("name", "").trim();
                    String quantity = obj.optString("quantity", "In Stock").trim();
                    if (!name.isEmpty()) {
                        PantryItemEntity item = new PantryItemEntity(name, quantity);
                        item.setAvailable(obj.optBoolean("isAvailable", true));
                        bundle.pantryItems.add(item);
                    }
                }
            }
        }

        return bundle;
    }

    public static List<RecipeEntity> deduplicateNewRecipes(List<RecipeEntity> existing, List<RecipeEntity> incoming) {
        Set<String> seenKeys = new HashSet<>();
        if (existing != null) {
            for (RecipeEntity r : existing) {
                seenKeys.add(recipeDedupKey(r));
            }
        }
        List<RecipeEntity> unique = new ArrayList<>();
        if (incoming != null) {
            for (RecipeEntity r : incoming) {
                String key = recipeDedupKey(r);
                if (seenKeys.add(key)) {
                    unique.add(r);
                }
            }
        }
        return unique;
    }

    private static String recipeDedupKey(RecipeEntity r) {
        String name = r.getName() != null ? r.getName().trim().toLowerCase(Locale.ROOT) : "";
        String chef = r.getChef() != null ? r.getChef().trim().toLowerCase(Locale.ROOT) : "";
        return name + "|" + chef;
    }

    private static String nonNull(String value) {
        return value != null ? value : "";
    }
}
