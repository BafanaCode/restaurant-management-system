package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Line item inside a restaurant order.
 * Preserves compatibility with legacy {itemId, quantity, notes} while adding itemName and unitPrice.
 */
public class OrderItem {
    private String itemId;
    private String itemName;
    private double unitPrice;
    private int quantity;
    private String notes;

    public OrderItem() {}

    public OrderItem(String itemId, String itemName, double unitPrice, int quantity, String notes) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.notes = notes;
    }

    @NonNull
    public static OrderItem fromMap(@NonNull Map<String, Object> map) {
        String id = asString(map.get("itemId"));
        if (id == null) {
            id = asString(map.get("item_id"));
        }
        String name = asString(map.get("itemName"));
        if (name == null) {
            name = asString(map.get("item_name"));
        }
        if (name == null) {
            name = id != null ? id : "Item";
        }
        double price = asDouble(map.get("unitPrice"));
        int qty = asInt(map.get("quantity"));
        String notes = asString(map.get("notes"));
        return new OrderItem(id, name, price, Math.max(1, qty), notes != null ? notes : "");
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("itemId", itemId);
        map.put("itemName", getItemName());
        map.put("unitPrice", unitPrice);
        map.put("quantity", quantity);
        map.put("notes", getNotes());
        return map;
    }

    @Nullable
    private static String asString(@Nullable Object obj) {
        return obj != null ? String.valueOf(obj) : null;
    }

    private static double asDouble(@Nullable Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return 0.0;
    }

    private static int asInt(@Nullable Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        return 0;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName != null ? itemName : ""; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getNotes() { return notes != null ? notes : ""; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getLineTotal() {
        return unitPrice * Math.max(0, quantity);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        OrderItem that = (OrderItem) o;
        return Double.compare(that.unitPrice, unitPrice) == 0
                && quantity == that.quantity
                && Objects.equals(itemId, that.itemId)
                && Objects.equals(itemName, that.itemName)
                && Objects.equals(notes, that.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId, itemName, unitPrice, quantity, notes);
    }
}
