package com.example.annapurna;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
public class ThemeHelperTest {

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();

        context.getSharedPreferences(
                ThemeHelper.PREF_NAME, Context.MODE_PRIVATE
        ).edit().clear().commit();

        context.getSharedPreferences(
                "annapurna_settings", Context.MODE_PRIVATE
        ).edit().clear().commit();

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );
    }

    @After
    public void tearDown() {
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );
    }

    @Test
    public void getSavedAppearance_defaultsToSystem() {
        assertEquals(
                ThemeHelper.APPEARANCE_SYSTEM,
                ThemeHelper.getSavedAppearance(context)
        );
    }

    @Test
    public void applySavedAppearance_mapsLightModeCorrectly() {
        ThemeHelper.saveAppearance(context, ThemeHelper.APPEARANCE_LIGHT);

        assertEquals(
                AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.getDefaultNightMode()
        );
    }

    @Test
    public void applySavedAppearance_mapsDarkModeCorrectly() {
        ThemeHelper.saveAppearance(context, ThemeHelper.APPEARANCE_DARK);

        assertEquals(
                AppCompatDelegate.MODE_NIGHT_YES,
                AppCompatDelegate.getDefaultNightMode()
        );
    }

    @Test
    public void applySavedAppearance_mapsSystemModeCorrectly() {
        ThemeHelper.saveAppearance(context, ThemeHelper.APPEARANCE_SYSTEM);

        assertEquals(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
                AppCompatDelegate.getDefaultNightMode()
        );
    }

    @Test
    public void applySavedAppearance_unknownValueFallsBackToSystem() {
        ThemeHelper.getPrefs(context).edit()
                .putInt(ThemeHelper.KEY_APPEARANCE, 99)
                .commit();

        ThemeHelper.applySavedAppearance(context);

        assertEquals(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
                AppCompatDelegate.getDefaultNightMode()
        );
    }

    @Test
    public void getSavedAppearance_migratesLegacyPreference() {
        context.getSharedPreferences(
                "annapurna_settings", Context.MODE_PRIVATE
        ).edit()
                .putInt(ThemeHelper.KEY_APPEARANCE, ThemeHelper.APPEARANCE_DARK)
                .commit();

        assertEquals(
                ThemeHelper.APPEARANCE_DARK,
                ThemeHelper.getSavedAppearance(context)
        );

        assertEquals(
                ThemeHelper.APPEARANCE_DARK,
                ThemeHelper.getPrefs(context).getInt(
                        ThemeHelper.KEY_APPEARANCE, -1
                )
        );
    }

    @Test
    public void getSavedKitchenTheme_defaultsToKesar() {
        assertEquals(
                ThemeHelper.THEME_KESAR,
                ThemeHelper.getSavedKitchenTheme(context)
        );
    }

    @Test
    public void applyKitchenTheme_mapsAllThemesCorrectly() {
        assertKitchenTheme(
                ThemeHelper.THEME_KESAR,
                R.style.Theme_Annapurna_Kesar
        );

        assertKitchenTheme(
                ThemeHelper.THEME_TULSI,
                R.style.Theme_Annapurna_Tulsi
        );

        assertKitchenTheme(
                ThemeHelper.THEME_MITTI,
                R.style.Theme_Annapurna_Mitti
        );

        assertKitchenTheme(
                ThemeHelper.THEME_MASALA,
                R.style.Theme_Annapurna_Masala
        );

        assertKitchenTheme(
                ThemeHelper.THEME_HALDI,
                R.style.Theme_Annapurna_Haldi
        );
    }

    @Test
    public void applyKitchenTheme_unknownThemeFallsBackToKesar() {
        assertKitchenTheme(
                "UnknownTheme",
                R.style.Theme_Annapurna_Kesar
        );
    }

    private void assertKitchenTheme(String themeName, int expectedStyle) {
        ThemeHelper.saveKitchenTheme(context, themeName);

        RecordingActivity activity =
                Robolectric.buildActivity(RecordingActivity.class)
                        .setup()
                        .get();

        ThemeHelper.applyKitchenTheme(activity);

        assertEquals(expectedStyle, activity.appliedTheme);
    }

    public static class RecordingActivity extends Activity {

        int appliedTheme;

        @Override
        public void setTheme(int resid) {
            appliedTheme = resid;
        }
    }
}