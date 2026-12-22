package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.core.constants.ReservationStatus;
import com.example.restaurantrms.data.models.Reservation;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for table reservations.
 */
public class ReservationRepository {

    private final FirebaseFirestore db;

    public ReservationRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public ReservationRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public ListenerRegistration observeReservations(@Nullable String customerUidFilter,
                                                      @NonNull MutableLiveData<Result<List<Reservation>>> target) {
        target.setValue(Result.loading());
        return db.collection(FirestoreCollections.RESERVATIONS)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        target.setValue(Result.error(error.getMessage() != null ? error.getMessage() : "Failed to load reservations"));
                        return;
                    }
                    List<Reservation> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            Reservation res = Reservation.fromDocument(doc);
                            if (customerUidFilter == null || customerUidFilter.equals(res.getUserId())) {
                                list.add(res);
                            }
                        }
                    }
                    list.sort((a, b) -> {
                        int dateCmp = b.getReservationDate().compareTo(a.getReservationDate());
                        return dateCmp != 0 ? dateCmp : b.getReservationTime().compareTo(a.getReservationTime());
                    });
                    target.setValue(Result.success(list));
                });
    }

    @NonNull
    public LiveData<Result<Void>> createReservation(@NonNull Reservation reservation) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        db.collection(FirestoreCollections.RESERVATIONS)
                .add(reservation.toFirestoreMap())
                .addOnSuccessListener(ref -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to submit reservation")
                ));
        return liveData;
    }

    @NonNull
    public LiveData<Result<Void>> updateReservationStatus(@NonNull String reservationId,
                                                          @NonNull ReservationStatus status,
                                                          @Nullable String assignedTableNumber) {
        MutableLiveData<Result<Void>> liveData = new MutableLiveData<>(Result.loading());
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status.getKey());
        if (assignedTableNumber != null && !assignedTableNumber.trim().isEmpty()) {
            updates.put("table_number", assignedTableNumber.trim());
        }
        db.collection(FirestoreCollections.RESERVATIONS)
                .document(reservationId)
                .update(updates)
                .addOnSuccessListener(unused -> liveData.setValue(Result.success(null)))
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to update reservation")
                ));
        return liveData;
    }
}
