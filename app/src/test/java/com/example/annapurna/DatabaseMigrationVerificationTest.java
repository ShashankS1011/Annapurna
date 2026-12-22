// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class DatabaseMigrationVerificationTest {

    @Test
    public void testMigrationsDefinedAndNotNull() {
        assertNotNull(AppDatabase.MIGRATION_5_6);
        assertEquals(5, AppDatabase.MIGRATION_5_6.startVersion);
        assertEquals(6, AppDatabase.MIGRATION_5_6.endVersion);

        assertNotNull(AppDatabase.MIGRATION_6_7);
        assertEquals(6, AppDatabase.MIGRATION_6_7.startVersion);
        assertEquals(7, AppDatabase.MIGRATION_6_7.endVersion);

        assertNotNull(AppDatabase.MIGRATION_7_8);
        assertEquals(7, AppDatabase.MIGRATION_7_8.startVersion);
        assertEquals(8, AppDatabase.MIGRATION_7_8.endVersion);
    }
}
