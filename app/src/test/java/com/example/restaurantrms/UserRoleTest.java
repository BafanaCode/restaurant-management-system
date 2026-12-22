package com.example.restaurantrms;

import com.example.restaurantrms.core.constants.UserRole;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UserRoleTest {

    @Test
    public void roleClassification_isAccurate() {
        assertEquals(UserRole.MANAGER, UserRole.fromString(" Manager "));
        assertEquals(UserRole.CUSTOMER, UserRole.fromString(null));
        assertEquals(UserRole.CUSTOMER, UserRole.fromString("unknown"));

        assertFalse(UserRole.CUSTOMER.isStaff());
        assertTrue(UserRole.WAITER.isStaff());
        assertTrue(UserRole.CHEF.isStaff());
        assertTrue(UserRole.MANAGER.isManagement());
        assertTrue(UserRole.ADMIN.isManagement());
        assertFalse(UserRole.WAITER.isManagement());
    }
}
