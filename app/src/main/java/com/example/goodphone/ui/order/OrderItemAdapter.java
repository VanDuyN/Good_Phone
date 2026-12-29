package com.example.goodphone.ui.order;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.data.model.OrderItem;
import com.example.goodphone.databinding.ItemCheckoutProductBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.List;

/** The products of an order, at the binding.tvPriceProductPayment they were bought for. */
class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.Holder> {
    private final List<OrderItem> items;

    OrderItemAdapter(@NonNull List<OrderItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCheckoutProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        OrderItem item = items.get(position);
        holder.binding.tvNameProductPayment.setText(item.name);
        holder.binding.tvPriceProductPayment.setText(Money.format(item.unitPrice));
        holder.binding.tvQuantityProductPayment.setText(String.valueOf(item.quantity));
        holder.binding.imgProductPayment.setContentDescription(item.name);
        ProductImages.load(holder.binding.imgProductPayment, item.imageUrl);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemCheckoutProductBinding binding;

        Holder(@NonNull ItemCheckoutProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
