package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.Order;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Repository for order creation, real-time kitchen/waiter/customer streams, and transactional status transitions.
 */
public class OrderRepository {

    private final FirebaseFirestore db;

    public OrderRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public OrderRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeKitchenOrders(@NonNull MutableLiveData<Result<List<Order>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.ORDERS)
                .whereIn("status", Arrays.asList(
                        OrderStatus.NEW.getKey(),
                        OrderStatus.CONFIRMED.getKey(),
                        OrderStatus.PREPARING.getKey()
                ))
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load kitchen orders"));
                        return;
                    }
                    List<Order> orders = parseOrdersSorted(snap != null ? snap.getDocuments() : Collections.emptyList(), true);
                    target.setValue(Result.success(orders));
                });
    }

    @NonNull
    public ListenerRegistration observeOrdersForUser(@NonNull String uid,
                                                     @NonNull UserRole role,
                                                     @NonNull MutableLiveData<Result<List<Order>>> target) {
        target.setValue(Result.loading());
        Query query;
        if (role == UserRole.WAITER) {
            query = db.collection(FirestoreCollections.ORDERS).whereEqualTo("waiterId", uid);
        } else if (role == UserRole.CUSTOMER) {
            query = db.collection(FirestoreCollections.ORDERS).whereEqualTo("customerId", uid);
        } else {
            query = db.collection(FirestoreCollections.ORDERS).orderBy("orderTime", Query.Direction.DESCENDING).limit(100);
        }

        return query.addSnapshotListener((snap, error) -> {
            if (error != null) {
                target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load orders"));
                return;
            }
            List<Order> orders = parseOrdersSorted(snap != null ? snap.getDocuments() : Collections.emptyList(), false);
            target.setValue(Result.success(orders));
        });
    }

    @NonNull
    public LiveData<Result<String>> placeOrder(@NonNull Order order, @Nullable String tableId) {
        MutableLiveData<Result<String>> liveData = new MutableLiveData<>(Result.loading());
        DocumentReference orderRef = db.collection(FirestoreCollections.ORDERS).document();
        order.setOrderId(orderRef.getId());

        db.runTransaction(transaction -> {
            if (tableId != null && !tableId.isEmpty()) {
                DocumentReference tableRef = db.collection(FirestoreCollections.TABLES).document(tableId);
                transaction.update(tableRef, "status", "occupied");
            }
            transaction.set(orderRef, order.toFirestoreMap());
            return orderRef.getId();
        }).addOnSuccessListener(orderId -> liveData.setValue(Result.success(orderId)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to place order")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> updateOrderStatus(@NonNull String orderId, @NonNull OrderStatus nextStatus) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        DocumentReference ref = db.collection(FirestoreCollections.ORDERS).document(orderId);

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(ref);
            if (!snapshot.exists()) {
                throw new IllegalStateException("Order no longer exists.");
            }
            OrderStatus current = OrderStatus.fromString(snapshot.getString("status"));
            if (!current.canTransitionTo(nextStatus)) {
                throw new IllegalStateException("Cannot change order from " + current.getDisplayName() + " to " + nextStatus.getDisplayName());
            }
            transaction.update(ref, "status", nextStatus.getKey());
            return null;
        }).addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update order status")
                ));
        return liveData;
    }

    private List<Order> parseOrdersSorted(@NonNull List<DocumentSnapshot> docs, boolean oldestFirst) {
        List<Order> list = new ArrayList<>();
        for (DocumentSnapshot doc : docs) {
            list.add(Order.fromDocument(doc));
        }
        list.sort((a, b) -> oldestFirst
                ? Long.compare(a.getOrderTime(), b.getOrderTime())
                : Long.compare(b.getOrderTime(), a.getOrderTime()));
        return list;
    }
}
