package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SalesPeriodTest {
    /** 31 December 2026, 18:30 UTC: already the new year in Vietnam. */
    private static final long NEW_YEAR = 1_798_741_800_000L;
    /** 31 March 2028, noon in Vietnam; that year is a leap year. */
    private static final long END_OF_MARCH = 1_838_091_600_000L;

    @Test
    public void daysAreCountedInVietnam() {
        assertRange(SalesPeriod.THIS_MONTH, NEW_YEAR, "2027-01-01", "2027-01-01");
        assertRange(SalesPeriod.LAST_MONTH, NEW_YEAR, "2026-12-01", "2026-12-31");
        assertRange(SalesPeriod.THIS_YEAR, NEW_YEAR, "2027-01-01", "2027-01-01");
        assertRange(SalesPeriod.LAST_YEAR, NEW_YEAR, "2026-01-01", "2026-12-31");
    }

    @Test
    public void aShorterMonthBeforeALongOneIsWhole() {
        assertRange(SalesPeriod.LAST_MONTH, END_OF_MARCH, "2028-02-01", "2028-02-29");
        assertRange(SalesPeriod.LAST_90_DAYS, END_OF_MARCH, "2028-01-02", "2028-03-31");
    }

    private static void assertRange(SalesPeriod period, long now, String from, String to) {
        assertEquals(from, period.from(now));
        assertEquals(to, period.to(now));
    }
}
