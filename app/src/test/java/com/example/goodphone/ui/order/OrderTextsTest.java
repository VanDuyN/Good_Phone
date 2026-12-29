package com.example.goodphone.ui.order;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;

import com.example.goodphone.data.model.Order;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, qualifiers = "vi")
public class OrderTextsTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void historyNamesWhoeverIsKnown() {
        Order order = new Order();
        order.cancelledBy = "customer";
        order.history = Arrays.asList(step("pending", "guest", null),
                step("confirmed", "admin", "Lan"), step("cancelled", null, null));
        order.deliveryChange = new Order.DeliveryChange();
        order.deliveryChange.at = "2026-12-30T01:10:00.000Z";
        order.deliveryChange.by = "admin";

        String[] lines = OrderTexts.history(context, order).split("\n");

        assertEquals(4, lines.length);
        assertTrue(lines[0], lines[0].endsWith("Chờ xác nhận · Khách không có tài khoản"));
        assertTrue(lines[1], lines[1].endsWith(" · Lan"));
        assertTrue(lines[2], lines[2].endsWith("Khách hàng hủy"));
        assertTrue(lines[3], lines[3].endsWith("Sửa thông tin giao hàng · Cửa hàng"));
    }

    @Test
    public void customersGetNoHistory() {
        assertEquals("", OrderTexts.history(context, new Order()));
    }

    private static Order.Step step(String status, String by, String name) {
        Order.Step step = new Order.Step();
        step.status = status;
        step.at = "2026-12-30T01:00:00.000Z";
        step.by = by;
        step.name = name;
        return step;
    }
}
