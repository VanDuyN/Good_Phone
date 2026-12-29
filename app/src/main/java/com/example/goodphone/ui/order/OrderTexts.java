package com.example.goodphone.ui.order;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.domain.OrderStatus;
import com.example.goodphone.domain.Timestamps;

import java.util.ArrayList;
import java.util.List;

/** Words for order statuses. */
public final class OrderTexts {
    private OrderTexts() {
    }

    @StringRes
    public static int status(@NonNull Order order) {
        return order.returned == null ? status(order.status, order.cancelledBy)
                : returned(order.returned.status);
    }

    /** A return is the last thing that happens to an order, so it stands for its status. */
    @StringRes
    private static int returned(String status) {
        switch (status) {
            case "requested":
                return R.string.return_status_requested;
            case "accepted":
                return R.string.return_status_accepted;
            case "rejected":
                return R.string.return_status_rejected;
            case "refunded":
                return R.string.return_status_refunded;
            default:
                return R.string.order_unknown;
        }
    }

    @StringRes
    private static int status(String status, String cancelledBy) {
        switch (OrderStatus.of(status)) {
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
                return "customer".equals(cancelledBy)
                        ? R.string.order_cancelled_by_customer : R.string.order_cancelled_by_admin;
            default:
                return R.string.order_unknown;
        }
    }

    /** What happened to the order and who did it, one line per step. Empty for customers. */
    @NonNull
    public static String history(@NonNull Context context, @NonNull Order order) {
        List<String> lines = new ArrayList<>();
        if (order.history != null) {
            for (Order.Step step : order.history) {
                lines.add(line(context, step.at, status(step.status, order.cancelledBy),
                        person(context, step)));
            }
        }
        if (order.deliveryChange != null) {
            lines.add(line(context, order.deliveryChange.at, R.string.order_delivery_changed,
                    context.getString("admin".equals(order.deliveryChange.by)
                            ? R.string.order_by_shop : R.string.order_by_customer)));
        }
        return TextUtils.join("\n", lines);
    }

    private static String line(Context context, String at, @StringRes int what, String who) {
        String text = context.getString(R.string.order_history_line,
                Timestamps.format(at), context.getString(what));
        return who == null ? text : context.getString(R.string.order_history_by, text, who);
    }

    private static String person(Context context, Order.Step step) {
        if (step.by == null || step.name != null) {
            return step.name;
        }
        switch (step.by) {
            case "admin":
                return context.getString(R.string.order_by_shop);
            case "guest":
                return context.getString(R.string.order_by_guest);
            default:
                return context.getString(R.string.order_by_customer);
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
