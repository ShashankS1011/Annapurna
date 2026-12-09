# Annapurna - Culinary Heritage & Recipe Vault

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)

Annapurna is an enterprise-grade native Android application engineered to function as a permanent digital recipe vault, 7-day weekly meal planner, smart grocery manager, and active cooking assistant. Built with Java, Room Persistence Library, MVVM architecture, and Jetpack Media3, the application provides a privacy-first, offline-ready space to safeguard generational family recipes.

---

## Download

[![Download APK](https://img.shields.io/badge/Download_APK-v2.1.0-2EA44F?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ShashankS1011/Annapurna/releases/latest)

---

## Application Architecture

```mermaid
graph TD
    subgraph UI ["1. User Experience Layer (Android App Screens)"]
        A["Recipe Vault & Search Screen"]
        B["Weekly Meal Planner (7-Day Schedule)"]
        C["Smart Grocery Shopping List"]
        D["Today's Meals Home Screen App Widget"]
    end

    subgraph Logic ["2. App Logic Layer (MVVM & Data Engine)"]
        E["Recipe Management ViewModel"]
        F["Weekly Meal Planner & Macro Controller"]
        G["Grocery List & Pantry Cross-Checker"]
        H["Text-to-Speech Cooking Assistant"]
    end

    subgraph Storage ["3. Local Storage Layer (Offline-First)"]
        I[("Room SQLite Database v5")]
        J["Recipes, Meal Schedules, Groceries & Pantry"]
    end

    subgraph Media ["4. Cooking Assistant & External Layer"]
        K["Jetpack Media3 ExoPlayer Engine"]
        L["YouTube & Instagram Video Integration"]
        M["Web Recipe Importer & URL Scraper"]
    end

    UI --> Logic
    Logic --> Storage
    Logic --> Media
```

---

## Key Product Features

### 1. Weekly Meal Planner & Macro Analytics
* **7-Day Planning Schedule:** Organize breakfast, lunch, snacks, and dinner across all 7 days of the week (Monday through Sunday) with interactive recipe selection dialogs.
* **Daily Macro Summaries:** Calculate live daily totals for Calories (kcal), Protein (g), Carbs (g), and Fats (g) for all scheduled meals.
* **One-Tap Schedule Sharing:** Format and share your entire 7-day meal plan via messaging apps or email.

### 2. Automated Grocery Shopping List & Pantry Integration
* **Automatic Ingredient Extraction:** Pull ingredient checklists directly from individual recipes or entire 7-day meal schedules.
* **Pantry Cross-Checking:** Match shopping items against your local kitchen pantry inventory to auto-check ingredients you already own.
* **Purchase Tracking & Management:** Interactive tick-off checkboxes with visual strikethroughs, completion progress bars, quick manual item addition, and clear actions.

### 3. Active Kitchen Assistant & Hands-Free Tools
* **Text-to-Speech Step Reader:** Built-in Android TextToSpeech engine reads step-by-step cooking instructions aloud with voice playback controls.
* **Active Cooking Screen Mode:** Automatically prevents screen sleep timeouts during cooking to maintain visibility without touching the device.
* **Built-in Cooking Timer:** Embedded digital stopwatch for precision timing of boiling, roasting, and simmering steps.

### 4. Smart Video Integration & Web Recipe Importer
* **Multi-Source Video Engine:** Supports local gallery videos, YouTube tutorials, and Instagram reels directly inside recipe detail views.
* **Playback Position Memory:** Automatically saves and resumes your exact video timestamp when reopening recipes.
* **Web URL Importer:** Fetch and pre-fill recipe titles and metadata directly from web recipe links.

### 5. Custom Spice Theme Palettes
* **5 Authentic Spice Themes:** Customize your interface with Material Design 3 themes inspired by Indian spices: Kesar (Saffron), Tulsi (Green), Mitti (Terracotta), Masala (Crimson), and Haldi (Turmeric).
* **Dark & Light Mode Support:** Dynamic appearance mode toggling across Light, Dark, and System Default options.

### 6. Today's Meals Home Screen App Widget
* **Launcher Widget:** Launcher AppWidget showing today's scheduled breakfast, lunch, snacks, and dinner directly on the Android home screen.

---

## Architectural & Technical Specifications

| Component | Specification / Library |
| :--- | :--- |
| **Language & SDK** | 100% Java, Android SDK (Min SDK 24, Target SDK 37) |
| **Architecture** | Model-View-ViewModel (MVVM) with LiveData reactive state |
| **Database Engine** | Room Persistence Library (Schema v5) with compile-time SQL validation |
| **Media Player** | Jetpack Media3 ExoPlayer with hardware-accelerated video rendering |
| **Networking** | Retrofit 2, OkHttp 4, Gson for API parsing and web extraction |
| **Image Loading** | Glide 5 for image and video thumbnail rendering |
| **UI Components** | Material Components 3 (MD3) with custom attribute-driven styling |

---

## Project Structure Overview

```
Annapurna/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/annapurna/
│   │   │   │   ├── AppDatabase.java            # Room Database Configuration (v5)
│   │   │   │   ├── RecipeEntity.java           # Recipe Data Model
│   │   │   │   ├── MealPlanEntity.java         # 7-Day Meal Plan Data Model
│   │   │   │   ├── GroceryItemEntity.java      # Shopping List Data Model
│   │   │   │   ├── PantryItemEntity.java       # Pantry Inventory Model
│   │   │   │   ├── MainActivity.java           # Main Dashboard & Recipe Vault
│   │   │   │   ├── RecipeDetailActivity.java   # Recipe Details & TTS Reader
│   │   │   │   ├── MealPlannerActivity.java    # 7-Day Weekly Meal Planner
│   │   │   │   ├── GroceryListActivity.java    # Grocery Shopping List
│   │   │   │   └── TodayMealWidgetProvider.java# Android Home Screen Launcher Widget
│   │   │   └── res/                            # Layouts, Themes & Vector Assets
│   └── build.gradle.kts                        # Module Gradle Configuration
├── .github/workflows/                          # GitHub CI/CD & CodeQL Pipelines
└── README.md                                   # Documentation
```

---

## Getting Started & Build Instructions

### Prerequisites
* Android Studio (Jellyfish / Koala or newer)
* JDK 17
* Android SDK (API 37)

### Clone & Build
```bash
# Clone the repository
git clone https://github.com/ShashankS1011/Annapurna.git

# Navigate to project root
cd Annapurna

# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest
```

---

## License

This project is open-source software licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
