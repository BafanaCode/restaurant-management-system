package com.example.restaurantrms.core.common;

import androidx.annotation.NonNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Centralized currency formatting utility.
 * Defaults to South African Rand (R) unless configured otherwise.
 */
public final class CurrencyFormatter {

    public static final String DEFAULT_SYMBOL = "R";

    private CurrencyFormatter() {}

    @NonNull
    public static String format(double amount) {
        return format(amount, DEFAULT_SYMBOL);
    }

    @NonNull
    public static String format(double amount, @NonNull String symbol) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        if (amount < 0) {
            return "-" + symbol + " " + df.format(Math.abs(amount));
        }
        return symbol + " " + df.format(amount);
    }
}
