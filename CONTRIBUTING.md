# Contributing to Annapurna

Thank you for your interest in improving Annapurna. Contributions of bug fixes, new features, translations, UI polish, and tests are welcome.

---

## Development Setup

### Prerequisites
- Android Studio (Koala / Ladybug or newer)
- JDK 17+ (the project compiles Java 11 bytecode via Gradle)
- Android SDK Platform 37 (`compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`)

### Build and Test Locally
```bash
git clone https://github.com/ShashankS1011/Annapurna.git
cd Annapurna

# Run local JVM unit tests
./gradlew testDebugUnitTest

# Run Android Lint checks (must pass with 0 errors and 0 warnings)
./gradlew lintDebug

# Build debug APK
./gradlew assembleDebug
```

---

## Pull Request Guidelines

1. **Pick or Open an Issue:** Check existing [open issues](https://github.com/ShashankS1011/Annapurna/issues) (especially those labeled `good first issue` or `help wanted`) or open a new issue before starting large changes.
2. **Create a Focused Branch:** Keep pull requests focused on a single feature or fix.
3. **Architecture & Code Style:**
   - Follow the existing Java 11 + MVVM architecture (`RecipeViewModel`, `RecipeRepository`, `AppDatabase`, `BaseActivity`).
   - Avoid blocking the main UI thread; use `((AnnapurnaApp) getApplication()).getDiskIOExecutor()` for Room/file operations.
   - Avoid polynomial regular expressions (`java/polynomial-redos`) on untrusted input such as HTML or URLs.
4. **Localization Parity:**
   - Never hardcode user-visible strings in Java or XML layouts.
   - Add every new string resource to both `app/src/main/res/values/strings.xml` and `app/src/main/res/values-hi/strings.xml` so Hindi localization and Lint remain 100% clean.
5. **Icons & Assets:**
   - Use 24dp Material vector drawables in `app/src/main/res/drawable/` rather than legacy `@android:drawable/` bitmaps.
   - Keep UI strings, documentation, and layouts free of emojis.
6. **Database Migrations:**
   - If modifying a Room `@Entity`, increment `AppDatabase` version, write a deterministic `Migration`, and verify exported schema JSON files under `app/schemas/`.
7. **Verification:**
   - Confirm `./gradlew testDebugUnitTest lintDebug assembleDebug` passes cleanly before opening a PR.
