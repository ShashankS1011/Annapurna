package com.example.annapurna;

import android.app.Application;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnnapurnaApp extends Application {

    private final ExecutorService diskIOExecutor = Executors.newFixedThreadPool(2);

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applySavedAppearance(this);
    }

    public ExecutorService getDiskIOExecutor() {
        return diskIOExecutor;
    }
}
