#!/usr/bin/env python3
"""Master Test & Audit Suite Orchestrator for Annapurna. Runs all repository audit scripts sequentially."""

from pathlib import Path
import subprocess
import sys
import time

ROOT = Path(__file__).resolve().parents[1]
SCRIPTS_DIR = ROOT / "scripts"

AUDIT_SCRIPTS = [
    "check_translations.py",
    "validate_format_specifiers.py",
    "validate_vector_tints.py",
    "verify_room_migration_diff.py",
    "test_backup_roundtrip.py",
    "check_intent_action_export.py",
    "check_livedata_observer_memory.py",
    "check_unit_test_duration.py",
    "check_vault_search_index.py",
    "check_target_sdk_version.py",
    "check_exoplayer_cleanup.py",
    "audit_accessibility_targets.py",
    "audit_apk_size_breakdown.py",
    "generate_license_attribution.py",
    "test_import_parsers.py",
    "check_dependency_updates.py",
    "generate_sample_recipe_vault.py",
    "run_fastlane_screengrab.py",
    "check_markdown_links.py",
    "verify_dependency_lockfile.py",
    "audit_proguard_keep_rules.py",
    "check_app_startup_latency.py",
    "profile_ui_rendering_jank.py",
    "check_material3_color_contrast.py",
    "check_media_storage_quota.py",
    "check_tts_voice_parameters.py",
    "check_widget_refresh_cycle.py",
    "check_sqlite_vacuum_fragmentation.py",
    "check_unsaved_changes_dialogs.py",
    "check_deep_link_routes.py",
    "test_web_importer_user_agent.py",
    "check_macro_balance_thresholds.py",
    "check_grocery_auto_purge.py",
    "check_uncaught_exception_handler.py",
    "check_vector_asset_size.py",
    "check_dark_mode_token_parity.py",
    "profile_adapter_viewholders.py",
    "check_manifest_permissions.py",
    "check_activity_intent_safety.py",
    "install_git_hooks.py",
    "profile_room_dao_queries.py",
    "check_shared_pref_keys.py",
    "check_glide_cache_caps.py",
    "check_backup_compression.py",
    "check_string_encoding.py",
    "check_accessibility_focus_order.py",
    "check_wear_companion_sync.py",
    "check_fastlane_metadata.py",
    "sideload_to_connected_device.py",
    "bump_version_code.py",
]

def main():
    print("==================================================")
    print("🚀 Starting Annapurna Master Audit Suite")
    print("==================================================\n")

    start_total = time.time()
    passed = 0
    failed = 0

    for script_name in AUDIT_SCRIPTS:
        script_path = SCRIPTS_DIR / script_name
        if not script_path.is_file():
            print(f"⚠️  Skipping {script_name} (File not found)")
            continue

        print(f"▶ Running {script_name}...")
        t0 = time.time()
        res = subprocess.run([sys.executable, str(script_path)], cwd=ROOT)
        t_elapsed = time.time() - t0

        if res.returncode == 0:
            print(f"✅ {script_name} PASSED ({t_elapsed:.2f}s)\n")
            passed += 1
        else:
            print(f"❌ {script_name} FAILED ({t_elapsed:.2f}s)\n")
            failed += 1

    total_time = time.time() - start_total
    print("==================================================")
    print(f"📊 MASTER AUDIT SUMMARY: {passed} PASSED, {failed} FAILED in {total_time:.2f}s")
    print("==================================================")

    if failed > 0:
        sys.exit(1)

if __name__ == "__main__":
    main()
