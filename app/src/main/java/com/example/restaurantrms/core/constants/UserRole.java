package com.example.restaurantrms.core.constants;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Supported user roles and permission helpers.
 */
public enum UserRole {
    CUSTOMER("customer", "Customer"),
    WAITER("waiter", "Waiter"),
    CHEF("chef", "Kitchen / Chef"),
    MANAGER("manager", "Manager"),
    ADMIN("admin", "Administrator");

    private final String key;
    private final String displayName;

    UserRole(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    @NonNull
    public String getKey() {
        return key;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public static UserRole fromString(@Nullable String raw) {
        if (raw == null) {
            return CUSTOMER;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (UserRole role : values()) {
            if (role.key.equals(normalized)) {
                return role;
            }
        }
        return CUSTOMER;
    }

    public boolean isStaff() {
        return this != CUSTOMER;
    }

    public boolean isManagement() {
        return this == MANAGER || this == ADMIN;
    }
}
