package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.domain.OrderStatus;

/** Words for order statuses. */
public final class OrderTexts {
    private OrderTexts() {
    }

    @StringRes
    public static int status(@NonNull Order order) {
        switch (OrderStatus.of(order.status)) {
            case PENDING:
                return R.string.order_pending;
            case CONFIRMED:
                return R.string.order_confirmed;
            case SHIPPING:
                return R.string.order_shipping;
            case DELIVERED:
                return R.string.order_delivered;
            case COMPLETED:
                return R.string.order_completed;
            case CANCELLED:
                return "customer".equals(order.cancelledBy)
                        ? R.string.order_cancelled_by_customer : R.string.order_cancelled_by_admin;
            default:
                return R.string.order_unknown;
        }
    }

    /** The label of the button that moves an order on, for staff. */
    @StringRes
    public static int nextStep(@NonNull Order order) {
        switch (OrderStatus.of(order.status)) {
            case CONFIRMED:
                return R.string.order_action_ship;
            case SHIPPING:
                return R.string.order_action_deliver;
            default:
                return R.string.confirm;
        }
    }
}
