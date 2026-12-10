# Annapurna - Family Cookbook, Meal Planner & Kitchen Assistant

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)
[![Good First Issues](https://img.shields.io/github/issues/ShashankS1011/Annapurna/good%20first%20issue?color=7057ff&label=good%20first%20issues)](https://github.com/ShashankS1011/Annapurna/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22)

Annapurna is an offline-first native Android application built to preserve generational family recipes, organize 7-day meal schedules, manage grocery and pantry lists, and assist hands-free cooking in the kitchen. Built with Java 11, Room Persistence Library (Schema v6), MVVM architecture, Material Components, and Jetpack Media3 ExoPlayer.

![Annapurna Showcase Banner](docs/social-preview.png)

---

## Download

[![Download APK](https://img.shields.io/badge/Download_APK-v2.5.0-2EA44F?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ShashankS1011/Annapurna/releases/tag/v2.5.0)

[Direct APK Download (v2.5.0)](https://github.com/ShashankS1011/Annapurna/releases/download/v2.5.0/app-debug.apk) | [All Releases](https://github.com/ShashankS1011/Annapurna/releases)

---

## Visual Showcase & Spice Themes

Annapurna ships with 5 adaptive Spice Themes (`Kesar`, `Tulsi`, `Mitti`, `Masala`, and `Haldi`) supporting System Default, Light, and Dark appearance modes across activities and the home screen widget.

![Annapurna Spice Themes Palette](docs/spice-themes-palette.png)

### Screen Gallery Checklist

When capturing or updating real device screenshots under `docs/screenshots/`, match the slots below to display them side-by-side:

| Screen | Purpose | Target Asset Path |
| :--- | :--- | :--- |
| **Recipe Vault** | Search, category chips, sorting, and favorite toggles | `docs/screenshots/01-recipe-vault.png` |
| **Recipe Detail & Scaler** | Dynamic serving scaling, timers, TTS steps, and video playback | `docs/screenshots/02-recipe-detail.png` |
| **7-Day Meal Planner** | Weekly Breakfast/Lunch/Snack/Dinner slots and daily macros | `docs/screenshots/03-meal-planner.png` |
| **Grocery & Pantry** | Progress bar, pantry auto-matching, and checklist sharing | `docs/screenshots/04-grocery-pantry.png` |
| **Themes & Settings** | 5 Spice Themes, Light/Dark modes, and v3 JSON backup | `docs/screenshots/05-settings-themes.png` |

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

### 2. YouTube, Instagram & Schema.org Web Recipe Import
* **Smart Video & Web Recipe Importer:** Automatically extracts YouTube oEmbed titles, channel names, thumbnails, and structured ingredients/steps from video descriptions, parses Instagram Reel captions and handles, and fetches Schema.org JSON-LD Recipe metadata using linear-time scanning (`WebRecipeParserUtil`).
* **Interactive Video Player & Media Bar:** Displays a clickable cover thumbnail and Play overlay for YouTube (Standard, Shorts, Live) and Instagram Reels with an inline `WebView` player (`Play Here`) plus one-tap `Open in YouTube` / `Open in Instagram` actions, alongside Jetpack Media3 ExoPlayer with timestamp resume for local gallery videos and Android System Share Sheet support.

### 3. Hands-Free Cooking Assistant
* **Dynamic Serving Size Scaler & Unit Converter:** Adjust servings on the fly and toggle ingredients between original kitchen units (cups, tbsp, tsp, fl oz, oz, lb) and metric equivalents (`ml`, `g`) in `RecipeDetailActivity`, sending converted quantities straight to your grocery list.
* **Markdown & Printable HTML Export:** Share any scaled recipe as clean Markdown or export standalone `.md` and styled printable `.html` files via Android Storage Access Framework.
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

### 6. Themes, Backup, Starter Vault & Localization
* **5 Spice Themes + Appearance Modes:** Choose between Kesar (Saffron Orange), Tulsi (Botanical Green), Mitti (Terracotta Brown), Masala (Spiced Crimson), and Haldi (Turmeric Yellow), paired with Light, Dark, or System Default modes in Settings.
* **Sample Starter Recipes & Full v3 JSON Backup:** Load 4 curated family starter recipes with duplicate protection directly from Settings, or export and import full recipes, meal plans, grocery items, and pantry staples with recipe ID remapping.
* **Multilingual Localization & Vector UI:** Full English, Hindi (`values-hi`), and Marathi (`values-mr`) support with proper `<plurals>`, Android 12+ SplashScreen API, dynamic launcher shortcuts, monochrome themed app icon, and 24dp Material vector icons throughout.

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
│       │   │   ├── RecipeDetailActivity.java       # Scaling, unit toggle, timers, TTS & exports
│       │   │   ├── RecipeScalerUtil.java           # Scaling, metric conversion, Markdown/HTML & pantry helpers
│       │   │   ├── SampleRecipeSeeder.java         # Curated family starter recipes seeder
│       │   │   ├── SettingsActivity.java           # Appearance, themes, backup, samples & bulk delete
│       │   │   ├── ThemeHelper.java                # Preference keys & theme resolution
│       │   │   ├── TodayMealWidgetProvider.java    # Spice-themed home screen widget
│       │   │   └── WebRecipeParserUtil.java        # Schema.org JSON-LD & OpenGraph parser
│       │   └── res/
│       │       ├── drawable/                       # Material 24dp vectors & adaptive assets
│       │       ├── layout/                         # Screen & widget XML layouts
│       │       ├── values/                         # English strings, colors & themes
│       │       ├── values-hi/                      # Hindi translations & plurals
│       │       └── values-mr/                      # Marathi translations & plurals
│       ├── test/                                   # Local JVM unit tests
│       └── androidTest/                            # Instrumented Room, Backup & WebParser tests
├── docs/                                           # Social preview banner & theme palette visuals
├── .github/
│   ├── ISSUE_TEMPLATE/                             # Bug report & feature request forms
│   ├── PULL_REQUEST_TEMPLATE.md                    # PR verification checklist
│   └── workflows/                                  # Android CI & CodeQL workflows
├── CONTRIBUTING.md                                 # Contributor setup & style guide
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

# Run local JVM unit tests
./gradlew testDebugUnitTest

# Run Android Lint checks
./gradlew lintDebug

# Build debug & release APKs
./gradlew assembleDebug assembleRelease
```

---

## Contributing

Contributions, translations, bug reports, and UI improvements are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request, and check open [`good first issue`](https://github.com/ShashankS1011/Annapurna/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22) tickets if you are looking for a great place to start.

---

## Developer & Creator

Created and maintained by **Shashank Singh** ([GitHub](https://github.com/ShashankS1011)).

---

## License

This project is open-source software licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
