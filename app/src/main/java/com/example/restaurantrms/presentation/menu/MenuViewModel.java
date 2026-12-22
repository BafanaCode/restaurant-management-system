package com.example.restaurantrms.presentation.menu;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.data.repositories.MenuRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel for menu browsing, filtering, and manager CRUD operations.
 */
public class MenuViewModel extends ViewModel {

    private final MenuRepository repository;
    private final MutableLiveData<Result<List<MenuItem>>> rawMenu = new MutableLiveData<>();
    private final MutableLiveData<Result<List<MenuItem>>> filteredMenu = new MutableLiveData<>();

    private ListenerRegistration registration;
    private List<MenuItem> allItems = new ArrayList<>();
    private String searchQuery = "";
    private String selectedCategory = "All";

    public MenuViewModel() {
        this(new MenuRepository());
    }

    public MenuViewModel(@NonNull MenuRepository repository) {
        this.repository = repository;
    }

    public void startObserving(boolean onlyAvailable) {
        if (registration != null) {
            return;
        }
        rawMenu.observeForever(result -> {
            if (result.isLoading()) {
                filteredMenu.setValue(Result.loading());
            } else if (result.isError()) {
                filteredMenu.setValue(Result.error(result.getErrorMessage() != null ? result.getErrorMessage() : "Error"));
            } else if (result.getData() != null) {
                allItems = result.getData();
                applyFilters();
            }
        });
        registration = repository.observeMenuItems(onlyAvailable, rawMenu);
    }

    public void setSearchQuery(@NonNull String query) {
        this.searchQuery = query.trim().toLowerCase(Locale.ROOT);
        applyFilters();
    }

    public void setSelectedCategory(@NonNull String category) {
        this.selectedCategory = category;
        applyFilters();
    }

    private void applyFilters() {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : allItems) {
            boolean matchesCat = "All".equalsIgnoreCase(selectedCategory)
                    || selectedCategory.equalsIgnoreCase(item.getCategory());
            boolean matchesQuery = searchQuery.isEmpty()
                    || item.getName().toLowerCase(Locale.ROOT).contains(searchQuery)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(searchQuery);
            if (matchesCat && matchesQuery) {
                result.add(item);
            }
        }
        filteredMenu.setValue(Result.success(result));
    }

    @NonNull
    public LiveData<Result<List<MenuItem>>> getMenuItems() {
        return filteredMenu;
    }

    @NonNull
    public LiveData<Result<Void>> addMenuItem(@NonNull MenuItem item) {
        return repository.addMenuItem(item);
    }

    @NonNull
    public LiveData<Result<Void>> updateMenuItem(@NonNull MenuItem item) {
        return repository.updateMenuItem(item);
    }

    @NonNull
    public LiveData<Result<Void>> toggleAvailability(@NonNull String itemId, boolean available) {
        return repository.toggleAvailability(itemId, available);
    }

    @NonNull
    public LiveData<Result<Void>> deleteMenuItem(@NonNull String itemId) {
        return repository.deleteMenuItem(itemId);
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
