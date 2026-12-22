package com.example.restaurantrms.core.common;

import androidx.annotation.NonNull;

import com.example.restaurantrms.data.models.OrderItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Pure-Java financial calculation engine for restaurant orders.
 * Uses BigDecimal rounding to prevent floating-point drift.
 */
public final class OrderCalculator {

    public static final double DEFAULT_TAX_RATE = 0.15; // 15% VAT (South Africa)

    private OrderCalculator() {}

    public static final class Totals {
        public final double subtotal;
        public final double discountAmount;
        public final double taxAmount;
        public final double total;

        public Totals(double subtotal, double discountAmount, double taxAmount, double total) {
            this.subtotal = subtotal;
            this.discountAmount = discountAmount;
            this.taxAmount = taxAmount;
            this.total = total;
        }
    }

    @NonNull
    public static Totals calculate(@NonNull List<OrderItem> items, double taxRate, double discountPercent) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item == null || item.getQuantity() <= 0 || item.getUnitPrice() < 0) {
                continue;
            }
            BigDecimal line = BigDecimal.valueOf(item.getUnitPrice())
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(line);
        }
        subtotal = round(subtotal);

        double clampedDiscount = Math.max(0.0, Math.min(100.0, discountPercent));
        BigDecimal discount = round(
                subtotal.multiply(BigDecimal.valueOf(clampedDiscount))
                        .divide(BigDecimal.valueOf(100.0), 4, RoundingMode.HALF_UP)
        );

        BigDecimal taxable = subtotal.subtract(discount).max(BigDecimal.ZERO);
        double clampedTax = Math.max(0.0, taxRate);
        BigDecimal tax = round(taxable.multiply(BigDecimal.valueOf(clampedTax)));
        BigDecimal total = round(taxable.add(tax));

        return new Totals(
                subtotal.doubleValue(),
                discount.doubleValue(),
                tax.doubleValue(),
                total.doubleValue()
        );
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
