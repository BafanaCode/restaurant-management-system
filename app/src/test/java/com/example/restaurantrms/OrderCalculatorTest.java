package com.example.restaurantrms;

import com.example.restaurantrms.core.common.OrderCalculator;
import com.example.restaurantrms.data.models.OrderItem;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class OrderCalculatorTest {

    @Test
    public void calculate_emptyOrder_returnsZeros() {
        OrderCalculator.Totals totals = OrderCalculator.calculate(Collections.emptyList(), 0.15, 0.0);
        assertEquals(0.0, totals.subtotal, 0.001);
        assertEquals(0.0, totals.discountAmount, 0.001);
        assertEquals(0.0, totals.taxAmount, 0.001);
        assertEquals(0.0, totals.total, 0.001);
    }

    @Test
    public void calculate_multipleItemsWithVat_roundsCorrectly() {
        OrderItem burger = new OrderItem("1", "Burger", 120.00, 2, "");
        OrderItem soda = new OrderItem("2", "Soda", 35.50, 1, "");
        OrderCalculator.Totals totals = OrderCalculator.calculate(Arrays.asList(burger, soda), 0.15, 0.0);

        assertEquals(275.50, totals.subtotal, 0.001);
        assertEquals(0.0, totals.discountAmount, 0.001);
        assertEquals(41.33, totals.taxAmount, 0.001);
        assertEquals(316.83, totals.total, 0.001);
    }

    @Test
    public void calculate_withDiscount_appliesDiscountBeforeVat() {
        OrderItem steak = new OrderItem("1", "Steak", 200.00, 1, "");
        OrderCalculator.Totals totals = OrderCalculator.calculate(Collections.singletonList(steak), 0.15, 10.0);

        assertEquals(200.00, totals.subtotal, 0.001);
        assertEquals(20.00, totals.discountAmount, 0.001);
        assertEquals(27.00, totals.taxAmount, 0.001);
        assertEquals(207.00, totals.total, 0.001);
    }

    @Test
    public void calculate_ignoresInvalidQuantitiesAndNegativePrices() {
        OrderItem valid = new OrderItem("1", "Salad", 80.00, 1, "");
        OrderItem zeroQty = new OrderItem("2", "Water", 20.00, 0, "");
        OrderItem negPrice = new OrderItem("3", "Invalid", -10.00, 2, "");

        OrderCalculator.Totals totals = OrderCalculator.calculate(Arrays.asList(valid, zeroQty, negPrice), 0.15, 0.0);
        assertEquals(80.00, totals.subtotal, 0.001);
        assertEquals(12.00, totals.taxAmount, 0.001);
        assertEquals(92.00, totals.total, 0.001);
    }
}
