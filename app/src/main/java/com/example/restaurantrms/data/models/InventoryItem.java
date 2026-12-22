package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Inventory stock item stored in "inventory".
 */
public class InventoryItem {
    private String itemId;
    private String itemName;
    private int quantityInStock;
    private int reorderThreshold;
    private String unit;
    private long lastUpdated;

    public InventoryItem() {}

    public InventoryItem(String itemId,
                         String itemName,
                         int quantityInStock,
                         int reorderThreshold,
                         String unit,
                         long lastUpdated) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantityInStock = quantityInStock;
        this.reorderThreshold = reorderThreshold;
        this.unit = unit;
        this.lastUpdated = lastUpdated;
    }

    @NonNull
    public static InventoryItem fromDocument(@NonNull DocumentSnapshot doc) {
        String name = doc.getString("item_name");
        if (name == null) {
            name = doc.getString("name");
        }
        Long qty = doc.getLong("quantity_in_stock");
        Long threshold = doc.getLong("reorder_threshold");
        String unit = doc.getString("unit");
        Long updated = doc.getLong("last_updated");
        return new InventoryItem(
                doc.getId(),
                name != null ? name : "Unnamed Stock",
                qty != null ? qty.intValue() : 0,
                threshold != null ? threshold.intValue() : 0,
                unit != null && !unit.isEmpty() ? unit : "units",
                updated != null ? updated : 0L
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("item_name", getItemName());
        map.put("quantity_in_stock", quantityInStock);
        map.put("reorder_threshold", reorderThreshold);
        map.put("unit", getUnit());
        map.put("last_updated", System.currentTimeMillis());
        return map;
    }

    public boolean isLowStock() {
        return quantityInStock <= reorderThreshold;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName != null ? itemName : ""; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) { this.quantityInStock = quantityInStock; }

    public int getReorderThreshold() { return reorderThreshold; }
    public void setReorderThreshold(int reorderThreshold) { this.reorderThreshold = reorderThreshold; }

    public String getUnit() { return unit != null && !unit.isEmpty() ? unit : "units"; }
    public void setUnit(String unit) { this.unit = unit; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof InventoryItem)) return false;
        InventoryItem that = (InventoryItem) o;
        return quantityInStock == that.quantityInStock
                && reorderThreshold == that.reorderThreshold
                && lastUpdated == that.lastUpdated
                && Objects.equals(itemId, that.itemId)
                && Objects.equals(itemName, that.itemName)
                && Objects.equals(unit, that.unit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId, itemName, quantityInStock, reorderThreshold, unit, lastUpdated);
    }
}
