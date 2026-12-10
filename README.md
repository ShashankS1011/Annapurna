# Annapurna - Family Cookbook, Meal Planner & Kitchen Assistant

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)

Annapurna is an offline-first native Android application built to preserve generational family recipes, organize 7-day meal schedules, manage grocery and pantry lists, and assist hands-free cooking in the kitchen. Built with Java 11, Room Persistence Library (Schema v6), MVVM architecture, Material Components, and Jetpack Media3 ExoPlayer.

---

## Download

[![Download APK](https://img.shields.io/badge/Download_APK-v2.2.0-2EA44F?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ShashankS1011/Annapurna/releases/latest)

---

## Application Architecture

```mermaid
graph TD
    subgraph UI ["1. Presentation Layer (Activities, Widget & Material Vectors)"]
        A["MainActivity - Vault, Search & Sorting"]
        B["RecipeDetailActivity - Scaling, Timers, TTS & Media"]
        C["MealPlannerActivity - 7-Day Schedule & Macros"]
        D["GroceryListActivity - Checklist & Pantry Staples"]
        E["TodayMealWidgetProvider - Home Screen Widget"]
    end

    subgraph Logic ["2. Domain & Utility Layer (MVVM)"]
        F["RecipeViewModel & RecipeRepository"]
        G["RecipeScalerUtil - Fractions, Nutrition & Share Formatter"]
        H["WebRecipeParserUtil - Linear-Time JSON-LD & OpenGraph"]
        I["BackupHelper - v3 Full JSON Export/Import"]
    end

    subgraph Storage ["3. Offline Persistence Layer"]
        J[("Room SQLite Database v6")]
        K["Recipes, Meal Plans, Grocery Items & Pantry"]
    end

    subgraph Media ["4. Media & Platform Layer"]
        L["Jetpack Media3 ExoPlayer (Local Video Resume)"]
        M["YouTube & Instagram Embed WebView + Share Target"]
        N["Android TextToSpeech & Dynamic Shortcuts"]
    end

    UI --> Logic
    Logic --> Storage
    Logic --> Media
```

---

## Key Features

### 1. Recipe Vault, Search & Sorting
* **Structured Family Vault:** Store ingredients, step-by-step instructions, prep/cook times, base servings, difficulty, chef credits, special occasions, secret family tips, and nutritional macros.
* **Smart Search & Filters:** Filter by category (`All`, `Favorites`, `Quick (<30m)`, `Breakfast`, `Main Course`, `Sweets`, `Snacks`, `Beverages`, `Side Dish`, `General`) and search across recipe names, chefs, ingredients, and occasions.
* **Persistent Sorting:** Sort recipes by Newest First, Name (A-Z), Quickest First, or Favorites First, with an automatic filter-reset empty state.
* **Unsaved Changes Guard:** Prevents accidental data loss when backing out of recipe edits.

### 2. Schema.org Web Recipe Import & Media Playback
* **Rich Web Recipe Importer:** Fetches Schema.org JSON-LD Recipe metadata, OpenGraph tags, and HTML titles over `HttpURLConnection` using linear-time parsing (`WebRecipeParserUtil`) with zero polynomial regex backtracking.
* **Multi-Source Video Support:** Plays local gallery videos with Jetpack Media3 ExoPlayer (saving and resuming playback timestamps), embeds YouTube/Instagram links safely, and accepts links directly via Android's System Share Sheet.

### 3. Hands-Free Cooking Assistant
* **Dynamic Serving Size Scaler:** Adjust servings on the fly; scales integer, decimal, fraction (`1/2`), mixed fraction (`1 1/2`), and nutrition figures automatically and sends scaled quantities straight to the grocery list.
* **Countdown & Stopwatch Timers:** Built-in timer supporting `elapsedRealtime` accuracy, quick countdown presets (`5m`, `10m`, `15m`, or custom duration), and completion alert chime.
* **Step-by-Step Voice Assistant:** Android TextToSpeech reads instructions line by line with Previous/Next step controls and an inline active-step preview.
* **Active Cooking Screen Mode:** Keeps the device screen awake while viewing or playing recipes.

### 4. Weekly Meal Planner & Home Screen Widget
* **7-Day Schedule:** Plan Breakfast, Lunch, Snacks, and Dinner for every day of the week with live daily calorie, protein, carb, and fat totals.
* **Quick Controls:** Open planned recipes directly from slot cards, long-press any planned slot to remove it, clear the entire week with confirmation, or share the weekly plan as clean text.
* **Spice-Themed Launcher Widget:** AppWidget (`TodayMealWidgetProvider`) showing today's planned meals on the Android home screen, automatically styled to match your active Spice Theme.

### 5. Smart Grocery List & Pantry Matching
* **One-Tap Ingredient Import:** Generate grocery items from any single recipe or the entire weekly meal plan without duplicating unpurchased entries.
* **Word-Boundary Pantry Matching:** Maintain your kitchen pantry staples and check off matching grocery items automatically using whole-word regex boundaries.
* **Progress Tracking & Sharing:** Live shopping progress bar, strikethrough completion state, clear-purchased/clear-all actions, and one-tap sharing of unpurchased items.

### 6. Themes, Backup & Platform Polish
* **5 Spice Themes + Appearance Modes:** Choose between Kesar (Saffron Orange), Tulsi (Botanical Green), Mitti (Terracotta Brown), Masala (Spiced Crimson), and Haldi (Turmeric Yellow), paired with Light, Dark, or System Default modes in Settings.
* **Full v3 JSON Backup & Restore:** Export and import recipes, meal plans, grocery items, and pantry staples with duplicate detection and recipe ID remapping.
* **Bilingual Localization & Vector UI:** Full English and Hindi (`values-hi`) support with proper `<plurals>`, Android 12+ SplashScreen API, dynamic launcher shortcuts, monochrome themed app icon, and 24dp Material vector icons throughout.

---

## Technical Specifications

| Component | Specification / Library |
| :--- | :--- |
| **Language & Tooling** | Java 11, Gradle Kotlin DSL (`build.gradle.kts`) |
| **Android SDK** | Min SDK 24 (Android 7.0), Compile & Target SDK 37 |
| **Architecture** | MVVM (`ViewModel`, `Repository`, `LiveData`) + `BaseActivity` |
| **Database** | Room Persistence Library (`Schema v6` with `Migration(1,2)` through `Migration(5,6)`) |
| **Media & Images** | Jetpack Media3 ExoPlayer, Glide 5, Restricted WebView Embeds |
| **UI & Resources** | Material Components, Core SplashScreen, ViewBinding, 24dp Material Vectors |
| **Networking & Parsing** | `java.net.HttpURLConnection`, `org.json`, linear-time HTML extraction |
| **Quality & Security** | JUnit 4 unit tests, AndroidX Espresso/Room instrumentation tests, Android Lint (0 issues), CodeQL |

---

## Project Structure

```
Annapurna/
├── app/
│   ├── schemas/com.example.annapurna.AppDatabase/   # Exported Room schemas (v1-v6)
│   └── src/
│       ├── main/
│       │   ├── java/com/example/annapurna/
│       │   │   ├── AnnapurnaApp.java               # App init, shortcuts & shared executor
│       │   │   ├── AppDatabase.java                # Room database v6 & migrations
│       │   │   ├── BackupHelper.java               # v3 full JSON backup/restore
│       │   │   ├── BaseActivity.java               # Dynamic Spice & appearance theming
│       │   │   ├── GroceryListActivity.java        # Shopping list, pantry & sharing
│       │   │   ├── MainActivity.java               # Recipe vault, filters, search & sort
│       │   │   ├── MealPlannerActivity.java        # 7-day planner, macros & quick clear
│       │   │   ├── RecipeAdapter.java              # DiffUtil RecyclerView adapter
│       │   │   ├── RecipeDetailActivity.java       # Scaling, timers, TTS & media player
│       │   │   ├── RecipeScalerUtil.java           # Ingredient scaling, pantry & share helpers
│       │   │   ├── SettingsActivity.java           # Appearance, themes, backup & bulk delete
│       │   │   ├── ThemeHelper.java                # Preference keys & theme resolution
│       │   │   ├── TodayMealWidgetProvider.java    # Spice-themed home screen widget
│       │   │   └── WebRecipeParserUtil.java        # Schema.org JSON-LD & OpenGraph parser
│       │   └── res/
│       │       ├── drawable/                       # Material 24dp vectors & adaptive assets
│       │       ├── layout/                         # Screen & widget XML layouts
│       │       ├── values/                         # English strings, colors & themes
│       │       └── values-hi/                      # Hindi translations & plurals
│       ├── test/                                   # Local JVM unit tests
│       └── androidTest/                            # Instrumented Room, Backup & WebParser tests
├── .github/workflows/                              # Android CI & CodeQL workflows
└── README.md
```

---

## Getting Started

### Prerequisites
* Android Studio (Koala / Ladybug / Meerkat or newer)
* JDK 17+ (compiling Java 11 bytecode via Gradle toolchain)
* Android SDK Platform 37

### Build & Verify
```bash
# Clone the repository
git clone https://github.com/ShashankS1011/Annapurna.git
cd Annapurna

# Run local unit tests
./gradlew testDebugUnitTest

# Run Android Lint checks
./gradlew lintDebug

# Build debug & release APKs
./gradlew assembleDebug assembleRelease
```

---

## Developer & Creator

Created and maintained by **Shashank Singh** ([GitHub](https://github.com/ShashankS1011)).

---

## License

This project is open-source software licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
