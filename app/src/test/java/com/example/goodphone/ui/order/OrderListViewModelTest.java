package com.example.goodphone.ui.order;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.repo.OrderRepository;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OrderListViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private CustomerOrdersViewModel orders;

    @Before
    public void setUp() throws Exception {
        backend.signIn("customer");
        orders = new CustomerOrdersViewModel(new OrderRepository(backend.api), backend.sessions);
        backend.answer(200, page(order("o1", "GP-1")));
        orders.refresh();
        assertTrue(backend.request().getPath().contains("group=active"));
    }

    @Test
    public void anotherTabAsksForItsOwnOrders() throws Exception {
        backend.answer(200, page(""));
        orders.open(OrderGroup.CANCELLED);
        assertTrue(backend.request().getPath().contains("group=cancelled"));
        assertTrue(orders.items().getValue().data.isEmpty());
        orders.open(OrderGroup.CANCELLED);
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void cancellingNamesTheOrderAndReloads() throws Exception {
        backend.answer(200, order("o1", "GP-1"));
        backend.answer(200, page(""));
        orders.cancel(first(), "Đổi ý, không mua nữa");
        assertTrue(backend.request().getPath().endsWith("/orders/o1/cancel"));
        assertEquals((Integer) R.string.order_cancelled, orders.message().getValue().take());
        assertTrue(orders.items().getValue().data.isEmpty());
    }

    @Test
    public void anOrderThatMovedOnIsLoadedAgain() {
        backend.answerError(409, "INVALID_STATUS_CHANGE");
        backend.answer(200, page(""));
        orders.cancel(first(), "Đổi ý, không mua nữa");
        assertEquals((Integer) R.string.error_invalid_status_change,
                orders.message().getValue().take());
        assertTrue(orders.items().getValue().data.isEmpty());
    }

    @Test
    public void anOrderPushedOntoTheNextPageIsShownOnce() {
        backend.answer(200, page(order("o1", "GP-1")).replace("\"totalPages\":1", "\"totalPages\":2"));
        orders.refresh();
        backend.answer(200, page(order("o1", "GP-1") + "," + order("o0", "GP-0")));
        orders.loadMore();
        assertEquals(2, orders.items().getValue().data.size());
        assertEquals("o0", orders.items().getValue().data.get(1).id);
    }

    @Test
    public void pullingTheListEndsWithTheAnswerEvenAFailedOne() {
        List<Boolean> seen = new ArrayList<>();
        orders.pulled().observeForever(seen::add);
        backend.answer(200, page(order("o2", "GP-2")));
        orders.pull();
        assertEquals("o2", first().id);
        backend.answerError(500, "INTERNAL");
        orders.pull();
        assertEquals("o2", first().id);
        assertEquals(Arrays.asList(false, true, false, true, false), seen);
    }

    private Order first() {
        return orders.items().getValue().data.get(0);
    }

    private static String page(String items) {
        return "{\"items\":[" + items + "],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}";
    }

    private static String order(String id, String code) {
        return "{\"id\":\"" + id + "\",\"code\":\"" + code + "\",\"status\":\"pending\","
                + "\"itemCount\":1,\"total\":31000,\"allowedActions\":[\"cancel\"]}";
    }
}
