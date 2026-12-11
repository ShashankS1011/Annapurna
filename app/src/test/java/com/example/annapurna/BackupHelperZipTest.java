// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BackupHelperZipTest {

    @Test
    public void isSafeSingleFilename_acceptsNormalNamesAndRejectsTraversal() {
        assertTrue(BackupHelper.isSafeSingleFilename("photo_halwa_123.jpg"));
        assertTrue(BackupHelper.isSafeSingleFilename("restored_dish.png"));

        assertFalse(BackupHelper.isSafeSingleFilename(null));
        assertFalse(BackupHelper.isSafeSingleFilename(""));
        assertFalse(BackupHelper.isSafeSingleFilename("."));
        assertFalse(BackupHelper.isSafeSingleFilename("../secret.jpg"));
        assertFalse(BackupHelper.isSafeSingleFilename("sub/dir/photo.jpg"));
        assertFalse(BackupHelper.isSafeSingleFilename("sub\\photo.jpg"));
    }
}
