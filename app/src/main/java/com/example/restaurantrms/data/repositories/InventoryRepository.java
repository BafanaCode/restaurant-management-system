package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.data.models.InventoryItem;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for restaurant inventory stock tracking and atomic stock adjustments.
 */
public class InventoryRepository {

    private final FirebaseFirestore db;

    public InventoryRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public InventoryRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeInventory(@NonNull MutableLiveData<Result<List<InventoryItem>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.INVENTORY)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load inventory"));
                        return;
                    }
                    List<InventoryItem> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            list.add(InventoryItem.fromDocument(doc));
                        }
                    }
                    list.sort((a, b) -> {
                        if (a.isLowStock() != b.isLowStock()) {
                            return a.isLowStock() ? -1 : 1;
                        }
                        return a.getItemName().compareToIgnoreCase(b.getItemName());
                    });
                    target.setValue(Result.success(list));
                });
    }

    @NonNull
    public LiveData<Result<Void>> addInventoryItem(@NonNull InventoryItem item) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.INVENTORY)
                .add(item.toFirestoreMap())
                .addOnSuccessListener(ref -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to add inventory item")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> adjustStock(@NonNull String itemId, int delta) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        DocumentReference ref = db.collection(FirestoreCollections.INVENTORY).document(itemId);

        db.runTransaction(transaction -> {
            DocumentSnapshot doc = transaction.get(ref);
            if (!doc.exists()) {
                throw new IllegalStateException("Inventory item not found.");
            }
            Long current = doc.getLong("quantity_in_stock");
            int currentQty = current != null ? current.intValue() : 0;
            int updatedQty = Math.max(0, currentQty + delta);

            Map<String, Object> updates = new HashMap<>();
            updates.put("quantity_in_stock", updatedQty);
            updates.put("last_updated", System.currentTimeMillis());
            transaction.update(ref, updates);
            return null;
        }).addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update stock")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> deleteInventoryItem(@NonNull String itemId) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.INVENTORY)
                .document(itemId)
                .delete()
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to delete inventory item")
                ));
        return liveData;
    }
}
