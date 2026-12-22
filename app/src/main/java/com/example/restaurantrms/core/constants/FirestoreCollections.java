package com.example.restaurantrms.core.constants;

/**
 * Canonical Firestore collection names used across the application.
 * Preserves existing collection names for backward compatibility.
 */
public final class FirestoreCollections {

    private FirestoreCollections() {}

    public static final String USERS = "users";
    public static final String MENU_ITEMS = "menu_items";
    public static final String ORDERS = "orders";
    public static final String ORDER_ITEMS = "order_items";
    public static final String TABLES = "tables";
    public static final String RESERVATIONS = "reservations";
    public static final String INVENTORY = "inventory";
    public static final String FEEDBACKS = "feedbacks";
    public static final String SETTINGS = "settings";
}
