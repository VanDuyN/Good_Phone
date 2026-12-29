package com.example.goodphone.ui.order;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;

import java.util.Objects;

/** Order rows. The customer and the staff row share their view ids. */
class OrderAdapter extends ListAdapter<Order, OrderAdapter.Holder> {
    interface Listener {
        void onDetail(Order order);

        void onCancel(Order order);

        void onProceed(Order order);
    }

    private static final DiffUtil.ItemCallback<Order> DIFF = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order one, @NonNull Order other) {
            return one.id.equals(other.id);
        }

        /** Everything else about an order is fixed when it is placed. */
        @Override
        public boolean areContentsTheSame(@NonNull Order one, @NonNull Order other) {
            return Objects.equals(one.status, other.status)
                    && Objects.equals(one.allowedActions, other.allowedActions);
        }
    };

    private final int layout;
    private final boolean staff;
    private final Listener listener;

    OrderAdapter(@LayoutRes int layout, boolean staff, @NonNull Listener listener) {
        super(DIFF);
        this.layout = layout;
        this.staff = staff;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Order order = getItem(position);
        View row = holder.itemView;
        holder.set(R.id.tv_order_status, row.getResources().getString(
                R.string.order_status_line, row.getResources().getString(OrderTexts.status(order))));
        holder.set(R.id.tv_order_code,
                row.getResources().getString(R.string.order_code_line, order.code));
        holder.set(R.id.tv_order_date, row.getResources().getString(
                R.string.order_date_line, Timestamps.format(order.createdAt)));
        holder.set(R.id.tv_order_item_count, String.valueOf(order.itemCount));
        holder.set(R.id.tv_order_total, Money.format(order.total));

        Button cancel = row.findViewById(R.id.btn_order_cancel);
        Button proceed = row.findViewById(R.id.btn_order_proceed);
        enable(cancel, order.allows(Order.ACTION_CANCEL));
        enable(proceed, order.allows(staff ? Order.ACTION_ADVANCE
                : Order.ACTION_CONFIRM_RECEIVED));
        if (staff) {
            holder.set(R.id.tv_order_customer, order.isGuest
                    ? row.getResources().getString(R.string.order_guest_line, order.recipientName)
                    : order.recipientName);
            proceed.setText(OrderTexts.nextStep(order));
        }
        cancel.setOnClickListener(view -> listener.onCancel(order));
        proceed.setOnClickListener(view -> listener.onProceed(order));
        row.findViewById(R.id.btn_order_detail)
                .setOnClickListener(view -> listener.onDetail(order));
    }

    private static void enable(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setBackgroundResource(
                enabled ? R.drawable.bg_line_green : R.drawable.line_grey_light);
        button.setTextColor(ContextCompat.getColor(button.getContext(),
                enabled ? R.color.green_dark : R.color.black));
    }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View view) {
            super(view);
        }

        void set(int id, String value) {
            ((TextView) itemView.findViewById(id)).setText(value);
        }
    }
}
