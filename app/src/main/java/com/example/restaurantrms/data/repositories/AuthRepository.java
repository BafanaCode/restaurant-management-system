package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles Firebase Authentication and user profile session loading.
 */
public class AuthRepository {

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        this(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance());
    }

    public AuthRepository(@NonNull FirebaseAuth auth, @NonNull FirebaseFirestore db) {
        this.auth = auth;
        this.db = db;
    }

    @Nullable
    public FirebaseUser getCurrentFirebaseUser() {
        return auth.getCurrentUser();
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    public void signOut() {
        auth.signOut();
    }

    @NonNull
    public LiveData<Result<UserProfile>> login(@NonNull String email, @NonNull String password) {
        MutableLiveData<Result<UserProfile>> liveData = new MutableLiveData<>(Result.loading());
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        liveData.setValue(Result.error("Authentication failed. Please try again."));
                        return;
                    }
                    fetchUserProfile(user.getUid(), liveData);
                })
                .addOnFailureListener(e ->
                        liveData.setValue(Result.error(e.getMessage() != null ? e.getMessage() : "Login failed"))
                );
        return liveData;
    }

    @NonNull
    public LiveData<Result<UserProfile>> registerCustomer(@NonNull String fullName,
                                                          @NonNull String email,
                                                          @NonNull String password) {
        MutableLiveData<Result<UserProfile>> liveData = new MutableLiveData<>(Result.loading());
        String trimmedName = fullName.trim();
        String trimmedEmail = email.trim();

        auth.createUserWithEmailAndPassword(trimmedEmail, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        liveData.setValue(Result.error("Registration failed. Please try again."));
                        return;
                    }
                    String uid = user.getUid();
                    long now = System.currentTimeMillis();
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("fullName", trimmedName);
                    userMap.put("email", trimmedEmail);
                    userMap.put("role", UserRole.CUSTOMER.getKey());
                    userMap.put("created_at", now);

                    db.collection(FirestoreCollections.USERS).document(uid)
                            .set(userMap)
                            .addOnSuccessListener(unused -> liveData.setValue(Result.success(
                                    new UserProfile(uid, trimmedName, trimmedEmail, UserRole.CUSTOMER.getKey(), now)
                            )))
                            .addOnFailureListener(e -> liveData.setValue(
                                    Result.error(e.getMessage() != null ? e.getMessage() : "Failed to save profile")
                            ));
                })
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Registration failed")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<UserProfile>> loadCurrentUserProfile() {
        MutableLiveData<Result<UserProfile>> liveData = new MutableLiveData<>(Result.loading());
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            liveData.setValue(Result.error("Session expired. Please sign in again."));
            return liveData;
        }
        fetchUserProfile(user.getUid(), liveData);
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> sendPasswordReset(@NonNull String email) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to send reset email")
                ));
        return liveData;
    }

    private void fetchUserProfile(@NonNull String uid, @NonNull MutableLiveData<Result<UserProfile>> liveData) {
        db.collection(FirestoreCollections.USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        liveData.setValue(Result.success(UserProfile.fromDocument(doc)));
                    } else {
                        liveData.setValue(Result.error("User profile not found."));
                    }
                })
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to load user profile")
                ));
    }
}
