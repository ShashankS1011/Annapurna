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

public class GroceryListViewModel extends AndroidViewModel {

    private final GroceryDao groceryDao;
    private final PantryDao pantryDao;
    private final ExecutorService executor;

    public GroceryListViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        groceryDao = database.groceryDao();
        pantryDao = database.pantryDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<GroceryItemEntity>> getAllGroceryItems() {
        return groceryDao.getAllGroceryItems();
    }

    public LiveData<List<PantryItemEntity>> getAllPantryItems() {
        return pantryDao.getAllPantryItems();
    }

    public void insertGroceryItem(String name, String source) {
        executor.execute(() -> {
            GroceryItemEntity item = new GroceryItemEntity(name, source);
            groceryDao.insertGroceryItem(item);
        });
    }

    public void togglePurchased(GroceryItemEntity item) {
        executor.execute(() -> {
            item.setPurchased(!item.isPurchased());
            groceryDao.updateGroceryItem(item);
        });
    }

    public void deleteGroceryItem(GroceryItemEntity item) {
        executor.execute(() -> groceryDao.deleteGroceryItem(item));
    }

    public void clearPurchasedItems() {
        executor.execute(groceryDao::deletePurchasedItems);
    }

    public void clearAllGroceryItems() {
        executor.execute(groceryDao::deleteAllGroceryItems);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
