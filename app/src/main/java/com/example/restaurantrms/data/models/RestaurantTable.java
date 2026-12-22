package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Dining table entity stored in "tables".
 */
public class RestaurantTable {
    public static final String STATUS_AVAILABLE = "available";
    public static final String STATUS_OCCUPIED = "occupied";
    public static final String STATUS_RESERVED = "reserved";

    private String tableId;
    private String tableNumber;
    private int seats;
    private String assignedWaiterId;
    private String assignedWaiterName;
    private String status;

    public RestaurantTable() {}

    public RestaurantTable(String tableId,
                           String tableNumber,
                           int seats,
                           String assignedWaiterId,
                           String assignedWaiterName,
                           String status) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.seats = seats;
        this.assignedWaiterId = assignedWaiterId;
        this.assignedWaiterName = assignedWaiterName;
        this.status = status;
    }

    @NonNull
    public static RestaurantTable fromDocument(@NonNull DocumentSnapshot doc) {
        String number = doc.getString("table_number");
        if (number == null) {
            number = doc.getString("tableNumber");
        }
        Long seats = doc.getLong("seats");
        String waiterId = doc.getString("assigned_waiter_id");
        if (waiterId == null) {
            waiterId = doc.getString("assignedWaiterId");
        }
        String waiterName = doc.getString("assigned_waiter_name");
        String status = doc.getString("status");
        return new RestaurantTable(
                doc.getId(),
                number != null ? number : "—",
                seats != null ? seats.intValue() : 4,
                waiterId,
                waiterName != null ? waiterName : "",
                status != null ? status : STATUS_AVAILABLE
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("table_number", getTableNumber());
        map.put("seats", seats);
        map.put("assigned_waiter_id", assignedWaiterId);
        map.put("assigned_waiter_name", getAssignedWaiterName());
        map.put("status", getStatus());
        return map;
    }

    public String getTableId() { return tableId; }
    public void setTableId(String tableId) { this.tableId = tableId; }

    public String getTableNumber() { return tableNumber != null ? tableNumber : "—"; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getAssignedWaiterId() { return assignedWaiterId; }
    public void setAssignedWaiterId(String assignedWaiterId) { this.assignedWaiterId = assignedWaiterId; }

    public String getAssignedWaiterName() { return assignedWaiterName != null ? assignedWaiterName : ""; }
    public void setAssignedWaiterName(String assignedWaiterName) { this.assignedWaiterName = assignedWaiterName; }

    public String getStatus() { return status != null ? status : STATUS_AVAILABLE; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof RestaurantTable)) return false;
        RestaurantTable that = (RestaurantTable) o;
        return seats == that.seats
                && Objects.equals(tableId, that.tableId)
                && Objects.equals(tableNumber, that.tableNumber)
                && Objects.equals(assignedWaiterId, that.assignedWaiterId)
                && Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tableId, tableNumber, seats, assignedWaiterId, status);
    }
}
