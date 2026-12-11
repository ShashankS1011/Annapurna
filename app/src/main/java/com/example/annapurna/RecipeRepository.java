// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Application;
import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecipeRepository {

    private final Context appContext;
    private final RecipeDao recipeDao;
    private final MealPlanDao mealPlanDao;
    private final LiveData<List<RecipeEntity>> allRecipes;
    private final ExecutorService executorService;

    public RecipeRepository(Application application) {
        this.appContext = application.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(application);
        recipeDao = db.recipeDao();
        mealPlanDao = db.mealPlanDao();
        allRecipes = recipeDao.getAllRecipes();
        executorService = application instanceof AnnapurnaApp
                ? ((AnnapurnaApp) application).getDiskIOExecutor()
                : Executors.newSingleThreadExecutor();
    }

    public LiveData<List<RecipeEntity>> getAllRecipes() {
        return allRecipes;
    }

    public LiveData<RecipeEntity> getRecipeById(int id) {
        return recipeDao.getRecipeById(id);
    }

    public LiveData<List<String>> getUniqueChefs() {
        return recipeDao.getUniqueChefs();
    }

    public void insert(RecipeEntity recipe) {
        executorService.execute(() -> recipeDao.insertRecipe(recipe));
    }

    public void update(RecipeEntity recipe) {
        executorService.execute(() -> {
            recipeDao.updateRecipe(recipe);
            mealPlanDao.updateRecipeNameForMealPlans(recipe.getId(), recipe.getName());
            TodayMealWidgetProvider.sendRefreshBroadcast(appContext);
        });
    }

    public void delete(RecipeEntity recipe) {
        executorService.execute(() -> {
            mealPlanDao.deleteMealPlansByRecipeId(recipe.getId());
            recipeDao.deleteRecipe(recipe);
            TodayMealWidgetProvider.sendRefreshBroadcast(appContext);
        });
    }

    public void updateFavoriteStatus(int id, boolean isFavorite) {
        executorService.execute(() -> recipeDao.updateFavoriteStatus(id, isFavorite));
    }
}
