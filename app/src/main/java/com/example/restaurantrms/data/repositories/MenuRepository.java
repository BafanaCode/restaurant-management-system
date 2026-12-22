package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.data.models.MenuItem;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for menu items in Firestore.
 */
public class MenuRepository {

    private final FirebaseFirestore db;

    public MenuRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public MenuRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeMenuItems(boolean onlyAvailable,
                                                   @NonNull MutableLiveData<Result<List<MenuItem>>> target) {
        target.setValue(Result.loading());
        Query query = db.collection(FirestoreCollections.MENU_ITEMS).orderBy("name");
        return query.addSnapshotListener((snap, error) -> {
            if (error != null) {
                target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load menu"));
                return;
            }
            List<MenuItem> list = new ArrayList<>();
            if (snap != null) {
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    MenuItem item = MenuItem.fromDocument(doc);
                    if (!onlyAvailable || item.isAvailable()) {
                        list.add(item);
                    }
                }
            }
            target.setValue(Result.success(list));
        });
    }

    @NonNull
    public LiveData<Result<Void>> addMenuItem(@NonNull MenuItem item) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.MENU_ITEMS)
                .add(item.toFirestoreMap())
                .addOnSuccessListener(ref -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to add menu item")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> updateMenuItem(@NonNull MenuItem item) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        if (item.getItemId() == null || item.getItemId().isEmpty()) {
            liveData.setValue(Result.error("Invalid menu item ID."));
            return liveData;
        }
        db.collection(FirestoreCollections.MENU_ITEMS)
                .document(item.getItemId())
                .update(item.toFirestoreMap())
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update menu item")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> toggleAvailability(@NonNull String itemId, boolean available) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.MENU_ITEMS)
                .document(itemId)
                .update("available", available)
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update availability")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> deleteMenuItem(@NonNull String itemId) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.MENU_ITEMS)
                .document(itemId)
                .delete()
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to delete menu item")
                ));
        return liveData;
    }
}
