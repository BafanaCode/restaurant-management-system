package com.example.restaurantrms;

import com.example.restaurantrms.core.constants.OrderStatus;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class OrderStatusTest {

    @Test
    public void fromString_mapsLegacyReceivedToNew() {
        assertEquals(OrderStatus.NEW, OrderStatus.fromString("received"));
        assertEquals(OrderStatus.NEW, OrderStatus.fromString("new"));
        assertEquals(OrderStatus.PREPARING, OrderStatus.fromString("PREPARING"));
        assertEquals(OrderStatus.NEW, OrderStatus.fromString(null));
    }

    @Test
    public void canTransitionTo_enforcesLifecycleAndLocksTerminalStates() {
        assertTrue(OrderStatus.NEW.canTransitionTo(OrderStatus.PREPARING));
        assertTrue(OrderStatus.PREPARING.canTransitionTo(OrderStatus.READY));
        assertTrue(OrderStatus.READY.canTransitionTo(OrderStatus.SERVED));
        assertTrue(OrderStatus.SERVED.canTransitionTo(OrderStatus.COMPLETED));

        assertFalse(OrderStatus.NEW.canTransitionTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.COMPLETED.canTransitionTo(OrderStatus.NEW));
        assertFalse(OrderStatus.COMPLETED.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.CANCELLED.canTransitionTo(OrderStatus.PREPARING));
    }
}
