package com.example.restaurantrms;

import com.example.restaurantrms.core.common.CurrencyFormatter;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CurrencyFormatterTest {

    @Test
    public void format_defaultsToSouthAfricanRand() {
        assertEquals("R 0.00", CurrencyFormatter.format(0.0));
        assertEquals("R 125.50", CurrencyFormatter.format(125.5));
        assertEquals("R 1 250.00", CurrencyFormatter.format(1250.0));
        assertEquals("-R 45.00", CurrencyFormatter.format(-45.0));
    }
}
