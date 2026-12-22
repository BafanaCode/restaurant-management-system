package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for dining table listing, waiter assignments, and status updates.
 */
public class TableRepository {

    private final FirebaseFirestore db;

    public TableRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public TableRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeTables(@Nullable String waiterIdFilter,
                                                @NonNull MutableLiveData<Result<List<RestaurantTable>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.TABLES)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load tables"));
                        return;
                    }
                    List<RestaurantTable> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            RestaurantTable table = RestaurantTable.fromDocument(doc);
                            if (waiterIdFilter == null || waiterIdFilter.equals(table.getAssignedWaiterId())) {
                                list.add(table);
                            }
                        }
                    }
                    list.sort((a, b) -> a.getTableNumber().compareToIgnoreCase(b.getTableNumber()));
                    target.setValue(Result.success(list));
                });
    }

    @NonNull
    public LiveData<Result<Void>> createOrAssignTable(@NonNull RestaurantTable table) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        if (table.getTableId() != null && !table.getTableId().isEmpty()) {
            db.collection(FirestoreCollections.TABLES)
                    .document(table.getTableId())
                    .update(table.toFirestoreMap())
                    .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                    .addOnFailureListener(e -> liveData.setValue(
                            Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update table")
                    ));
        } else {
            db.collection(FirestoreCollections.TABLES)
                    .add(table.toFirestoreMap())
                    .addOnSuccessListener(ref -> liveData.setValue(Result.success(null)))
                    .addOnFailureListener(e -> liveData.setValue(
                            Result.error(e.getMessage() != null ? e.getMessage() : "Failed to save table")
                    ));
        }
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> updateTableStatus(@NonNull String tableId, @NonNull String status) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        db.collection(FirestoreCollections.TABLES)
                .document(tableId)
                .update(updates)
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update table status")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> deleteTable(@NonNull String tableId) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.TABLES)
                .document(tableId)
                .delete()
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to delete table")
                ));
        return liveData;
    }
}
