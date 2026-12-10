package com.example.annapurna;

import android.app.Application;
import android.content.Intent;

import androidx.core.content.pm.ShortcutInfoCompat;
import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.graphics.drawable.IconCompat;

import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnnapurnaApp extends Application {

    public static final String ACTION_SHORTCUT_ADD_RECIPE = "com.example.annapurna.action.ADD_RECIPE";
    public static final String ACTION_SHORTCUT_GROCERY = "com.example.annapurna.action.GROCERY_LIST";

    private final ExecutorService diskIOExecutor = Executors.newFixedThreadPool(2);

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applySavedAppearance(this);
        publishAppShortcuts();
    }

    public ExecutorService getDiskIOExecutor() {
        return diskIOExecutor;
    }

    private void publishAppShortcuts() {
        Intent addRecipeIntent = new Intent(this, MainActivity.class)
                .setAction(ACTION_SHORTCUT_ADD_RECIPE);
        ShortcutInfoCompat addRecipeShortcut = new ShortcutInfoCompat.Builder(this, "add_recipe")
                .setShortLabel(getString(R.string.shortcut_add_recipe_short))
                .setLongLabel(getString(R.string.shortcut_add_recipe_long))
                .setIcon(IconCompat.createWithResource(this, android.R.drawable.ic_input_add))
                .setIntent(addRecipeIntent)
                .build();

        Intent groceryIntent = new Intent(this, MainActivity.class)
                .setAction(ACTION_SHORTCUT_GROCERY);
        ShortcutInfoCompat groceryShortcut = new ShortcutInfoCompat.Builder(this, "grocery_list")
                .setShortLabel(getString(R.string.shortcut_grocery_short))
                .setLongLabel(getString(R.string.shortcut_grocery_long))
                .setIcon(IconCompat.createWithResource(this, android.R.drawable.ic_menu_agenda))
                .setIntent(groceryIntent)
                .build();

        ShortcutManagerCompat.setDynamicShortcuts(this, Arrays.asList(addRecipeShortcut, groceryShortcut));
    }
}
