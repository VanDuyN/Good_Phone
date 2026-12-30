package com.example.goodphone.ui.order;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ItemAdminOrderBinding;
import com.example.goodphone.databinding.ItemOrderBinding;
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

    private final boolean staff;
    private final Listener listener;

    OrderAdapter(boolean staff, @NonNull Listener listener) {
        super(DIFF);
        this.staff = staff;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return staff ? new Holder(ItemAdminOrderBinding.inflate(inflater, parent, false))
                : new Holder(ItemOrderBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Order order = getItem(position);
        Resources text = holder.itemView.getResources();
        holder.status.setText(text.getString(
                R.string.order_status_line, text.getString(OrderTexts.status(order))));
        holder.code.setText(text.getString(R.string.order_code_line, order.code));
        holder.date.setText(text.getString(
                R.string.order_date_line, Timestamps.format(order.createdAt)));
        holder.itemCount.setText(String.valueOf(order.itemCount));
        holder.total.setText(Money.format(order.total));

        enable(holder.cancel, order.allows(Order.ACTION_CANCEL));
        enable(holder.proceed, order.allows(staff ? Order.ACTION_ADVANCE
                : Order.ACTION_CONFIRM_RECEIVED));
        if (holder.customer != null) {
            holder.customer.setText(order.isGuest
                    ? text.getString(R.string.order_guest_line, order.recipientName)
                    : order.recipientName);
            holder.proceed.setText(OrderTexts.nextStep(order));
        }
        holder.cancel.setOnClickListener(view -> listener.onCancel(order));
        holder.proceed.setOnClickListener(view -> listener.onProceed(order));
        holder.detail.setOnClickListener(view -> listener.onDetail(order));
    }

    private static void enable(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setBackgroundResource(
                enabled ? R.drawable.bg_line_green : R.drawable.line_grey_light);
        button.setTextColor(ContextCompat.getColor(button.getContext(),
                enabled ? R.color.brand_action : R.color.black));
    }

    static class Holder extends RecyclerView.ViewHolder {
        /** Only in the staff's row. */
        @Nullable
        private final TextView customer;
        private final TextView status;
        private final TextView code;
        private final TextView date;
        private final TextView itemCount;
        private final TextView total;
        private final Button cancel;
        private final Button proceed;
        private final View detail;

        Holder(@NonNull ItemOrderBinding row) {
            super(row.getRoot());
            customer = null;
            status = row.tvOrderStatus;
            code = row.tvOrderCode;
            date = row.tvOrderDate;
            itemCount = row.tvOrderItemCount;
            total = row.tvOrderTotal;
            cancel = row.btnOrderCancel;
            proceed = row.btnOrderProceed;
            detail = row.btnOrderDetail;
        }

        Holder(@NonNull ItemAdminOrderBinding row) {
            super(row.getRoot());
            customer = row.tvOrderCustomer;
            status = row.tvOrderStatus;
            code = row.tvOrderCode;
            date = row.tvOrderDate;
            itemCount = row.tvOrderItemCount;
            total = row.tvOrderTotal;
            cancel = row.btnOrderCancel;
            proceed = row.btnOrderProceed;
            detail = row.btnOrderDetail;
        }
    }
}
