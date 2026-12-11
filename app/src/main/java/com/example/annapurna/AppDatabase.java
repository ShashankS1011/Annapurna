// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {RecipeEntity.class, GroceryItemEntity.class, MealPlanEntity.class, PantryItemEntity.class},
        version = 6,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract RecipeDao recipeDao();
    public abstract GroceryDao groceryDao();
    public abstract MealPlanDao mealPlanDao();
    public abstract PantryDao pantryDao();

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE recipes ADD COLUMN servings INTEGER NOT NULL DEFAULT 2");
        }
    };

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "annapurna_database"
                            )
                            .addMigrations(MIGRATION_5_6)
                            // Allow destructive upgrade only from legacy dev schemas 1..4; future versions must supply explicit Migrations
                            .fallbackToDestructiveMigrationFrom(true, 1, 2, 3, 4)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
