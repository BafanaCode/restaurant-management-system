package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.UserProfile;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for staff and user role management.
 */
public class UserRepository {

    private final FirebaseFirestore db;

    public UserRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public UserRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeUsers(@NonNull MutableLiveData<Result<List<UserProfile>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.USERS)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load users"));
                        return;
                    }
                    List<UserProfile> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            list.add(UserProfile.fromDocument(doc));
                        }
                    }
                    list.sort((a, b) -> a.getFullName().compareToIgnoreCase(b.getFullName()));
                    target.setValue(Result.success(list));
                });
    }

    @NonNull
    public LiveData<Result<Void>> updateUserRole(@NonNull String uid, @NonNull UserRole role) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.USERS)
                .document(uid)
                .update("role", role.getKey())
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update role")
                ));
        return liveData;
    }
}
