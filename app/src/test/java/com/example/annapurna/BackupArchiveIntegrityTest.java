// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BackupArchiveIntegrityTest {

    @Test
    public void testSafeFilenameAndPathTraversalGuards() {
        assertTrue(BackupHelper.isSafeSingleFilename("photo1.jpg"));
        assertTrue(BackupHelper.isSafeSingleFilename("recipe_photo_123.png"));

        assertFalse(BackupHelper.isSafeSingleFilename(""));
        assertFalse(BackupHelper.isSafeSingleFilename("../photo1.jpg"));
        assertFalse(BackupHelper.isSafeSingleFilename("sub/photo1.jpg"));

        assertTrue(BackupHelper.isTraversalOrAbsoluteEntryName("../backup.json"));
        assertTrue(BackupHelper.isTraversalOrAbsoluteEntryName("/etc/passwd"));
        assertTrue(BackupHelper.isTraversalOrAbsoluteEntryName("C:/Windows/System32"));
        assertFalse(BackupHelper.isTraversalOrAbsoluteEntryName("backup.json"));
        assertFalse(BackupHelper.isTraversalOrAbsoluteEntryName("recipe_photos/photo.jpg"));
    }
}
