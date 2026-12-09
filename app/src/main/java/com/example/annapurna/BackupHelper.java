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
import java.util.List;

public class BackupHelper {

    public static final int BACKUP_VERSION = 2;

    public static boolean exportRecipesToJson(Context context, Uri destinationUri, List<RecipeEntity> recipes) {
        try {
            String json = serializeRecipesToJsonString(recipes);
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
        try (InputStream inputStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (inputStream == null) return new ArrayList<>();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return parseRecipesFromJsonString(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public static String serializeRecipesToJsonString(List<RecipeEntity> recipes) throws JSONException {
        JSONArray array = new JSONArray();
        if (recipes != null) {
            for (RecipeEntity recipe : recipes) {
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
                obj.put("isFavorite", recipe.isFavorite());
                obj.put("videoPath", nonNull(recipe.getVideoPath()));
                obj.put("videoSource", nonNull(recipe.getVideoSource()));
                obj.put("thumbnailUrl", nonNull(recipe.getThumbnailUrl()));
                obj.put("videoPlaybackPosition", recipe.getVideoPlaybackPosition());
                array.put(obj);
            }
        }

        JSONObject root = new JSONObject();
        root.put("version", BACKUP_VERSION);
        root.put("appName", "Annapurna");
        root.put("recipes", array);
        return root.toString(2);
    }

    public static List<RecipeEntity> parseRecipesFromJsonString(String rawJson) throws JSONException {
        List<RecipeEntity> importedRecipes = new ArrayList<>();
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return importedRecipes;
        }

        String trimmed = rawJson.trim();
        JSONArray array;
        if (trimmed.startsWith("[")) {
            // Backward compatibility with legacy raw-array backups
            array = new JSONArray(trimmed);
        } else {
            JSONObject root = new JSONObject(trimmed);
            if (!root.has("recipes")) {
                return importedRecipes;
            }
            array = root.getJSONArray("recipes");
        }

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String name = obj.optString("name", "").trim();
            // Support both "chef" (v2 / legacy Settings) and "chefName" (v1 BackupHelper)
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
                recipe.setFavorite(obj.optBoolean("isFavorite", false));
                String source = obj.optString("videoSource", "");
                recipe.setVideoSource(source.isEmpty() ? LinkParserUtil.detectSource(recipe.getVideoPath()) : source);
                recipe.setThumbnailUrl(obj.optString("thumbnailUrl", ""));
                recipe.setVideoPlaybackPosition(obj.optLong("videoPlaybackPosition", 0L));
                importedRecipes.add(recipe);
            }
        }

        return importedRecipes;
    }

    private static String nonNull(String value) {
        return value != null ? value : "";
    }
}
