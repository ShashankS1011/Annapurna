// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Removes orphaned local photo/video copies under app internal storage when no recipe references them.
 */
public final class MediaStorageCleanupUtil {

    public static final String DIR_RECIPE_PHOTOS = "recipe_photos";
    public static final String DIR_RECIPE_VIDEOS = "recipe_videos";

    private MediaStorageCleanupUtil() {
    }

    public static void cleanupOrphanedLocalMedia(Context context) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(appContext);
        List<RecipeEntity> recipes = db.recipeDao().getAllRecipesList();

        Set<String> referencedPhotos = collectReferencedFilenames(recipes, DIR_RECIPE_PHOTOS);
        Set<String> referencedVideos = collectReferencedFilenames(recipes, DIR_RECIPE_VIDEOS);

        pruneDirectory(new File(appContext.getFilesDir(), DIR_RECIPE_PHOTOS), referencedPhotos);
        pruneDirectory(new File(appContext.getFilesDir(), DIR_RECIPE_VIDEOS), referencedVideos);
    }

    static Set<String> collectReferencedFilenames(List<RecipeEntity> recipes, String folderName) {
        Set<String> names = new HashSet<>();
        if (recipes == null || folderName == null) return names;
        for (RecipeEntity recipe : recipes) {
            if (recipe == null) continue;
            String thumbName = extractOwnedFilename(recipe.getThumbnailUrl(), folderName);
            if (thumbName != null) {
                names.add(thumbName);
            }
            String videoName = extractOwnedFilename(recipe.getVideoPath(), folderName);
            if (videoName != null) {
                names.add(videoName);
            }
        }
        return names;
    }

    static String extractOwnedFilename(String rawPath, String folderName) {
        if (rawPath == null || rawPath.trim().isEmpty() || folderName == null) {
            return null;
        }
        String trimmed = rawPath.trim();
        String path = trimmed;
        if (trimmed.startsWith("file://")) {
            try {
                String parsedPath = Uri.parse(trimmed).getPath();
                if (parsedPath != null) {
                    path = parsedPath;
                }
            } catch (Exception ignored) {
                path = trimmed.substring("file://".length());
            }
        } else if (trimmed.contains("://")) {
            return null;
        }

        String normalized = path.replace('\\', '/');
        String marker = "/" + folderName + "/";
        int idx = normalized.lastIndexOf(marker);
        if (idx < 0) {
            if (normalized.startsWith(folderName + "/")) {
                String rel = normalized.substring(folderName.length() + 1);
                return isSimpleFilename(rel) ? rel : null;
            }
            return null;
        }
        String fileName = normalized.substring(idx + marker.length());
        return isSimpleFilename(fileName) ? fileName : null;
    }

    private static boolean isSimpleFilename(String name) {
        return name != null
                && !name.isEmpty()
                && !name.contains("/")
                && !name.contains("..")
                && !".".equals(name);
    }

    private static void pruneDirectory(File dir, Set<String> referencedNames) {
        if (!dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isFile() && !referencedNames.contains(file.getName())) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }
}
