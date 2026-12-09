# Annapurna - Culinary Heritage & Recipe Vault

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)

Annapurna is a native Android application engineered to function as a digital recipe repository, weekly meal planner, pantry manager, and active kitchen assistant. The application provides an offline-first space to preserve family recipes, schedule daily meals, and generate automated grocery shopping lists.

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

* **Weekly Meal Planner & Macro Analytics:** Plan breakfast, lunch, snacks, and dinner across all 7 days of the week (Monday through Sunday) with daily nutrition macro breakdown calculations (Calories, Protein, Carbs, Fats) and one-tap plan export.
* **Automated Grocery Shopping List & Pantry Cross-Check:** Extract ingredients directly from saved recipes or weekly meal plans into a persistent Room database. Cross-check against your kitchen pantry inventory to automatically fulfill items you already own.
* **Text-to-Speech Cooking Assistant:** Read step-by-step cooking instructions aloud with built-in voice playback controls for hands-free cooking in the kitchen.
* **Today's Meals Home Screen App Widget:** Interactive launcher widget displaying daily scheduled meals (Breakfast, Lunch, Snacks, Dinner) directly on the Android home screen.
* **Smart Web Recipe Importer:** Import recipe metadata and titles directly from web recipe links into your kitchen vault.
* **Permanent Recipe Vault:** Store family recipes, ingredient measurements, secret cooking tips, prep times, and chef attributions in an offline-first local Room SQLite database.
* **Smart Video Integration & Timestamp Resume:** Embed local videos, YouTube tutorials, or Instagram reels directly into recipes. The player preserves playback position automatically.
* **Active Kitchen Assistance Mode:** Prevents screen sleep timeouts while viewing cooking instructions to assist hands-free cooking.
* **Authentic Spice Theme Palettes:** Customize the interface with Material Design 3 themes inspired by spices: Kesar (Saffron), Tulsi (Green), Mitti (Terracotta), Masala (Crimson), and Haldi (Turmeric).
* **Real-Time Search & Duration Filtering:** Instant search with dedicated filters including Quick Meals under 30 minutes.

---

## Architectural & Technical Specifications

* **Language & SDK:** 100% Java, Android SDK (Min SDK 24, Target SDK 37).
* **Architecture:** Model-View-ViewModel (MVVM) pattern enforcing separation of concerns and reactive LiveData state management.
* **Database Engine:** Room Persistence Library (v5) with compile-time SQL query validation and asynchronous DAO interfaces.
* **Media Engine:** Jetpack Media3 ExoPlayer integration with WebView video fallback.
* **UI Framework:** Material Components (MD3) with dynamic day and night dark mode support.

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

This project is open-source software licensed under the MIT License. See the LICENSE file for details.
