package com.example.restaurantrms.presentation.common;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.core.constants.ReservationStatus;
import com.example.restaurantrms.data.models.RestaurantTable;

/**
 * Applies consistent semantic colors to status badge TextViews.
 */
public final class StatusBadgeHelper {

    private StatusBadgeHelper() {}

    public static void applyOrderStatus(@NonNull TextView badge, @NonNull OrderStatus status) {
        badge.setText(status.getDisplayName().toUpperCase());
        switch (status) {
            case NEW:
            case CONFIRMED:
                applyColors(badge, R.color.statusInfo, R.color.statusInfoBg);
                break;
            case PREPARING:
                applyColors(badge, R.color.statusWarning, R.color.statusWarningBg);
                break;
            case READY:
            case SERVED:
            case COMPLETED:
                applyColors(badge, R.color.statusSuccess, R.color.statusSuccessBg);
                break;
            case CANCELLED:
                applyColors(badge, R.color.statusError, R.color.statusErrorBg);
                break;
        }
    }

    public static void applyReservationStatus(@NonNull TextView badge, @NonNull ReservationStatus status) {
        badge.setText(status.getDisplayName().toUpperCase());
        switch (status) {
            case PENDING:
                applyColors(badge, R.color.statusWarning, R.color.statusWarningBg);
                break;
            case CONFIRMED:
            case SEATED:
                applyColors(badge, R.color.statusInfo, R.color.statusInfoBg);
                break;
            case COMPLETED:
                applyColors(badge, R.color.statusSuccess, R.color.statusSuccessBg);
                break;
            case CANCELLED:
                applyColors(badge, R.color.statusError, R.color.statusErrorBg);
                break;
        }
    }

    public static void applyTableStatus(@NonNull TextView badge, @NonNull String status) {
        badge.setText(status.toUpperCase());
        if (RestaurantTable.STATUS_AVAILABLE.equalsIgnoreCase(status)) {
            applyColors(badge, R.color.statusSuccess, R.color.statusSuccessBg);
        } else if (RestaurantTable.STATUS_OCCUPIED.equalsIgnoreCase(status)) {
            applyColors(badge, R.color.statusError, R.color.statusErrorBg);
        } else {
            applyColors(badge, R.color.statusWarning, R.color.statusWarningBg);
        }
    }

    public static void applyColors(@NonNull TextView badge, @ColorRes int textColorRes, @ColorRes int bgColorRes) {
        Context ctx = badge.getContext();
        badge.setTextColor(ContextCompat.getColor(ctx, textColorRes));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(16f);
        bg.setColor(ContextCompat.getColor(ctx, bgColorRes));
        badge.setBackground(bg);
    }
}
