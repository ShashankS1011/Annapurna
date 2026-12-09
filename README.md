# Annapurna - Culinary Heritage & Recipe Vault

[![Android CI](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/android.yml)
[![CodeQL](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml/badge.svg)](https://github.com/ShashankS1011/Annapurna/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform: Android 7.0+](https://img.shields.io/badge/Platform-Android%207.0%2B-blue?logo=android)](https://www.android.com)

Annapurna is a native Android application engineered to function as a digital recipe repository, weekly meal planner, and active kitchen assistant. The application provides an offline-first space to preserve family recipes, schedule daily meals, and generate automated grocery shopping lists.

---

## Download

[![Download APK](https://img.shields.io/badge/Download_APK-v2.0.0-2EA44F?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ShashankS1011/Annapurna/releases/latest)

---

## Application Architecture

```mermaid
graph TD
    subgraph UI ["1. User Experience Layer (Android App Screens)"]
        A["Recipe Vault & Search Screen"]
        B["Weekly Meal Planner (7-Day Schedule)"]
        C["Smart Grocery Shopping List"]
    end

    subgraph Logic ["2. App Logic Layer (MVVM & Data Engine)"]
        D["Recipe Management ViewModel"]
        E["Weekly Meal Planner Controller"]
        F["Grocery List Auto-Aggregator"]
    end

    subgraph Storage ["3. Local Storage Layer (Offline-First)"]
        G[("Room SQLite Database")]
        H["Saved Recipes, Meal Schedules & Groceries"]
    end

    subgraph Media ["4. Cooking Assistant & Media Layer"]
        I["Jetpack Media3 ExoPlayer Engine"]
        J["YouTube & Instagram Video Integration"]
        K["Active Kitchen Screen-Keep-Awake"]
    end

    UI --> Logic
    Logic --> Storage
    Logic --> Media
```

---

## Key Product Features

* **Weekly Meal Planner:** Plan breakfast, lunch, snacks, and dinner across all 7 days of the week (Monday through Sunday) with interactive recipe assignment dialogs.
* **Automated Grocery Shopping List:** Extract ingredients directly from saved recipes or weekly meal plans into a persistent Room database. Check off items as they are purchased, add custom items manually, or clear completed items.
* **Permanent Recipe Vault:** Store family recipes, ingredient measurements, secret cooking tips, and chef attributions in an offline-first local Room SQLite database.
* **Smart Video Integration & Timestamp Resume:** Embed local videos, YouTube tutorials, or Instagram reels directly into recipes. The player preserves playback position automatically.
* **Active Kitchen Assistance Mode:** Prevents screen sleep timeouts while viewing cooking instructions to assist hands-free cooking.
* **Authentic Spice Theme Palettes:** Customize the interface with Material Design 3 themes inspired by spices: Kesar (Saffron), Tulsi (Green), Mitti (Terracotta), Masala (Crimson), and Haldi (Turmeric).
* **Real-Time Search & Category Filtering:** Instant multi-field recipe search across names, chefs, and categories.

---

## Architectural & Technical Specifications

* **Language & SDK:** 100% Java, Android SDK (Min SDK 24, Target SDK 37).
* **Architecture:** Model-View-ViewModel (MVVM) pattern enforcing separation of concerns and reactive LiveData state management.
* **Database Engine:** Room Persistence Library with compile-time SQL query validation and asynchronous DAO interfaces.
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
