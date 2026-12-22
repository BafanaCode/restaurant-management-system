package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Menu item entity stored in "menu_items".
 */
public class MenuItem {
    private String itemId;
    private String name;
    private String description;
    private String category;
    private double price;
    private boolean available;

    public MenuItem() {}

    public MenuItem(String itemId, String name, String description, String category, double price, boolean available) {
        this.itemId = itemId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    @NonNull
    public static MenuItem fromDocument(@NonNull DocumentSnapshot doc) {
        String name = doc.getString("name");
        String desc = doc.getString("description");
        String category = doc.getString("category");
        Double price = doc.getDouble("price");
        Boolean avail = doc.getBoolean("available");
        return new MenuItem(
                doc.getId(),
                name != null ? name : "Unnamed Item",
                desc != null ? desc : "",
                category != null && !category.trim().isEmpty() ? category : "Mains",
                price != null ? price : 0.0,
                avail != null ? avail : true
        );
    }

    @NonNull
    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", getName());
        map.put("description", getDescription());
        map.put("category", getCategory());
        map.put("price", price);
        map.put("available", available);
        return map;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getName() { return name != null ? name : ""; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category != null && !category.isEmpty() ? category : "Mains"; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem)) return false;
        MenuItem that = (MenuItem) o;
        return Double.compare(that.price, price) == 0
                && available == that.available
                && Objects.equals(itemId, that.itemId)
                && Objects.equals(name, that.name)
                && Objects.equals(description, that.description)
                && Objects.equals(category, that.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId, name, description, category, price, available);
    }
}
