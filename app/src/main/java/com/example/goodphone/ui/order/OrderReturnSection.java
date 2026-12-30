package com.example.goodphone.ui.order;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ViewOrderReturnBinding;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.Choices;
import com.example.goodphone.ui.common.Dialogs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Sending an order back: how far it is, and the button of whoever has the next move. */
final class OrderReturnSection {
    private OrderReturnSection() {
    }

    static void show(@NonNull ViewOrderReturnBinding views, @NonNull Order order,
                     @NonNull OrderDetailViewModel viewModel) {
        Context context = views.getRoot().getContext();
        button(views.btnRequestReturn, order.allows(Order.ACTION_REQUEST_RETURN),
                () -> Dialogs.reason(context, R.string.return_request,
                        R.string.return_request_detail, viewModel::requestReturn));
        button(views.btnAcceptReturn, order.allows(Order.ACTION_ACCEPT_RETURN),
                () -> Dialogs.confirm(context, R.string.return_accept,
                        R.string.return_accept_detail, R.string.return_accept, viewModel::acceptReturn));
        button(views.btnRejectReturn, order.allows(Order.ACTION_REJECT_RETURN),
                () -> Dialogs.reason(context, R.string.return_reject,
                        R.string.return_reject_detail, viewModel::rejectReturn));
        button(views.btnRefundReturn, order.allows(Order.ACTION_REFUND_RETURN),
                () -> askRefund(context, viewModel));
        String progress = progress(context, order.returned);
        views.tvReturn.setText(progress);
        views.returnProgress.setVisibility(progress.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private static void button(Button button, boolean allowed, Runnable action) {
        button.setVisibility(allowed ? View.VISIBLE : View.GONE);
        button.setOnClickListener(view -> action.run());
    }

    /** It cannot be undone, so the choice is followed by a question. */
    private static void askRefund(Context context, OrderDetailViewModel viewModel) {
        Choices.ask(context, R.string.return_restock_title, Arrays.asList(true, false), null,
                restock -> restock ? R.string.return_restock_yes : R.string.return_restock_no,
                restock -> Dialogs.confirm(context, R.string.return_refund,
                        restock ? R.string.return_refund_restock_detail
                                : R.string.return_refund_detail,
                        R.string.return_refund, () -> viewModel.refundReturn(restock)));
    }

    /** One line per step; empty when nobody asked for a return. */
    @NonNull
    static String progress(@NonNull Context context, @Nullable Order.Return returned) {
        if (returned == null) {
            return "";
        }
        List<String> lines = new ArrayList<>();
        lines.add(step(context, returned.requestedAt, R.string.return_status_requested));
        lines.add(context.getString(R.string.return_reason, returned.reason));
        if (returned.decidedAt != null) {
            lines.add(step(context, returned.decidedAt, returned.answer == null
                    ? R.string.return_status_accepted : R.string.return_status_rejected));
        }
        if (returned.answer != null) {
            lines.add(context.getString(R.string.return_reason, returned.answer));
        }
        if (returned.refundedAt != null) {
            lines.add(step(context, returned.refundedAt, R.string.return_status_refunded));
        }
        return TextUtils.join("\n", lines);
    }

    private static String step(Context context, String at, @StringRes int what) {
        return context.getString(R.string.order_history_line,
                Timestamps.format(at), context.getString(what));
    }
}
