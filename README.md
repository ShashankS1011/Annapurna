# Annapurna - Family Cookbook, Meal Planner & Kitchen Assistant

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![PR Quality & Hygiene](https://github.com/ShashankS1011/Annapurna/actions/workflows/pr-quality.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/pr-quality.yml)
[![Release Verification](https://github.com/ShashankS1011/Annapurna/actions/workflows/release-verification.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/release-verification.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![Latest Release](https://img.shields.io/github/v/release/ShashankS1011/Annapurna?label=Release&color=2EA44F)](https://github.com/ShashankS1011/Annapurna/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)
[![Good First Issues](https://img.shields.io/github/issues/ShashankS1011/Annapurna/good%20first%20issue?color=7057ff&label=good%20first%20issues)](https://github.com/ShashankS1011/Annapurna/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22)

**Annapurna** is an offline-first, zero-tracker native Android app built to preserve generational family recipes, organize 7-day meal schedules, manage grocery and pantry lists, and assist hands-free cooking in the kitchen. The cookbook, planner, grocery/pantry lists, and cooking tools all work with no connection at all; the network is used only when you explicitly ask for it - importing a recipe link, streaming a linked video, checking for an app update, or downloading an on-device translation language pack. Built with Java 11, Room Persistence Library (Schema v17), MVVM architecture with ViewModels, Material Components, and Jetpack Media3 ExoPlayer.

![Annapurna Showcase Banner](docs/annapurna-banner-2560x1280.png)

---

## Why Annapurna?

| Privacy First & Works Offline | Your Hands-Free Cooking Partner | Smart Recipe & Meal Hub |
| :--- | :--- | :--- |
| No ads, no account sign-ups, and zero tracking. Your recipes and meal plans stay safely on your phone, never on a distant cloud server. You can back up or move your cookbook anytime with one tap. | Cook stress-free with built-in timers, step-by-step voice instructions, and a screen that stays awake while your hands are messy. Cooking for a bigger crowd? Scale ingredient portions instantly with a single tap. | Save recipes instantly from YouTube, Instagram Reels, or your favorite food blogs using just a link. Plan your weekly meals in seconds, watch recipe videos right inside the app, and automatically generate your grocery shopping list. |

---

## Download & Install

<a href="https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna.apk"><img alt="Download Universal APK" width="23.8%" src="https://img.shields.io/badge/Download_APK-v3.1.1-2EA44F?style=for-the-badge&logo=android&logoColor=white"></a> <a href="obtainium://app?r=https://github.com/ShashankS1011/Annapurna"><img alt="Obtainium 1-Tap" width="22.5%" src="https://img.shields.io/badge/Obtainium-Add_App-6750A4?style=for-the-badge&logo=android&logoColor=white"></a> <a href="https://gitlab.com/fdroid/rfp/-/work_items/5117"><img alt="F-Droid RFP" width="22%" src="https://img.shields.io/badge/F--Droid-RFP_%235117-37474F?style=for-the-badge&logo=f-droid&logoColor=white"></a>

### How to Install on Android in 3 Easy Steps:
1. **Tap Download**: Tap [Download Direct APK (v3.1.1)](https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna.apk) on your phone.
2. **Open Downloaded File**: Tap **Open** in your browser's download notification when complete.
3. **Allow & Install**: If Android prompts *"For your security, your phone is not allowed to install unknown apps"*, tap **Settings → Allow from this source**, then tap **Install**.

<div align="center">
  <br />
  <a href="https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna.apk"><img src="docs/download-qr.png" alt="Scan QR Code to Download Annapurna APK" width="220" style="border-radius: 16px; box-shadow: 0 4px 16px rgba(0,0,0,0.25);" /></a>
  <br />
  <sub>Scan with your phone camera to download <strong>Annapurna v3.1.1 APK</strong> directly</sub>
</div>

<br />

* **Direct Universal APK:** [Download Latest APK (v3.1.1)](https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna.apk) — this is the main build and includes every feature. | [Latest Release Notes](https://github.com/ShashankS1011/Annapurna/releases/latest) | [All Releases](https://github.com/ShashankS1011/Annapurna/releases)
* **Free and open source build:** [Annapurna-foss.apk](https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna-foss.apk) is for F-Droid and other FOSS users. It leaves out Google ML Kit, so imported recipe metadata translation and receipt photo text recognition are not available in that build. Plain text bill import, the Hindi interface, sample recipes and read aloud still work. Both builds use the same package name and signing key, so they cannot sit side by side on one phone. Installing one replaces the other.
* **1-Tap Auto-Update with [Obtainium](https://obtainium.imranr.dev/):** Tap [Add to Obtainium](obtainium://app?r=https://github.com/ShashankS1011/Annapurna) on your phone or paste `https://github.com/ShashankS1011/Annapurna` to receive automatic release updates directly.

---

<div align="center">

## Screenshots & Visual Feature Gallery

### Light Mode Features

| Recipe Vault | Recipe Detail & Timers | Weekly Meal Planner | Grocery & Progress |
| :---: | :---: | :---: | :---: |
| ![Recipe Vault Light](docs/screenshots/1.png) | ![Recipe Detail Light](docs/screenshots/2.png) | ![Weekly Meal Planner Light](docs/screenshots/9_light_meal_planner.png) | ![Grocery List Light](docs/screenshots/10_light_grocery_list.png) |

| Thermal Receipt OCR | Pantry & What Can I Cook | Planner Schedule | Grocery & Pantry Overview |
| :---: | :---: | :---: | :---: |
| ![Thermal Receipt OCR Light](docs/screenshots/11_light_receipt_scan.png) | ![Pantry Intelligence Light](docs/screenshots/12_light_pantry_matcher.png) | ![Weekly Planner Light](docs/screenshots/3.png) | ![Grocery List Overview Light](docs/screenshots/4.png) |

### Dark Mode Features

| Dark Recipe Vault | Dark Meal Planner | Dark Grocery List | Compose M3 About Screen |
| :---: | :---: | :---: | :---: |
| ![Recipe Vault Dark](docs/screenshots/13_dark_recipe_vault.png) | ![Weekly Meal Planner Dark](docs/screenshots/14_dark_meal_planner.png) | ![Grocery List Dark](docs/screenshots/15_dark_grocery_list.png) | ![About Screen Dark](docs/screenshots/16_dark_about_compose.png) |

| Hands-Free Cooking Mode | Add & Auto-Import Recipe | Settings & Spice Themes | Dark Vault Card Grid |
| :---: | :---: | :---: | :---: |
| ![Hands-Free Cooking Mode Dark](docs/screenshots/5.png) | ![Add and Auto-Import Recipe Dark](docs/screenshots/6.png) | ![Settings and Spice Themes Dark](docs/screenshots/7.png) | ![Recipe Vault Card Grid Dark](docs/screenshots/8.png) |

</div>

---

## App Video Walkthrough

<div align="center">
  <a href="https://github.com/ShashankS1011/Annapurna/raw/master/docs/annapurna-demo.mp4">
    <img src="docs/annapurna-demo.webp" alt="Annapurna App Video Walkthrough (Click to Watch Full HD 1080p 60 FPS Video)" width="360" style="border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.3);" />
  </a>
  <br />
  <br />
  <sub>30-second Annapurna app video walkthrough created and contributed by <strong>Vishaal S</strong> (<a href="https://github.com/Butteryjam">@Butteryjam</a>). (<a href="https://github.com/ShashankS1011/Annapurna/raw/master/docs/annapurna-demo.mp4">Watch / Download Native 1080p 60 FPS MP4 Video</a>)</sub>
</div>

---

## Visual Showcase & Spice Themes

Annapurna ships with 5 adaptive Spice Themes (`Kesar`, `Tulsi`, `Mitti`, `Masala`, and `Haldi`) supporting System Default, Light, and Dark appearance modes across activities and the home screen widget.

![Annapurna Spice Themes Palette](docs/spice-themes-palette-m3.png)

---

## Application Architecture

```mermaid
graph TD
    subgraph User["Annapurna App Features"]
        A["Recipe Vault & OCR Extractor"]
        B["7-Day Meal Planner"]
        C["Grocery & Pantry Inventory"]
        D["Hands-Free Cooking Assistant"]
    end

    subgraph Core["Engine & Architecture (MVVM)"]
        E["Repository & ViewModels"]
        F["Recipe Scaler & Strategy Web Parsers"]
        G["Zip Backup & Exporter"]
    end

    subgraph Storage["Offline Storage & Platform"]
        H[("Room SQLite Database v17")]
        I["Media3 ExoPlayer & Speech TTS Voice"]
        J["Spice Themes & 6 Languages"]
    end

    User --> Core
    Core --> Storage
```

---

**Architecture & Data Flow:** See [docs/architecture.md](docs/architecture.md) for the offline-first application architecture, Room/MVVM layers, background execution, recipe import flow, and UI data paths.

**Database & API Reference:** See [docs/data_models.md](docs/data_models.md) for the Room database schema, entity relationships, DAO operations, and migration history.

## Key Features

### 1. Recipe Vault, Search, Similarity & Safe Undo
* **Bulk collections:** Long-press a recipe (or use TalkBack’s **Select recipes** action), tap more recipes, then choose [**Add to collection**](docs/screenshots/vault-selection.png). Pick an existing label or [create a new one](docs/screenshots/vault-collection.png). The [result](docs/screenshots/vault-result.png) shows how many recipes were added and how many were skipped as duplicates.
* **Structured Family Vault:** Store ingredients, step-by-step instructions, prep/cook times, base servings, difficulty, chef credits, special occasions, secret family tips, and nutritional macros.
* **Smart Search, Filters & Cosine Similarity:** Filter by category (`All`, `Favorites`, `Quick (<30m)`, `Breakfast`, `Main Course`, `Sweets`, `Snacks`, `Beverages`, `Side Dish`, `General`), custom labels (`Manage Labels`), diabetic-friendly ingredient rules, and TF-IDF ingredient cosine similarity recommendations (`RecipeFilterHelper.calculateSimilarRecipes`).
* **Responsive Two-Pane Adaptive Layout:** Automatically switches to a side-by-side list-and-detail layout on tablets and large screens (`AdaptiveLayoutHelper`) while preserving compact navigation on phones.
* **Persistent Sorting, Surprise Me & One-Tap Duplicate:** Sort recipes by Newest First, Name (A-Z), Quickest First, or Favorites First, roll a random pick with **Surprise Me**, or duplicate any recipe into an editable copy right from the detail screen.
* **Undo Protection & Media Cleanup:** Deleting a recipe offers an Undo Snackbar that restores both the recipe and its scheduled meal plan slots, while permanently removing orphaned local photos/videos once deletion is finalized.
* **Unsaved Changes Guard:** Prevents accidental data loss when backing out of recipe edits.

### 2. Local Recipe Photos, OCR Scanning & Extensible Strategy Web Importer
* **Local Recipe Photo Picker & OCR Extractor:** Attach custom gallery photos (`Attach Recipe Photo`) copied safely into app vault storage, or scan physical cookbook pages using on-device OCR text recognition and regex step heuristics (`OcrTextExtractorUtil`).
* **Extensible Web & Video Importer (Strategy Pattern):** Pasting or sharing links from **YouTube, Instagram, TikTok, Facebook, X, Pinterest**, or recipe web pages automatically extracts title, author name, thumbnail, times, servings, ingredients, steps, and notes using modular parser strategies (`YouTubeRecipeParser`, `InstagramRecipeParser`, `JsonLdRecipeParser`, `WebParserRegistry`).
* **Optional On-Device Recipe Translation:** Automatically translates imported titles, ingredients, and steps into your selected app language (English, Hindi, Marathi, Gujarati, Tamil, or Bengali) using on-device ML Kit (`ImportTranslationUtil` & `MlKitMetadataTranslator`), while preserving the original text in recipe notes.
* **Interactive Video Player & Hardware Acceleration:** Uploaded gallery videos are copied safely into app storage so permissions never expire, display a cover thumbnail and tap-to-play overlay in Recipe Detail, and offer inline Media3 ExoPlayer with TextureView GPU hardware acceleration and low-latency buffer control (`RecipeMediaController`).
* **Link not importing?** See the [recipe import troubleshooting guide](docs/import-troubleshooting.md).

### 3. Hands-Free Cooking Assistant & Voice Command Parser
* **Full-Screen Step-by-Step Cooking Mode:** Distraction-free step reader with Previous/Next step navigation, TextToSpeech (`Read Step`), wake-lock toggle, synced timer bar, step duration predictor (`RecipeDetailHelper.predictAdjustedCookTime`), and an **Ingredients** quick-view bottom sheet showing scaled & converted checklists.
* **Hands-Free Speech Command Parser:** Voice recognition listener parsing commands ("next", "previous", "start", "pause", "reset") in English, Hindi, and Marathi (`CookingTimerController.parseVoiceCommand`).
* **Dynamic Serving Size Scaler & Unit Converter:** Adjust servings on the fly, or scale the whole recipe with one-tap portion chips (0.5x, 1x, 2x, 3x), and toggle ingredients between original kitchen units (cups, tbsp, tsp, fl oz, oz, lb) and metric equivalents (`ml`, `g`) in `RecipeDetailActivity`, sending only missing ingredients to your grocery list.
* **Picture, Markdown, Printable HTML & Recipe Bundle Export:** Share any scaled recipe as plain text, PNG pictures in your app theme (a long recipe becomes several numbered pictures), Markdown, or a standalone `.zip` recipe bundle (with local media), or export styled `.md` / `.html` files via Android Storage Access Framework.
* **Background-Safe Countdown & Stopwatch Timers:** Built-in timer supporting `elapsedRealtime` accuracy, quick countdown presets (`5m`, `10m`, `15m`, or custom duration), foreground alarm chime, and `TimerAlertReceiver` completion notifications when backgrounded.

### 4. Weekly Meal Planner & Home Screen Widget
* **7-Day Schedule:** Plan Breakfast, Lunch, Snacks, and Dinner for every day of the week with live daily calorie, protein, carb, and fat totals and macro calorie percentage distributions (`RecipeDetailHelper.calculateMacroPercentages`).
* **Searchable Planner & Quick Controls:** Search recipes directly inside slot pickers, duplicate a full day's meals with **Copy Day**, save a favorite week and reapply it with **Weekly Templates**, swipe/clear planned slots with Undo Snackbar recovery, clear the entire week with confirmation and Undo, or share either a single day or the weekly plan.
* **Spice-Themed Actionable Widget:** AppWidget (`TodayMealWidgetProvider` & `GlanceWidgetHelper`) showing today's planned meals on the Android home screen, automatically styled to match your active Spice Theme and opening planned recipes directly on tap.

### 5. Smart Grocery List, Supermarket Aisle Route & Pantry Expiry Alerts
* **Pantry-Aware Ingredient Import & Swipe-to-Remove:** Pick and send only missing recipe ingredients (pantry staples are pre-deselected automatically) or import the entire weekly meal plan without duplicating unpurchased entries, and swipe items left or right to remove with instant Undo Snackbar recovery.
* **Supermarket Aisle Route Optimizer & Batch Text Exporter:** Group shopping items cleanly by supermarket aisle layout (`Produce -> Dairy -> Spices -> Grains -> General`) using `GroceryGroupingHelper.sortItemsByAisleRoute`, and export unpurchased items as checkbox text lists (`formatBatchGroceryShareText`).
* **Smart Intelligence Hub (26 Offline Engines):** Includes personal cooking speed calibration, household spice tolerance tuning, hidden prep bottleneck alerts, oven and burner conflict resolution, dense step splitting, substitution ripple hints, natural language pantry commands, OCR page layout segmentation, offline Cooking Mode voice Q and A, spoken dictation parsing, produce freshness cue checks, top 3 Cook Tonight picks, plan fatigue guard, shared batch prep finder, perishable finish chains, Atwater macro energy cross checks (`4C + 4P + 9F`), canonical Indian ingredient alias graph (`kothimbir`, `haldi`, `chhole`), macro gap fillers, monthly cooking insights digest, and recipe family clustering.
* **Pairings, Calorie Pacing, Grain Swaps & Restaurant Compare:** Suggests matching chutneys, raitas, papad, breads, and drinks (prioritizing saved vault recipes first), visualizes daily Breakfast/Lunch/Snacks/Dinner calorie share with a 4 segment pacing bar in Meal Planner, provides glycemic friendly grain and flour swaps, and tracks homemade versus restaurant calorie and cost savings per dish.
* **58 Everyday Indian Starter Recipes with Offline Photos:** Load curated vegetarian, egg, chicken, fish, prawn, mutton, beverage, chutney, raita, and festive sweet starter recipes from Settings with full nutrition metadata (`ifct_curated`), cookware tags, dietary tags, and bundled offline WebP photography.
* **Word-Boundary Pantry Matching, Expiry Presets & Auto-Replenishment:** Maintain kitchen pantry staples with one-tap expiry calculation presets (`PantryExpiryUtil`), auto-replenishment calculations for upcoming meal plans (`calculateLowPantryReplenishments`), and check off matching grocery items automatically.
* **Pantry Expiry Notifications & Dialog Undo:** Schedule daily reminders when pantry items expire within 3 days (`PantryExpiryNotifier`, `PantryExpiryReceiver`, `PantryExpiryBootReceiver`) and undo pantry item removals inside the manage dialog.

### 6. Themes, Portable ZIP Backup, Network Security & 6 Localized Languages
* **5 Spice Themes + Appearance Modes:** Choose between Kesar (Saffron Orange), Tulsi (Botanical Green), Mitti (Terracotta Brown), Masala (Spiced Crimson), and Haldi (Turmeric Yellow), paired with Light, Dark, or System Default modes in Settings.
* **Portable ZIP & Single Recipe JSON Export:** Export and import full backups as portable `.zip` archives or lightweight single recipe `.json` files (`BackupHelper.exportSingleRecipeToJson`), plus SQLite WAL maintenance (`AppDatabase.performDatabaseMaintenance`) and `network_security_config.xml` cleartext HTTPS protection. See the [backup and restore format specification](docs/backup_format.md).
* **Grouped Kitchen Tools, Hands Free Cooking & Smart Helpers:** Access grouped `Cooking and prep`, `Nutrition and wellness`, and `Share and export` tools (`KitchenToolsDialogHelper`) by long pressing the cooking mode button, including substitute lookup, pressure cooker whistle counter, tadka order guide, unit converter, balanced plate and dietary audit, portion intake calculator, hydration tracker, step appliance notes, shareable PNG recipe cards, Markdown YAML export, and mini cookbook PDF printing. Cooking Mode also supports hardware volume button step navigation and proximity wave advance.
* **Quick Entry, Smart Shopping & Weekly Planning:** `AddRecipeActivity` includes a quick unit chips bar (`cup`, `tbsp`, `tsp`, `katori`, `g`, `ml`, `pinch`) and near duplicate warnings before saving. `GroceryListActivity` supports multi shop splitting and bulk buy price comparison (`GroceryToolsDialogHelper`), `MealPlannerActivity` supports `.ics` calendar export, weekly nutrition summaries, one day shifting, and Undo after clearing the week (`MealPlannerToolsDialogHelper`), and `MainActivity` registers dynamic `Tonight Dinner` launcher shortcuts.
* **Smart Lab (28 Offline Features):** Parallel step scheduling, altitude and humidity adjustments, heat zone and doneness cues inside Cooking Mode, leftover cooling safety, cookware preheat guides, satiety and glycemic load estimates, sodium and hidden oil detection, household preference tweaks, outlier checks, and a multilingual kitchen glossary (`SmartLabDialogHelper`).
* **Localized Starter Recipes & 6 Localized Languages:** Load curated family starter recipes with duplicate protection directly from Settings in your active app language, with full **English**, **Hindi** (`values-hi`), **Marathi** (`values-mr`), **Gujarati** (`values-gu`), **Tamil** (`values-ta`), and **Bengali** (`values-bn`) UI & TTS support (`LanguageHelper`, `TtsLanguageHelper`), 583 JVM unit tests, 1139 strings and 25 plurals synced across all 6 locales, 47 pre-commit master audit scripts, Android 12+ SplashScreen API, Edge-to-Edge insets, and 24dp Material vector icons throughout.

---

## Project Structure

```
Annapurna/
├── app/
│   ├── schemas/com.example.annapurna.AppDatabase/   # Exported Room schemas (versions 5 through 15)
│   └── src/
│       ├── main/
│       │   ├── java/com/example/annapurna/
│       │   │   ├── AboutActivity.java              # App story, attribution & MIT license view
│       │   │   ├── AccessibilityUtils.java         # TalkBack announcements & focus helpers
│       │   │   ├── AdaptiveLayoutHelper.java       # Responsive two-pane window size class & fold helper
│       │   │   ├── AddRecipeActivity.java          # Create/edit recipes & multi-platform link UI
│       │   │   ├── AddRecipeImportHelper.java      # Web URL fetch, translation & metadata merge
│       │   │   ├── AnnapurnaApp.java               # App init, shortcuts & shared executor
│       │   │   ├── AppDatabase.java                # Room database v15 and migrations
│       │   │   ├── BackupHelper.java               # v3 portable ZIP (+photos/videos), JSON backup & pre-restore summary
│       │   │   ├── BackupReminderHelper.java       # Periodic backup reminder scheduler & state
│       │   │   ├── BackupReminderReceiver.java     # Notification receiver for backup reminders
│       │   │   ├── BaseActivity.java               # Dynamic Spice, language & appearance theming
│       │   │   ├── CookingTimerController.java     # Stopwatch, countdown & step-duration detector
│       │   │   ├── GlanceWidgetHelper.java         # Interactive home screen widget state helper
│       │   │   ├── GreetingUtils.java              # Time-of-day chef greeting helper
│       │   │   ├── GroceryDao.java / GroceryItemEntity.java / GroceryGroupingHelper.java
│       │   │   ├── GroceryListActivity.java        # Shopping list, swipe undo, pantry & expiry UI
│       │   │   ├── ImportHistoryStore.java / ImportQueueStore.java
│       │   │   ├── ImportTranslationUtil.java / MlKitMetadataTranslator.java
│       │   │   ├── LanguageHelper.java / TtsLanguageHelper.java  # EN/HI/MR/GU/TA/BN locale & TTS routing
│       │   │   ├── LinkParserUtil.java             # YouTube, Instagram, TikTok, Facebook, X & Pinterest URL parser
│       │   │   ├── LocalMediaStorageHelper.java    # Safe size-bounded private photo/video copier
│       │   │   ├── MacroNutritionalChartHelper.java # ComposeView macro pie chart angle calculator
│       │   │   ├── MainActivity.java               # Recipe vault, filters, search, sort & surprise
│       │   │   ├── MealPlanDao.java / MealPlanEntity.java / MealPlanFormatterUtil.java
│       │   │   ├── MealPlannerActivity.java        # 7-day planner, searchable picker, Copy Day & macros
│       │   │   ├── MediaStorageCleanupUtil.java    # Orphaned local photo/video cleanup
│       │   │   ├── OcrTextExtractorUtil.java       # On-device OCR scanned cookbook text extractor
│       │   │   ├── PantryDao.java / PantryItemEntity.java / PantryExpiryUtil.java
│       │   │   ├── PantryExpiryNotifier.java / PantryExpiryReceiver.java / PantryExpiryBootReceiver.java
│       │   │   ├── RecipeAdapter.java / RecipeDao.java / RecipeEntity.java
│       │   │   ├── RecipeDetailActivity.java / RecipeDetailHelper.java
│       │   │   ├── RecipeFilterHelper.java         # Search, category & label filtering helper
│       │   │   ├── RecipeLabelDao.java / RecipeLabelEntity.java / RecipeLabelCrossRef.java / RecipeLabelUtil.java
│       │   │   ├── RecipeMediaController.java      # ExoPlayer, WebView embeds & fullscreen controller
│       │   │   ├── RecipeRepository.java / RecipeViewModel.java
│       │   │   ├── RecipeScalerUtil.java           # Scaling, metric conversion, Markdown/HTML & pantry helpers
│       │   │   ├── RemoteThumbnailSaver.java       # Cached remote thumbnail downloader
│       │   │   ├── SampleRecipeSeeder.java         # Curated family starter recipes seeder
│       │   │   ├── SettingsActivity.java           # Appearance, themes, 6 languages, backup & updates
│       │   │   ├── ThemeHelper.java                # Preference keys & Spice theme resolution
│       │   │   ├── TimerAlertReceiver.java         # Background countdown notification alert receiver
│       │   │   ├── TodayMealWidgetProvider.java    # Spice-themed home screen widget
│       │   │   ├── UpdateChecker.java              # GitHub release update check & Asset selection
│       │   │   ├── WearCompanionStateHelper.java   # Smartwatch Wear OS companion state helper
│       │   │   └── WebRecipeParserUtil.java        # Schema.org JSON-LD & OpenGraph parser
│       │   └── res/
│       │       ├── drawable/                       # Material 24dp vectors & adaptive assets
│       │       ├── layout/                         # Screen, two-pane & widget XML layouts
│       │       ├── values/                         # English strings, plurals, colors & themes
│       │       ├── values-hi/                      # Hindi translations & plurals
│       │       ├── values-mr/                      # Marathi translations & plurals
│       │       ├── values-gu/                      # Gujarati translations & plurals
│       │       ├── values-ta/                      # Tamil translations & plurals
│       │       └── values-bn/                      # Bengali translations & plurals
│       ├── test/                                   # Local JVM & Robolectric unit tests (491 tests)
│       └── androidTest/                            # Instrumented Room, Backup, WebParser & Espresso UI tests
├── docs/                                           # Demo media, HD banners, theme palette & technical notes
├── .github/
│   ├── ISSUE_TEMPLATE/                             # Bug report & feature request forms
│   ├── pull_request_template.md                    # PR verification checklist
│   ├── CODEOWNERS & dependabot.yml
│   └── workflows/                                  # Android CI, PR quality, release, tag guard & CodeQL workflows
├── .gitattributes                                  # Consistent LF/CRLF line endings across OSes
├── CITATION.cff                                    # Citation metadata
├── CODE_OF_CONDUCT.md                              # Contributor Covenant code of conduct
├── CONTRIBUTING.md                                 # Contributor setup, CI checks & style guide
├── PRIVACY_POLICY.md                               # On-device privacy policy
├── SECURITY.md                                     # Vulnerability disclosure policy
├── TRADEMARKS.md                                   # Brand & trademark guidelines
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

# Run local JVM unit tests (491 tests)
./gradlew testDebugUnitTest

# Run Android Lint checks
./gradlew lintDebug

# Build debug & release APKs
./gradlew assembleDebug assembleRelease
```

New to the project? The step-by-step [Developer Setup Guide](docs/developer_setup.md) covers cloning, opening the project in Android Studio, running tests and lint, building a debug APK, and setting up an emulator.

To run the Fastlane lanes, see the [Fastlane Execution Guide](docs/fastlane_guide.md).

---

## Supporting & Sponsoring

Annapurna is 100% free and open-source forever. If you enjoy using the app for your family recipes and naturally wish to support ongoing maintenance, optional sponsorships starting from **$1** are welcome on [GitHub Sponsors](https://github.com/sponsors/ShashankS1011). Read [docs/sponsors.md](docs/sponsors.md) for details.

---

## Contributing

Contributions, translations, bug reports, and UI improvements are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request, and check open [`good first issue`](https://github.com/ShashankS1011/Annapurna/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22) tickets if you are looking for a great place to start.

---

## Dedication

Annapurna is a tribute to mothers everywhere—who, no matter what storms, exhaustion, or quiet worries they are carrying in their own lives, still step into the kitchen and cook something special for their loved ones every single time.

This project is deeply inspired by my own mother, whose care, resilience, and unforgettable home-cooked meals turned everyday moments into lifelong memories.

---

## Developer & Creator

Created and maintained by **Shashank Singh** ([GitHub Repository](https://github.com/ShashankS1011/Annapurna)).

---

## License & Brand Policy

- **Source Code:** Licensed under the [MIT License](./LICENSE).
- **Promotional Media:** The official Annapurna promotional video(s) (including files in `/promo`, `docs/annapurna-demo.mp4`, and on official release channels) are **Copyright © 2026 Shashank Singh and Vishaal S. All Rights Reserved.** They are excluded from the MIT License and may not be altered or reused to promote forks or unofficial builds. See [promo/LICENSE](./promo/LICENSE).
- **Name & Branding:** The **Annapurna** name and official branding are governed by our [Trademark & Brand Policy](./TRADEMARKS.md). You are free to fork and modify the code under MIT, but modified builds must not use the Annapurna name, logo, or promo materials in a way that implies endorsement or official status.
