package com.example.restaurantrms.presentation.inventory;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.InventoryItem;
import com.example.restaurantrms.data.repositories.InventoryRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel for inventory listing, low-stock filtering, and atomic stock adjustments.
 */
public class InventoryViewModel extends ViewModel {

    private final InventoryRepository repository;
    private final MutableLiveData<Result<List<InventoryItem>>> rawInventory = new MutableLiveData<>();
    private final MutableLiveData<Result<List<InventoryItem>>> filteredInventory = new MutableLiveData<>();

    private ListenerRegistration registration;
    private List<InventoryItem> allItems = new ArrayList<>();
    private String searchQuery = "";
    private boolean lowStockOnly = false;

    public InventoryViewModel() {
        this(new InventoryRepository());
    }

    public InventoryViewModel(@NonNull InventoryRepository repository) {
        this.repository = repository;
        rawInventory.observeForever(result -> {
            if (result.isLoading()) {
                filteredInventory.setValue(Result.loading());
            } else if (result.isError()) {
                filteredInventory.setValue(Result.error(result.getErrorMessage() != null ? result.getErrorMessage() : "Error"));
            } else if (result.getData() != null) {
                allItems = result.getData();
                applyFilters();
            }
        });
        registration = repository.observeInventory(rawInventory);
    }

    public void setSearchQuery(@NonNull String query) {
        this.searchQuery = query.trim().toLowerCase(Locale.ROOT);
        applyFilters();
    }

    public void setLowStockOnly(boolean lowStockOnly) {
        this.lowStockOnly = lowStockOnly;
        applyFilters();
    }

    private void applyFilters() {
        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : allItems) {
            if (lowStockOnly && !item.isLowStock()) continue;
            if (!searchQuery.isEmpty() && !item.getItemName().toLowerCase(Locale.ROOT).contains(searchQuery)) continue;
            result.add(item);
        }
        filteredInventory.setValue(Result.success(result));
    }

    @NonNull
    public LiveData<Result<List<InventoryItem>>> getInventory() {
        return filteredInventory;
    }

    @NonNull
    public LiveData<Result<Void>> addItem(@NonNull InventoryItem item) {
        return repository.addInventoryItem(item);
    }

    @NonNull
    public LiveData<Result<Void>> adjustStock(@NonNull String itemId, int delta) {
        return repository.adjustStock(itemId, delta);
    }

    @NonNull
    public LiveData<Result<Void>> deleteItem(@NonNull String itemId) {
        return repository.deleteInventoryItem(itemId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}
