package com.example.restaurantrms.core.constants;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Canonical reservation lifecycle statuses.
 */
public enum ReservationStatus {
    PENDING("pending", "Pending"),
    CONFIRMED("confirmed", "Confirmed"),
    SEATED("seated", "Seated"),
    COMPLETED("completed", "Completed"),
    CANCELLED("cancelled", "Cancelled");

    private final String key;
    private final String displayName;

    ReservationStatus(String key, String displayName) {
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
    public static ReservationStatus fromString(@Nullable String raw) {
        if (raw == null) {
            return PENDING;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (ReservationStatus status : values()) {
            if (status.key.equals(normalized)) {
                return status;
            }
        }
        return PENDING;
    }
}
