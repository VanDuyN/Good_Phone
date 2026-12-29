package com.example.goodphone.ui.order;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.data.model.OrderItem;
import com.example.goodphone.databinding.ItemCheckoutProductBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

/** The products of an order, at the binding.tvPriceProductPayment they were bought for. */
class OrderItemAdapter extends ListAdapter<OrderItem, OrderItemAdapter.Holder> {
    private static final DiffUtil.ItemCallback<OrderItem> DIFF =
            new DiffUtil.ItemCallback<OrderItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull OrderItem one, @NonNull OrderItem other) {
                    return one.productId.equals(other.productId);
                }

                @Override
                public boolean areContentsTheSame(@NonNull OrderItem one, @NonNull OrderItem other) {
                    return one.hasSameContent(other);
                }
            };

    OrderItemAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCheckoutProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        OrderItem item = getItem(position);
        holder.binding.tvNameProductPayment.setText(item.name);
        holder.binding.tvPriceProductPayment.setText(Money.format(item.unitPrice));
        holder.binding.tvQuantityProductPayment.setText(String.valueOf(item.quantity));
        holder.binding.imgProductPayment.setContentDescription(item.name);
        ProductImages.load(holder.binding.imgProductPayment, item.imageUrl);
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemCheckoutProductBinding binding;

        Holder(@NonNull ItemCheckoutProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
