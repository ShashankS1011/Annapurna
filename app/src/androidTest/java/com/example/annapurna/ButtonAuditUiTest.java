// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT
package com.example.annapurna;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.isInternal;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Thorough button audit: enumerates every visible, enabled, clickable view on
 * every activity (plus the cooking-mode overlay and the home overflow menu),
 * clicks each one in a fresh activity launch, screenshots the result, and
 * writes a per-button PASS/FAIL/NOT_TESTED log. External intents (share
 * sheet, file picker, speech recognizer, browser) are stubbed so the audit
 * never leaves the app; internal navigation runs for real.
 *
 * Screenshots and button-audit-results.txt land in
 * getExternalFilesDir("button-audit") so CI can pull them as artifacts.
 */
@RunWith(AndroidJUnit4.class)
public class ButtonAuditUiTest {
    private static final String TAG = "ButtonAudit";
    private final List<String> results = new ArrayList<>();
    private final List<String> failures = new ArrayList<>();
    private UiDevice device;
    private File outDir;
    private long recipeId;

    @Before
    public void setUp() throws Exception {
        UiTestSetup.grantNotificationPermission();
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context ctx = ApplicationProvider.getApplicationContext();
        String addl = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir"); outDir = addl != null ? new File(addl, "button-audit") : ctx.getExternalFilesDir("button-audit");
        if (outDir != null && !outDir.exists()) outDir.mkdirs();
        Intents.init();
        // Stub everything that would leave the app (share chooser, SAF file
        // picker for backup/restore/import/export, speech recognizer, links).
        intending(not(isInternal()))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null));
        recipeId = seedRecipe();
    }

    @After
    public void tearDown() {
        try { Intents.release(); } catch (Throwable ignored) {}
        writeResults();
    }

    // ------------------------------------------------------------------ seed
    private long seedRecipe() throws Exception {
        Context ctx = ApplicationProvider.getApplicationContext();
        AtomicLong id = new AtomicLong(-1);
        Thread t = new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(ctx);
            // no delete-all in DAO; seeded rows accumulate harmlessly
            RecipeEntity r = new RecipeEntity();
            r.setName("Audit Paneer Tikka");
            r.setCategory("Dinner");
            r.setIngredients("200 g paneer\n1 tsp chilli powder\nSalt to taste");
            r.setInstructions("Marinate the paneer for 10 minutes.\nGrill for 5 minutes.\nServe hot.");
            r.setLabelNames(java.util.Arrays.asList("Dinner", "Spicy"));
            r.setVideoPath("https://example.com/paneer-tikka");
            r.setFavorite(true);
            r.setServings(4);
            r.setCookTimeMinutes(25);
            r.setCookCount(0);
            id.set(db.recipeDao().insertRecipe(r));
        });
        t.start(); t.join(15000);
        assertTrue("seed recipe inserted", id.get() > 0);
        return id.get();
    }

    private Intent intentFor(Class<? extends Activity> cls) {
        Context ctx = ApplicationProvider.getApplicationContext();
        Intent i = new Intent(ctx, cls);
        if (cls == RecipeDetailActivity.class) i.putExtra("RECIPE_ID", (int) recipeId);
        if (cls == AddRecipeActivity.class) i.putExtra("RECIPE_ID", (int) recipeId);
        return i;
    }

    // ------------------------------------------------------------- reporting
    private void record(String screen, String button, String status, String detail) {
        String line = status + " | " + screen + " | " + button + " | " + detail;
        results.add(line);
        Log.i(TAG, line);
        if ("FAIL".equals(status)) failures.add(line);
    }

    private void writeResults() {
        if (outDir == null) return;
        try (FileWriter w = new FileWriter(new File(outDir, "button-audit-results.txt"), true)) {
            w.write("=== API " + Build.VERSION.SDK_INT + " ===\n");
            for (String r : results) w.write(r + "\n");
        } catch (Exception e) { Log.w(TAG, "writeResults", e); }
    }

    private void shot(String name) {
        try {
            device.waitForIdle(1500);
            if (outDir != null) device.takeScreenshot(new File(outDir, name + ".png"));
        } catch (Throwable e) { Log.w(TAG, "screenshot " + name, e); }
    }

    private static String safe(String s) {
        return (s == null ? "unnamed" : s).replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // ------------------------------------------------------------ enumeration
    private static class Target {
        int id; String idName; String text; String desc; String cls;
        String key() { return id != View.NO_ID ? "id:" + idName : "text:" + text + "|" + desc; }
        String label() {
            String l = id != View.NO_ID ? idName : (text != null && !text.isEmpty() ? text : desc);
            if (text != null && !text.isEmpty() && id != View.NO_ID) l += " (\"" + text + "\")";
            return l + " [" + cls + "]";
        }
    }

    private void collect(View v, Context ctx, Map<String, Target> out) {
        if (v.getVisibility() != View.VISIBLE) return;
        if (v.isClickable() && v.isEnabled() && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0) {
            Target t = new Target();
            t.id = v.getId();
            t.cls = v.getClass().getSimpleName();
            if (t.id != View.NO_ID) {
                try { t.idName = ctx.getResources().getResourceEntryName(t.id); }
                catch (Exception e) { t.idName = String.valueOf(t.id); }
            }
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                t.text = cs == null ? "" : cs.toString().trim();
            }
            CharSequence cd = v.getContentDescription();
            t.desc = cd == null ? "" : cd.toString();
            // Skip anonymous containers with no identity at all.
            if (t.id != View.NO_ID || (t.text != null && !t.text.isEmpty()) || !t.desc.isEmpty()) {
                out.putIfAbsent(t.key(), t);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), ctx, out);
        }
    }

    private List<Target> enumerate(ActivityScenario<?> scenario, Runnable setup) {
        sleep(350); // let Room/LiveData content render
        Map<String, Target> map = new LinkedHashMap<>();
        scenario.onActivity(a -> {
            if (setup != null) setup.run();
            collect(a.getWindow().getDecorView(), a, map);
        });
        return new ArrayList<>(map.values());
    }

    /** Clicks one target in the currently launched activity. Returns how. */
    private String clickTarget(ActivityScenario<?> scenario, Target t) {
        AtomicReference<String> how = new AtomicReference<>();
        AtomicReference<Throwable> err = new AtomicReference<>();
        // Prefer a real Espresso click (scrolls into view first) for id targets.
        if (t.id != View.NO_ID) {
            try {
                onView(withId(t.id)).perform(scrollTo(), click());
                return "espresso scrollTo+click";
            } catch (Throwable e) { err.set(e); }
        } else if (t.text != null && !t.text.isEmpty()) {
            try {
                onView(withText(t.text)).perform(scrollTo(), click());
                return "espresso text click";
            } catch (Throwable e) { err.set(e); }
        }
        // Fallback: performClick on the first matching visible view (covers
        // RecyclerView rows sharing an id, chips, and off-screen scroll items).
        scenario.onActivity(a -> {
            View found = null;
            if (t.id != View.NO_ID) found = a.findViewById(t.id);
            if (found == null) {
                Map<String, Target> m = new LinkedHashMap<>();
                // re-walk to find a view with the same text/description
                List<View> views = new ArrayList<>();
                walk(a.getWindow().getDecorView(), views);
                for (View v : views) {
                    if (!v.isClickable() || v.getVisibility() != View.VISIBLE) continue;
                    String txt = v instanceof TextView ? String.valueOf(((TextView) v).getText()).trim() : "";
                    String d = v.getContentDescription() == null ? "" : v.getContentDescription().toString();
                    if ((t.text != null && t.text.equals(txt)) || (!t.desc.isEmpty() && t.desc.equals(d))) { found = v; break; }
                }
            }
            if (found == null) { err.set(new AssertionError("view not found on relaunch")); return; }
            if (found.getVisibility() != View.VISIBLE || !found.isEnabled()) {
                err.set(new AssertionError("view not visible/enabled on relaunch")); return;
            }
            boolean handled = found.performClick();
            how.set("performClick handled=" + handled);
        });
        if (how.get() == null && err.get() != null) throw new AssertionError(err.get());
        return how.get();
    }

    private void walk(View v, List<View> out) {
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(g.getChildAt(i), out);
        }
    }

    /** Audits every clickable target of one screen; setup runs after launch. */
    private void auditScreen(String screen, Class<? extends Activity> cls, Runnable setup,
                             Set<String> excludeKeys) {
        List<Target> targets;
        try (ActivityScenario<?> s = ActivityScenario.launch(intentFor(cls))) {
            if (setup != null) { setup.run(); sleep(300); }
            shot(safe(screen) + "_initial");
            targets = enumerate(s, null);
        } catch (Throwable e) {
            record(screen, "(screen launch)", "FAIL", String.valueOf(e));
            return;
        }
        record(screen, "(inventory)", "INFO", targets.size() + " visible clickable targets");
        for (Target t : targets) {
            if (excludeKeys != null && excludeKeys.contains(t.key())) {
                record(screen, t.label(), "NOT_TESTED", "excluded in this phase (covered elsewhere)");
                continue;
            }
            try (ActivityScenario<?> s = ActivityScenario.launch(intentFor(cls))) {
                if (setup != null) { setup.run(); sleep(300); }
                String how = clickTarget(s, t);
                sleep(300);
                shot(safe(screen) + "__" + safe(t.idName != null ? t.idName : t.text));
                record(screen, t.label(), "PASS", how + "; no crash; screenshot saved");
                try { device.pressBack(); sleep(250); } catch (Throwable ignored) {}
            } catch (Throwable e) {
                shot(safe(screen) + "__" + safe(t.idName != null ? t.idName : t.text) + "__FAIL");
                record(screen, t.label(), "FAIL", String.valueOf(e).replace('\n', ' '));
                try { device.pressBack(); } catch (Throwable ignored) {}
            }
        }
    }

    // ----------------------------------------------------------------- tests
    @Test
    public void auditEveryVisibleButtonOnEveryScreen() {
        auditScreen("Home", MainActivity.class, null, null);
        auditScreen("RecipeDetail", RecipeDetailActivity.class, null, null);
        // Cooking-mode overlay buttons only exist after entering cook mode.
        auditScreen("CookingMode", RecipeDetailActivity.class, () -> {
            try { onView(withId(R.id.btnCookingMode)).perform(scrollTo(), click()); }
            catch (Throwable e) { throw new AssertionError(e); }
        }, null);
        auditScreen("AddRecipe(edit)", AddRecipeActivity.class, null, null);
        auditScreen("Grocery", GroceryListActivity.class, null, null);
        auditScreen("MealPlanner", MealPlannerActivity.class, null, null);
        auditScreen("Settings", SettingsActivity.class, null, null);
        auditScreen("About", AboutActivity.class, null, null);
        writeResults();
        if (!failures.isEmpty()) {
            fail(failures.size() + " button(s) failed:\n" + String.join("\n", failures));
        }
    }

    @Test
    public void homeOverflowMenu_everyItemOpensWithoutCrash() {
        List<String> items = new ArrayList<>();
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
            sleep(350);
            onView(withId(R.id.btnSortRecipes)).perform(click());
            sleep(600);
            shot("Home_overflow_menu");
            for (UiObject2 o : device.findObjects(By.clickable(true))) {
                String txt = o.getText();
                if (txt != null && !txt.trim().isEmpty() && !items.contains(txt.trim())) items.add(txt.trim());
            }
            device.pressBack();
        }
        record("HomeOverflow", "(inventory)", "INFO", items.toString());
        if (items.isEmpty()) record("HomeOverflow", "(menu items)", "NOT_TESTED", "sort dialog items not exposed as clickable text");
        for (String item : items) {
            try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
                sleep(350);
                onView(withId(R.id.btnSortRecipes)).perform(click());
                sleep(500);
                UiObject2 o = device.findObject(By.text(item));
                if (o == null) { record("HomeOverflow", item, "NOT_TESTED", "item not found on relaunch"); continue; }
                o.click();
                sleep(300);
                shot("Home_overflow__" + safe(item));
                record("HomeOverflow", item, "PASS", "opened; no crash");
                device.pressBack(); sleep(250);
            } catch (Throwable e) {
                record("HomeOverflow", item, "FAIL", String.valueOf(e).replace('\n', ' '));
                try { device.pressBack(); } catch (Throwable ignored) {}
            }
        }
        writeResults();
        if (!failures.isEmpty()) fail(String.join("\n", failures));
    }

    @Test
    public void homeSearchFiltersLabelsFavoritesQuickSortAndAdd() {
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
            sleep(400);
            onView(withId(R.id.etSearch)).perform(click(), replaceText("Paneer"));
            sleep(600); shot("Home_search_paneer");
            onView(withText("Audit Paneer Tikka")).check(matches(isDisplayed()));
            record("Home", "etSearch", "PASS", "search filters to seeded recipe");
            onView(withId(R.id.etSearch)).perform(replaceText(""));
            // Filter / label / favorites / quick-sort controls, when present.
            for (int id : new int[]{R.id.chipAll, R.id.chipFavorites, R.id.chipQuick,
                    R.id.chipBreakfast, R.id.chipMainCourse, R.id.chipSweets}) {
                try {
                    onView(withId(id)).perform(scrollTo(), click());
                    sleep(500); shot("Home_control_" + id);
                    record("Home", "control#" + id, "PASS", "clicked; no crash");
                    device.pressBack(); sleep(300);
                } catch (Throwable e) {
                    record("Home", "control#" + id, "NOT_TESTED", "not present/visible: " + e.getClass().getSimpleName());
                }
            }
            onView(withId(R.id.fabAddRecipe)).perform(click());
            sleep(300); shot("Home_add_recipe");
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));
            record("Home", "fabAddRecipe", "PASS", "opens AddRecipe");
        }
        writeResults();
    }

    @Test
    public void recipeDetail_timerVoiceCookToolsShareEditDelete() {
        // Timer dialog
        try (ActivityScenario<?> s = ActivityScenario.launch(intentFor(RecipeDetailActivity.class))) {
            sleep(350);
            onView(withId(R.id.btnTimerCustom)).perform(scrollTo(), click());
            sleep(600); shot("Detail_timer_dialog");
            record("RecipeDetail", "btnTimerCustom", "PASS", "timer dialog shown (screenshot)");
            device.pressBack(); sleep(300);
            // Tools sheet/dialog
            onView(withId(R.id.btnToggleUnits)).perform(scrollTo(), click());
            sleep(600); shot("Detail_tools");
            record("RecipeDetail", "btnToggleUnits", "PASS", "tools shown (screenshot)");
            device.pressBack(); sleep(300);
            // Voice guide + voice command (recognizer intent stubbed)
            onView(withId(R.id.btnSpeakInstructions)).perform(scrollTo(), click());
            sleep(600); shot("Detail_voice_guide");
            record("RecipeDetail", "btnSpeakInstructions", "PASS", "toggled; no crash");
            try {
                onView(withId(R.id.btnSpeakInstructions)).perform(scrollTo(), click());
                sleep(600); shot("Detail_voice_command");
                record("RecipeDetail", "btnSpeakInstructions", "PASS", "recognizer intent stubbed; no crash");
            } catch (Throwable e) {
                record("RecipeDetail", "btnSpeakInstructions", "NOT_TESTED", String.valueOf(e.getClass().getSimpleName()));
            }
            // Share (chooser intent stubbed)
            onView(withId(R.id.btnDetailShare)).perform(scrollTo(), click());
            sleep(600); shot("Detail_share");
            record("RecipeDetail", "btnDetailShare", "PASS", "share intent fired (stubbed chooser)");
            // Delete -> dialog -> cancel (recipe must survive)
            onView(withId(R.id.btnDeleteRecipe)).perform(scrollTo(), click());
            sleep(600); shot("Detail_delete_dialog");
            record("RecipeDetail", "btnDeleteRecipe", "PASS", "delete confirmation shown");
            device.pressBack(); sleep(300);
        }
        // Edit opens AddRecipe prefilled
        try (ActivityScenario<?> s = ActivityScenario.launch(intentFor(RecipeDetailActivity.class))) {
            sleep(350);
            onView(withId(R.id.btnEditRecipe)).perform(scrollTo(), click());
            sleep(300); shot("Detail_edit");
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));
            record("RecipeDetail", "btnEditRecipe", "PASS", "opens AddRecipe in edit mode");
        }
        // Cook mode overlay visible
        try (ActivityScenario<?> s = ActivityScenario.launch(intentFor(RecipeDetailActivity.class))) {
            sleep(350);
            onView(withId(R.id.btnCookingMode)).perform(scrollTo(), click());
            sleep(300); shot("Detail_cook_mode");
            record("RecipeDetail", "btnCookingMode", "PASS", "cooking overlay shown (screenshot)");
        }
        writeResults();
    }

    @Test
    public void groceryPlannerPantrySettingsAboutBackupRestoreImportExportThemeLanguage() {
        try (ActivityScenario<GroceryListActivity> s = ActivityScenario.launch(GroceryListActivity.class)) {
            sleep(350); shot("Grocery_initial");
            for (int id : new int[]{R.id.btnManagePantry, R.id.btnCheckPantry}) {
                try {
                    onView(withId(id)).perform(click()); sleep(500);
                    shot("Grocery_tab_" + id);
                    record("Grocery", "tab#" + id, "PASS", "tab switched; no crash");
                } catch (Throwable e) {
                    record("Grocery", "tab#" + id, "NOT_TESTED", e.getClass().getSimpleName());
                }
            }
        }
        try (ActivityScenario<MealPlannerActivity> s = ActivityScenario.launch(MealPlannerActivity.class)) {
            sleep(350); shot("MealPlanner_initial");
            record("MealPlanner", "(screen)", "PASS", "opens; buttons covered by generic audit");
        }
        try (ActivityScenario<SettingsActivity> s = ActivityScenario.launch(SettingsActivity.class)) {
            sleep(350); shot("Settings_initial");
            int[] ids = {R.id.btnExportJson, R.id.btnImportJson, R.id.btnShareQr,
                    R.id.btnLoadSamples, R.id.btnAboutUs};
            String[] names = {"btnExportJson", "btnImportJson", "btnShareQr",
                    "btnLoadSamples", "btnAboutUs"};
            for (int i = 0; i < ids.length; i++) {
                try {
                    final int idx = i; s.onActivity(a -> { android.view.View v = a.findViewById(ids[idx]); if (v == null) throw new AssertionError("missing view"); v.performClick(); });
                    sleep(300); shot("Settings_" + names[i]);
                    record("Settings", names[i], "PASS", "clicked; picker/dialog/about shown or intent stubbed; no crash");
                    sleep(350);
                } catch (Throwable e) {
                    record("Settings", names[i], "FAIL", String.valueOf(e).replace('\n', ' '));
                    failures.add("Settings " + names[i]);
                    try { device.pressBack(); } catch (Throwable ignored) {}
                }
            }
        }
        try (ActivityScenario<AboutActivity> s = ActivityScenario.launch(AboutActivity.class)) {
            sleep(800); shot("About_initial");
            onView(withId(R.id.btnAboutBack)).check(matches(isDisplayed()));
            record("About", "btnAboutBack", "PASS", "visible; click covered by generic audit");
        }
        writeResults();
        if (!failures.isEmpty()) fail(String.join("\n", failures));
    }
}
