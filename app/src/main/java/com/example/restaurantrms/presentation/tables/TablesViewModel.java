package com.example.restaurantrms.presentation.tables;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.data.repositories.TableRepository;
import com.example.restaurantrms.data.repositories.UserRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * ViewModel for floor table management and waiter assignments.
 */
public class TablesViewModel extends ViewModel {

    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final MutableLiveData<Result<List<RestaurantTable>>> tables = new MutableLiveData<>();
    private final MutableLiveData<Result<List<UserProfile>>> users = new MutableLiveData<>();

    private ListenerRegistration tablesReg;
    private ListenerRegistration usersReg;

    public TablesViewModel() {
        this(new TableRepository(), new UserRepository());
    }

    public TablesViewModel(@NonNull TableRepository tableRepository, @NonNull UserRepository userRepository) {
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
    }

    public void startObserving(@Nullable String waiterUidFilter, boolean loadWaiters) {
        if (tablesReg == null) {
            tablesReg = tableRepository.observeTables(waiterUidFilter, tables);
        }
        if (loadWaiters && usersReg == null) {
            usersReg = userRepository.observeUsers(users);
        }
    }

    @NonNull
    public LiveData<Result<List<RestaurantTable>>> getTables() { return tables; }

    @NonNull
    public LiveData<Result<List<UserProfile>>> getUsers() { return users; }

    @NonNull
    public LiveData<Result<Void>> saveTable(@NonNull RestaurantTable table) {
        return tableRepository.createOrAssignTable(table);
    }

    @NonNull
    public LiveData<Result<Void>> updateStatus(@NonNull String tableId, @NonNull String status) {
        return tableRepository.updateTableStatus(tableId, status);
    }

    @NonNull
    public LiveData<Result<Void>> deleteTable(@NonNull String tableId) {
        return tableRepository.deleteTable(tableId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (tablesReg != null) tablesReg.remove();
        if (usersReg != null) usersReg.remove();
    }
}
