package com.example.restaurantrms.core.constants;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Canonical order lifecycle statuses.
 * Maps legacy "received" status to NEW for backward compatibility.
 */
public enum OrderStatus {
    NEW("received", "New"),
    CONFIRMED("confirmed", "Confirmed"),
    PREPARING("preparing", "Preparing"),
    READY("ready", "Ready"),
    SERVED("served", "Served"),
    COMPLETED("completed", "Completed"),
    CANCELLED("cancelled", "Cancelled");

    private final String key;
    private final String displayName;

    OrderStatus(String key, String displayName) {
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
    public static OrderStatus fromString(@Nullable String raw) {
        if (raw == null) {
            return NEW;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("new".equals(normalized)) {
            return NEW;
        }
        for (OrderStatus status : values()) {
            if (status.key.equals(normalized)) {
                return status;
            }
        }
        return NEW;
    }

    /**
     * Enforces valid forward lifecycle transitions and prevents modifying terminal orders.
     */
    public boolean canTransitionTo(@NonNull OrderStatus next) {
        if (this == COMPLETED || this == CANCELLED) {
            return false;
        }
        switch (this) {
            case NEW:
                return next == CONFIRMED || next == PREPARING || next == CANCELLED;
            case CONFIRMED:
                return next == PREPARING || next == CANCELLED;
            case PREPARING:
                return next == READY || next == CANCELLED;
            case READY:
                return next == SERVED || next == COMPLETED;
            case SERVED:
                return next == COMPLETED;
            default:
                return false;
        }
    }

    public boolean isActiveKitchenOrder() {
        return this == NEW || this == CONFIRMED || this == PREPARING;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }
}
