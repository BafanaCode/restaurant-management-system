package com.example.restaurantrms.presentation.auth;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.data.repositories.AuthRepository;

/**
 * ViewModel for login, registration, and password recovery.
 */
public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;

    public AuthViewModel() {
        this(new AuthRepository());
    }

    public AuthViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public boolean isSignedIn() {
        return authRepository.isSignedIn();
    }

    @NonNull
    public LiveData<Result<UserProfile>> login(@NonNull String email, @NonNull String password) {
        return authRepository.login(email, password);
    }

    @NonNull
    public LiveData<Result<UserProfile>> registerCustomer(@NonNull String fullName,
                                                          @NonNull String email,
                                                          @NonNull String password) {
        return authRepository.registerCustomer(fullName, email, password);
    }

    @NonNull
    public LiveData<Result<Void>> sendPasswordReset(@NonNull String email) {
        return authRepository.sendPasswordReset(email);
    }
}
