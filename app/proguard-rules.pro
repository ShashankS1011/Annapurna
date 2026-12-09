# ProGuard / R8 Rules for Annapurna Production Builds

# Keep Room Entities, DAOs, and Database
-keep class com.example.annapurna.*Entity { *; }
-keep interface com.example.annapurna.*Dao { *; }
-keep class * extends androidx.room.RoomDatabase

# Keep Media3 ExoPlayer Components
-keep class androidx.media3.** { *; }

# Keep Android AppWidgetProvider
-keep class com.example.annapurna.TodayMealWidgetProvider { *; }
