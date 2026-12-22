package com.example.restaurantrms;

import com.example.restaurantrms.core.common.InputValidator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class InputValidatorTest {

    @Test
    public void emailValidation_handlesValidAndInvalidEmails() {
        assertTrue(InputValidator.isValidEmail("chef@restaurant.co.za"));
        assertTrue(InputValidator.isValidEmail("  manager.one+pos@domain.com  "));
        assertFalse(InputValidator.isValidEmail(""));
        assertFalse(InputValidator.isValidEmail("not-an-email"));
        assertFalse(InputValidator.isValidEmail("user@domain"));
    }

    @Test
    public void passwordValidation_enforcesLengthUpperAndDigit() {
        assertTrue(InputValidator.isValidPassword("Pass123"));
        assertFalse(InputValidator.isValidPassword("pass123"));
        assertFalse(InputValidator.isValidPassword("Password"));
        assertFalse(InputValidator.isValidPassword("Pa1"));
        assertFalse(InputValidator.isValidPassword(null));
    }

    @Test
    public void numericParsers_rejectInvalidAndOutOfBoundsInputs() {
        assertEquals(Integer.valueOf(5), InputValidator.parsePositiveInt("5"));
        assertNull(InputValidator.parsePositiveInt("0"));
        assertNull(InputValidator.parsePositiveInt("-2"));
        assertNull(InputValidator.parsePositiveInt("abc"));

        assertEquals(Integer.valueOf(0), InputValidator.parseNonNegativeInt("0"));
        assertNull(InputValidator.parseNonNegativeInt("-1"));

        assertEquals(Double.valueOf(49.99), InputValidator.parsePositiveDouble("49.99"));
        assertNull(InputValidator.parsePositiveDouble("0.0"));
        assertNull(InputValidator.parsePositiveDouble("NaN"));
    }
}
