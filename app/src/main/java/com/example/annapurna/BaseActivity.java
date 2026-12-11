// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public abstract class BaseActivity extends AppCompatActivity {

    private String currentAppliedTheme;
    private int currentAppliedAppearance;

    protected void onBeforeCreate() {
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        onBeforeCreate();
        currentAppliedAppearance = ThemeHelper.getSavedAppearance(this);
        currentAppliedTheme = ThemeHelper.getSavedKitchenTheme(this);

        // Apply appearance and kitchen theme BEFORE view inflation
        ThemeHelper.applySavedAppearance(this);
        ThemeHelper.applyKitchenTheme(this);

        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        applyWindowInsetsToRoot();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyWindowInsetsToRoot();
    }

    @Override
    protected void onResume() {
        super.onResume();

        String activeTheme = ThemeHelper.getSavedKitchenTheme(this);
        int activeAppearance = ThemeHelper.getSavedAppearance(this);

        if (!activeTheme.equals(currentAppliedTheme) || activeAppearance != currentAppliedAppearance) {
            currentAppliedTheme = activeTheme;
            currentAppliedAppearance = activeAppearance;
            recreate();
        }
    }

    /**
     * Ensures content stays clear of system status and navigation bars on Android 15+ (edge-to-edge).
     */
    protected void applyWindowInsetsToRoot() {
        ViewGroup content = findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        View root = content.getChildAt(0);
        final int initialLeft = root.getPaddingLeft();
        final int initialTop = root.getPaddingTop();
        final int initialRight = root.getPaddingRight();
        final int initialBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(
                    initialLeft + bars.left,
                    initialTop + bars.top,
                    initialRight + bars.right,
                    initialBottom + bars.bottom
            );
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
