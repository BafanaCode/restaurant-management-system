package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.restaurantrms.core.constants.ReservationStatus;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Table reservation entity stored in "reservations".
 */
public class Reservation {
    private String reservationId;
    private String userId;
    private String customerName;
    private String reservationDate;
    private String reservationTime;
    private int numberOfGuests;
    private String status;
    private String tableNumber;
    private String notes;
    private long createdAt;

    public Reservation() {}

    public Reservation(String reservationId,
                       String userId,
                       String customerName,
                       String reservationDate,
                       String reservationTime,
                       int numberOfGuests,
                       String status,
                       String tableNumber,
                       String notes,
                       long createdAt) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.customerName = customerName;
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.tableNumber = tableNumber;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    @NonNull
    public static Reservation fromDocument(@NonNull DocumentSnapshot doc) {
        String userId = doc.getString("user_id");
        if (userId == null) {
            userId = doc.getString("userId");
        }
        String customerName = doc.getString("customer_name");
        String date = doc.getString("reservation_date");
        String time = doc.getString("reservation_time");
        Long guests = doc.getLong("number_of_guests");
        String status = doc.getString("status");
        String table = doc.getString("table_number");
        String notes = doc.getString("notes");
        Long createdAt = doc.getLong("created_at");
        return new Reservation(
                doc.getId(),
                userId,
                customerName != null ? customerName : "",
                date != null ? date : "—",
                time != null ? time : "—",
                guests != null ? guests.intValue() : 1,
                status != null ? status : ReservationStatus.PENDING.getKey(),
                table != null ? table : "",
                notes != null ? notes : "",
                createdAt != null ? createdAt : 0L
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("user_id", userId);
        map.put("customer_name", getCustomerName());
        map.put("reservation_date", getReservationDate());
        map.put("reservation_time", getReservationTime());
        map.put("number_of_guests", numberOfGuests);
        map.put("status", getStatus());
        if (tableNumber != null && !tableNumber.isEmpty()) {
            map.put("table_number", tableNumber);
        }
        if (notes != null && !notes.isEmpty()) {
            map.put("notes", notes);
        }
        map.put("created_at", createdAt > 0 ? createdAt : System.currentTimeMillis());
        return map;
    }

    public String getReservationId() { return reservationId; }
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCustomerName() { return customerName != null ? customerName : ""; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getReservationDate() { return reservationDate != null ? reservationDate : "—"; }
    public void setReservationDate(String reservationDate) { this.reservationDate = reservationDate; }

    public String getReservationTime() { return reservationTime != null ? reservationTime : "—"; }
    public void setReservationTime(String reservationTime) { this.reservationTime = reservationTime; }

    public int getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }

    public String getStatus() { return status != null ? status : ReservationStatus.PENDING.getKey(); }
    public void setStatus(String status) { this.status = status; }

    @NonNull
    public ReservationStatus getReservationStatus() {
        return ReservationStatus.fromString(status);
    }

    public String getTableNumber() { return tableNumber != null ? tableNumber : ""; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getNotes() { return notes != null ? notes : ""; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return numberOfGuests == that.numberOfGuests
                && Objects.equals(reservationId, that.reservationId)
                && Objects.equals(reservationDate, that.reservationDate)
                && Objects.equals(reservationTime, that.reservationTime)
                && Objects.equals(status, that.status)
                && Objects.equals(tableNumber, that.tableNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId, reservationDate, reservationTime, numberOfGuests, status, tableNumber);
    }
}
