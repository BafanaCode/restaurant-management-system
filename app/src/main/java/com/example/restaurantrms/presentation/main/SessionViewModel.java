package com.example.restaurantrms.presentation.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.data.repositories.AuthRepository;

/**
 * Shared session ViewModel for MainActivity and hosted Fragments.
 */
public class SessionViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<UserProfile> currentUser = new MutableLiveData<>();

    public SessionViewModel() {
        this(new AuthRepository());
    }

    public SessionViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public boolean isSignedIn() {
        return authRepository.isSignedIn();
    }

    @NonNull
    public LiveData<Result<UserProfile>> loadSession() {
        return authRepository.loadCurrentUserProfile();
    }

    public void setCurrentUser(@NonNull UserProfile profile) {
        currentUser.setValue(profile);
    }

    @NonNull
    public LiveData<UserProfile> getCurrentUser() {
        return currentUser;
    }

    public void signOut() {
        authRepository.signOut();
    }
}
