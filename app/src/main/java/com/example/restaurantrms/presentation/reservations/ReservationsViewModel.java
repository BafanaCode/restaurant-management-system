package com.example.restaurantrms.presentation.reservations;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.ReservationStatus;
import com.example.restaurantrms.data.models.Reservation;
import com.example.restaurantrms.data.repositories.ReservationRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

/**
 * ViewModel for creating, viewing, confirming, and cancelling table reservations.
 */
public class ReservationsViewModel extends ViewModel {

    private final ReservationRepository repository;
    private final MutableLiveData<Result<List<Reservation>>> reservations = new MutableLiveData<>();
    private ListenerRegistration registration;

    public ReservationsViewModel() {
        this(new ReservationRepository());
    }

    public ReservationsViewModel(@NonNull ReservationRepository repository) {
        this.repository = repository;
    }

    public void startObserving(@Nullable String customerUidFilter) {
        if (registration != null) return;
        registration = repository.observeReservations(customerUidFilter, reservations);
    }

    @NonNull
    public LiveData<Result<List<Reservation>>> getReservations() { return reservations; }

    @NonNull
    public LiveData<Result<Void>> createReservation(@NonNull Reservation reservation) {
        return repository.createReservation(reservation);
    }

    @NonNull
    public LiveData<Result<Void>> updateStatus(@NonNull String id,
                                               @NonNull ReservationStatus status,
                                               @Nullable String tableNumber) {
        return repository.updateReservationStatus(id, status, tableNumber);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (registration != null) registration.remove();
    }
}
