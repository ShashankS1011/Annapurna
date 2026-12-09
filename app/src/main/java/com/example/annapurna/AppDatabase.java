package com.example.annapurna;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {RecipeEntity.class, GroceryItemEntity.class, MealPlanEntity.class, PantryItemEntity.class},
        version = 5,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract RecipeDao recipeDao();
    public abstract GroceryDao groceryDao();
    public abstract MealPlanDao mealPlanDao();
    public abstract PantryDao pantryDao();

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
                            // Allow destructive upgrade only from legacy dev schemas 1..4; future v6+ must supply explicit Migrations
                            .fallbackToDestructiveMigrationFrom(true, 1, 2, 3, 4)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
