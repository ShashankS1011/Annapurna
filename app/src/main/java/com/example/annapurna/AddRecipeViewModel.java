// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class AddRecipeViewModel extends AndroidViewModel {

    private final RecipeRepository repository;

    public AddRecipeViewModel(@NonNull Application application) {
        super(application);
        repository = new RecipeRepository(application);
    }

    public LiveData<RecipeEntity> getRecipeById(int recipeId) {
        return repository.getRecipeById(recipeId);
    }

    public LiveData<List<RecipeLabelEntity>> getAllLabels() {
        return repository.getAllLabels();
    }

    public LiveData<List<RecipeLabelEntity>> getLabelsForRecipe(int recipeId) {
        return repository.getLabelsForRecipe(recipeId);
    }

    public void createLabel(String name) {
        repository.createLabel(name);
    }

    public void insertWithLabels(RecipeEntity recipe, List<String> labelNames) {
        repository.insertWithLabels(recipe, labelNames);
    }

    public void updateWithLabels(RecipeEntity recipe, List<String> labelNames) {
        repository.updateWithLabels(recipe, labelNames);
    }

    public void checkDuplicateByImportUrl(String url, int excludeId, RecipeRepository.DuplicateRecipeCallback callback) {
        repository.findDuplicateRecipeByImportUrl(url, excludeId, callback);
    }
}
