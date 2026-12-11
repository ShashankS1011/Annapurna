// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class AppDatabaseMigrationTest {

    private static final String TEST_DB = "migration-test-db";

    @Rule
    public MigrationTestHelper helper = new MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AppDatabase.class
    );

    @Test
    public void migrate5To6AddsServingsDefault2() throws IOException {
        try (SupportSQLiteDatabase db = helper.createDatabase(TEST_DB, 5)) {
            db.execSQL("INSERT INTO recipes (name, chef, category, videoPath, prepTimeMinutes, cookTimeMinutes, isFavorite, lastPlaybackPositionMs) " +
                    "VALUES ('Khichdi', 'Mom', 'Main Course', '', 10, 20, 0, 0)");
        }

        try (SupportSQLiteDatabase db = helper.runMigrationsAndValidate(TEST_DB, 6, true, AppDatabase.MIGRATION_5_6)) {
            try (android.database.Cursor cursor = db.query("SELECT name, servings FROM recipes WHERE name = 'Khichdi'")) {
                assertTrue(cursor.moveToFirst());
                assertEquals("Khichdi", cursor.getString(0));
                assertEquals(2, cursor.getInt(1));
            }
        }
    }
}
