package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.restaurantrms.core.constants.OrderStatus;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Restaurant order entity stored in "orders".
 * Supports both legacy fields (table_number, waiterId, items) and modern financial fields.
 */
public class Order {
    private String orderId;
    private String waiterId;
    private String customerId;
    private String tableNumber;
    private long orderTime;
    private String status;
    private List<OrderItem> items;
    private double subtotal;
    private double discountPercent;
    private double discountAmount;
    private double taxAmount;
    private double totalAmount;
    private String specialInstructions;

    public Order() {
        this.items = new ArrayList<>();
    }

    public Order(String orderId,
                 String waiterId,
                 String customerId,
                 String tableNumber,
                 long orderTime,
                 String status,
                 List<OrderItem> items,
                 double subtotal,
                 double discountPercent,
                 double discountAmount,
                 double taxAmount,
                 double totalAmount,
                 String specialInstructions) {
        this.orderId = orderId;
        this.waiterId = waiterId;
        this.customerId = customerId;
        this.tableNumber = tableNumber;
        this.orderTime = orderTime;
        this.status = status;
        this.items = items != null ? items : new ArrayList<>();
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        this.discountAmount = discountAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.specialInstructions = specialInstructions;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public static Order fromDocument(@NonNull DocumentSnapshot doc) {
        String waiterId = doc.getString("waiterId");
        if (waiterId == null) {
            waiterId = doc.getString("waiter_id");
        }
        String customerId = doc.getString("customerId");
        if (customerId == null) {
            customerId = doc.getString("customer_id");
        }
        String table = doc.getString("tableNumber");
        if (table == null) {
            table = doc.getString("table_number");
        }
        Long time = doc.getLong("orderTime");
        if (time == null) {
            time = doc.getLong("order_time");
        }
        String status = doc.getString("status");

        List<OrderItem> parsedItems = new ArrayList<>();
        Object rawItems = doc.get("items");
        if (rawItems instanceof List<?>) {
            for (Object entry : (List<?>) rawItems) {
                if (entry instanceof Map<?, ?>) {
                    parsedItems.add(OrderItem.fromMap((Map<String, Object>) entry));
                }
            }
        }

        Double subtotal = doc.getDouble("subtotal");
        Double discountPct = doc.getDouble("discountPercent");
        Double discountAmt = doc.getDouble("discountAmount");
        Double taxAmt = doc.getDouble("taxAmount");
        Double totalAmt = doc.getDouble("totalAmount");
        String notes = doc.getString("specialInstructions");

        return new Order(
                doc.getId(),
                waiterId,
                customerId,
                table != null ? table : "—",
                time != null ? time : 0L,
                status != null ? status : OrderStatus.NEW.getKey(),
                parsedItems,
                subtotal != null ? subtotal : 0.0,
                discountPct != null ? discountPct : 0.0,
                discountAmt != null ? discountAmt : 0.0,
                taxAmt != null ? taxAmt : 0.0,
                totalAmt != null ? totalAmt : 0.0,
                notes != null ? notes : ""
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("waiterId", waiterId);
        if (customerId != null) {
            map.put("customerId", customerId);
        }
        map.put("tableNumber", getTableNumber());
        map.put("orderTime", orderTime);
        map.put("status", getStatus());
        List<Map<String, Object>> serializedItems = new ArrayList<>();
        for (OrderItem item : getItems()) {
            serializedItems.add(item.toMap());
        }
        map.put("items", serializedItems);
        map.put("subtotal", subtotal);
        map.put("discountPercent", discountPercent);
        map.put("discountAmount", discountAmount);
        map.put("taxAmount", taxAmount);
        map.put("totalAmount", totalAmount);
        map.put("specialInstructions", getSpecialInstructions());
        return map;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getWaiterId() { return waiterId; }
    public void setWaiterId(String waiterId) { this.waiterId = waiterId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getTableNumber() { return tableNumber != null ? tableNumber : "—"; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public long getOrderTime() { return orderTime; }
    public void setOrderTime(long orderTime) { this.orderTime = orderTime; }

    public String getStatus() { return status != null ? status : OrderStatus.NEW.getKey(); }
    public void setStatus(String status) { this.status = status; }

    @NonNull
    public OrderStatus getOrderStatus() {
        return OrderStatus.fromString(status);
    }

    @NonNull
    public List<OrderItem> getItems() {
        return items != null ? items : new ArrayList<>();
    }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public int getTotalItemCount() {
        int count = 0;
        for (OrderItem item : getItems()) {
            count += Math.max(0, item.getQuantity());
        }
        return count;
    }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getSpecialInstructions() { return specialInstructions != null ? specialInstructions : ""; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        Order order = (Order) o;
        return orderTime == order.orderTime
                && Double.compare(order.totalAmount, totalAmount) == 0
                && Objects.equals(orderId, order.orderId)
                && Objects.equals(tableNumber, order.tableNumber)
                && Objects.equals(status, order.status)
                && Objects.equals(items, order.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, tableNumber, orderTime, status, items, totalAmount);
    }
}
