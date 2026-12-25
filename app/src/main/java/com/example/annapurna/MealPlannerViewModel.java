// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealPlannerViewModel extends AndroidViewModel {

    private final MealPlanDao mealPlanDao;
    private final ExecutorService executor;

    public MealPlannerViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        mealPlanDao = database.mealPlanDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<MealPlanEntity>> getAllMealPlans() {
        return mealPlanDao.getAllMealPlans();
    }

    public void setMealPlan(String dayOfWeek, String mealType, int recipeId, String recipeTitle) {
        executor.execute(() -> {
            MealPlanEntity plan = new MealPlanEntity(dayOfWeek, mealType, recipeId, recipeTitle);
            mealPlanDao.insertOrUpdateMealPlan(plan);
        });
    }

    public void removeMealPlan(String dayOfWeek, String mealType) {
        executor.execute(() -> mealPlanDao.deleteMealPlan(dayOfWeek, mealType));
    }

    public void clearEntireWeek() {
        executor.execute(mealPlanDao::clearAllMealPlans);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
