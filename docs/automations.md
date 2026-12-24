# Annapurna Automation Tools Reference

This document summarizes all automated auditing, quality verification, and release automation scripts built into the Annapurna repository.

---

## 1. CI/CD & Release Automation Tools

| Script / Workflow | Description |
| :--- | :--- |
| `scripts/generate_release_notes.py` | Parses git commit logs between tags, groups changes by type (`Features`, `Fixes`, `Localization`, `Docs`), and generates `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`. |
| `scripts/build_and_checksum_release_apks.py` | Compiles release APKs, calculates SHA-256 digests, and generates `SHA256SUMS.txt`. |
| `scripts/publish_play_store_track.py` | Deploys release app bundle (`.aab`) to Play Store internal testing tracks using Fastlane supply. |
| `.github/workflows/pages.yml` | Automatically deploys a single-page HTML landing site (`docs/index.html`) with direct download buttons and scannable QR code on tag release. |

---

## 2. Code Quality, Security & Architecture Automation Tools

| Script | Description |
| :--- | :--- |
| `scripts/validate_vector_tints.py` | Audits all 24dp Material vector drawables to ensure valid theme attributes (`?attr/...`) and vector XML tags. |
| `scripts/validate_format_specifiers.py` | Audits format specifiers (`%1$s`, `%2$d`) across all 6 translation files (`values`, `values-hi`, `values-mr`, `values-gu`, `values-ta`, `values-bn`) for 100% argument parity. |
| `scripts/verify_room_migration_diff.py` | Compares Room database version in `AppDatabase.java` with exported schema JSON files (`9.json`) to verify schema continuity. |
| `scripts/test_backup_roundtrip.py` | Audits `BackupHelper` ZIP/JSON structure, portable versioning, and Zip-Slip path security validation. |
| `scripts/audit_accessibility_targets.py` | Audits layout XMLs for WCAG 48dp touch targets, TalkBack announcements (`AccessibilityUtils`), and content descriptions. |
| `scripts/audit_apk_size_breakdown.py` | Analyzes release APK sizes and enforces a 40 MB size ceiling for per-ABI split APKs. |
| `scripts/check_livedata_observer_memory.py` | Audits activities for LiveData observer lifecycle binding and BroadcastReceiver unregistration. |
| `scripts/check_intent_action_export.py` | Audits `AndroidManifest.xml` components for explicit `android:exported` flags and intent redirection safety. |
| `scripts/check_unit_test_duration.py` | Audits JVM unit test methods and profiles execution time. |
| `scripts/check_vault_search_index.py` | Verifies SQL LIKE search query indexing on recipe titles, chefs, ingredients, and custom labels. |
| `scripts/check_target_sdk_version.py` | Audits `compileSdk = 37`, `targetSdk = 37`, and `minSdk = 24` configuration. |
| `scripts/check_exoplayer_cleanup.py` | Audits `RecipeMediaController.java` for Jetpack Media3 ExoPlayer lifecycle release cleanup. |
| `scripts/check_translations.py` | Audits string resource key parity across all 6 supported locales. |
| `scripts/generate_hd_banners.py` | Renders 2x HD showcase banners and spice themes palette graphics. |
| `scripts/generate_download_qr.py` | Generates a high-res scannable QR code PNG for direct release APK download. |
