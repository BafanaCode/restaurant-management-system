package com.example.restaurantrms.presentation.staff;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.data.repositories.UserRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * ViewModel for staff & user role management.
 */
public class StaffViewModel extends ViewModel {

    private final UserRepository repository;
    private final MutableLiveData<Result<List<UserProfile>>> users = new MutableLiveData<>();
    private final ListenerRegistration registration;

    public StaffViewModel() {
        this(new UserRepository());
    }

    public StaffViewModel(@NonNull UserRepository repository) {
        this.repository = repository;
        this.registration = repository.observeUsers(users);
    }

    @NonNull
    public LiveData<Result<List<UserProfile>>> getUsers() {
        return users;
    }

    @NonNull
    public LiveData<Result<Void>> updateRole(@NonNull String uid, @NonNull UserRole role) {
        return repository.updateUserRole(uid, role);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (registration != null) registration.remove();
    }
}
