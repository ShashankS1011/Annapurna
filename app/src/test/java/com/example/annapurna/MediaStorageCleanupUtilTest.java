// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MediaStorageCleanupUtilTest {

    @Test
    public void extractOwnedFilename_handlesFilePathsAndRejectsUnsafeOrRemoteUris() {
        assertEquals(
                "photo_12345.jpg",
                MediaStorageCleanupUtil.extractOwnedFilename(
                        "file:///data/user/0/com.example.annapurna/files/recipe_photos/photo_12345.jpg",
                        MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS
                )
        );
        assertEquals(
                "vid_99.mp4",
                MediaStorageCleanupUtil.extractOwnedFilename(
                        "recipe_videos/vid_99.mp4",
                        MediaStorageCleanupUtil.DIR_RECIPE_VIDEOS
                )
        );
        assertNull(MediaStorageCleanupUtil.extractOwnedFilename(
                "https://example.com/recipe_photos/photo.jpg",
                MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS
        ));
        assertNull(MediaStorageCleanupUtil.extractOwnedFilename(
                "content://media/external/images/media/42",
                MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS
        ));
        assertNull(MediaStorageCleanupUtil.extractOwnedFilename(
                "recipe_photos/../secret.jpg",
                MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS
        ));
    }

    @Test
    public void collectReferencedFilenames_findsOwnedPhotosAndVideos() {
        RecipeEntity r1 = new RecipeEntity("Poha", "Mom", "Breakfast", "file:///data/app/files/recipe_videos/vid_1.mp4");
        r1.setThumbnailUrl("file:///data/app/files/recipe_photos/photo_1.jpg");

        RecipeEntity r2 = new RecipeEntity("Chai", "Dad", "Beverages", "https://youtu.be/abc");
        r2.setThumbnailUrl("https://img.youtube.com/vi/abc/hqdefault.jpg");

        Set<String> photos = MediaStorageCleanupUtil.collectReferencedFilenames(
                Arrays.asList(r1, r2),
                MediaStorageCleanupUtil.DIR_RECIPE_PHOTOS
        );
        Set<String> videos = MediaStorageCleanupUtil.collectReferencedFilenames(
                Arrays.asList(r1, r2),
                MediaStorageCleanupUtil.DIR_RECIPE_VIDEOS
        );

        assertEquals(1, photos.size());
        assertTrue(photos.contains("photo_1.jpg"));
        assertFalse(photos.contains("vid_1.mp4"));

        assertEquals(1, videos.size());
        assertTrue(videos.contains("vid_1.mp4"));
    }
}
