package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class OrderFilterTest {
    /** 1 January 2027, 00:30 in Vietnam, while it is still 2026 in London. */
    private static final long NEW_YEAR = 1_798_738_200_000L;

    @Test
    public void withoutChoicesOnlyTheOrderIsSent() {
        assertEquals("{sort=newest}", sent(new OrderFilter(null)).toString());
    }

    @Test
    public void daysAreCountedInVietnamAndIncludeToday() {
        OrderFilter filter = new OrderFilter(null);
        assertEquals("2027-01-01",
                sent(filter.withPeriod(OrderFilter.Period.TODAY)).get("from"));
        assertEquals("2026-12-26",
                sent(filter.withPeriod(OrderFilter.Period.LAST_7_DAYS)).get("from"));
        assertEquals("2026-12-03",
                sent(filter.withPeriod(OrderFilter.Period.LAST_30_DAYS)).get("from"));
    }

    @Test
    public void choicesAddUp() {
        Map<String, String> sent = sent(new OrderFilter(null)
                .withBuyer(OrderFilter.Buyer.GUEST)
                .withSort(OrderFilter.Sort.HIGHEST_TOTAL)
                .withPeriod(OrderFilter.Period.TODAY));
        assertEquals("guest", sent.get("customer"));
        assertEquals("highest_total", sent.get("sort"));
        assertEquals("2027-01-01", sent.get("from"));
    }

    @Test
    public void theListOfOneCustomerStaysAboutThatCustomer() {
        assertEquals("c1", sent(new OrderFilter("c1").withSort(OrderFilter.Sort.OLDEST)
                .withBuyer(OrderFilter.Buyer.GUEST)).get("customer"));
    }

    @Test
    public void returnsAreAskedForByTheirStep() {
        assertEquals("requested", sent(new OrderFilter(null).withReturn("requested")
                .withPeriod(OrderFilter.Period.TODAY)).get("returnStatus"));
    }

    private static Map<String, String> sent(OrderFilter filter) {
        Map<String, String> parameters = new HashMap<>();
        filter.addTo(parameters, NEW_YEAR);
        return parameters;
    }
}
