package com.example.restaurantrms.core.common;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/**
 * Pure-Java input validation helpers shared across ViewModels and tests.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private InputValidator() {}

    public static boolean isNotBlank(@Nullable String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidEmail(@Nullable String email) {
        if (!isNotBlank(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Requires at least 6 characters, 1 uppercase letter, and 1 digit.
     */
    public static boolean isValidPassword(@Nullable String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasDigit;
    }

    @Nullable
    public static Integer parsePositiveInt(@Nullable String raw) {
        if (!isNotBlank(raw)) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    public static Integer parseNonNegativeInt(@Nullable String raw) {
        if (!isNotBlank(raw)) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value >= 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    public static Double parsePositiveDouble(@Nullable String raw) {
        if (!isNotBlank(raw)) {
            return null;
        }
        try {
            double value = Double.parseDouble(raw.trim());
            return value > 0.0 && !Double.isNaN(value) && !Double.isInfinite(value) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
