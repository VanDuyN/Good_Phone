package com.example.goodphone.domain;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidatorsTest {
    @Test
    public void email() {
        for (String ok : new String[]{"a@b.co", "first.last@example.com", " a@example.com ",
                "a+tag@example.com.vn"}) {
            assertTrue(ok, Validators.isEmail(ok));
        }
        for (String bad : new String[]{null, "", "a", "a@", "@b.co", "a@b", "a b@c.com",
                "a..b@c.com", "a@-b.com"}) {
            assertFalse(String.valueOf(bad), Validators.isEmail(bad));
        }
    }

    @Test
    public void phone() {
        for (String ok : new String[]{"0912345678", "84912345678", "+84912345678", "0321234567",
                "0551234567"}) {
            assertTrue(ok, Validators.isPhone(ok));
        }
        for (String bad : new String[]{null, "", "912345678", "091234567", "09123456789",
                "0212345678", "+85912345678", "09123x5678"}) {
            assertFalse(String.valueOf(bad), Validators.isPhone(bad));
        }
    }

    @Test
    public void passwordKeepsItsSpaces() {
        assertFalse(Validators.isPassword("1234567"));
        assertTrue(Validators.isPassword("12345678"));
        assertTrue(Validators.isPassword("       8"));
        assertTrue(Validators.isPassword("x".repeat(50)));
        assertFalse(Validators.isPassword("x".repeat(51)));
        assertFalse(Validators.isPassword(null));
    }

    @Test
    public void lengthsAreMeasuredAfterTrimming() {
        assertFalse(Validators.isName("   "));
        assertTrue(Validators.isName(" An "));
        assertFalse(Validators.isName("x".repeat(31)));
        assertFalse(Validators.isCancelReason("  too short "));
        assertTrue(Validators.isCancelReason("changed my mind"));
    }
}
