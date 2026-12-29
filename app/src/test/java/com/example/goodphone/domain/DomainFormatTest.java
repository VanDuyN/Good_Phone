package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.TimeZone;

public class DomainFormatTest {
    @Test
    public void money() {
        assertEquals("0\u00a0₫", Money.format(0));
        assertEquals("30.000\u00a0₫", Money.format(30_000));
        assertEquals("8.990.000\u00a0₫", Money.format(8_990_000));
        assertEquals("100.000.000.000\u00a0₫", Money.format(100_000_000_000L));
    }

    @Test
    public void timestampsAreShownInTheGivenZone() {
        TimeZone vietnam = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
        assertEquals("29/12/2026 23:45", Timestamps.format("2026-12-29T16:45:00.000Z", vietnam));
        assertEquals("30/12/2026 00:00", Timestamps.format("2026-12-29T17:00:00.000Z", vietnam));
        assertEquals("", Timestamps.format(null, vietnam));
        assertEquals("", Timestamps.format("yesterday", vietnam));
    }

    @Test
    public void unknownStatusDoesNotCrash() {
        assertEquals(OrderStatus.SHIPPING, OrderStatus.of("shipping"));
        assertEquals(OrderStatus.UNKNOWN, OrderStatus.of("returned"));
        assertEquals(OrderStatus.UNKNOWN, OrderStatus.of(""));
        assertEquals(OrderStatus.UNKNOWN, OrderStatus.of(null));
    }

    @Test
    public void quantity() {
        assertEquals(10, QuantityRules.max(true, 25));
        assertEquals(5, QuantityRules.max(false, 25));
        assertEquals(3, QuantityRules.max(true, 3));
        assertEquals(0, QuantityRules.max(true, 0));
        assertEquals(7, QuantityRules.parse(" 7 "));
        assertEquals(0, QuantityRules.parse(""));
        assertEquals(0, QuantityRules.parse("-2"));
        assertEquals(0, QuantityRules.parse("99999999999"));
        assertEquals(0, QuantityRules.parse(null));
    }
}
