package com.example.goodphone.ui.order;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.OrderItem;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.List;

/** The products of an order, at the price they were bought for. */
class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.Holder> {
    private final List<OrderItem> items;

    OrderItemAdapter(@NonNull List<OrderItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkout_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        OrderItem item = items.get(position);
        holder.name.setText(item.name);
        holder.price.setText(Money.format(item.unitPrice));
        holder.quantity.setText(String.valueOf(item.quantity));
        holder.image.setContentDescription(item.name);
        ProductImages.load(holder.image, item.imageUrl);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ImageView image;
        private final TextView name;
        private final TextView price;
        private final TextView quantity;

        Holder(@NonNull View view) {
            super(view);
            image = view.findViewById(R.id.img_Product_Payment);
            name = view.findViewById(R.id.tv_Name_Product_Payment);
            price = view.findViewById(R.id.tv_Price_Product_Payment);
            quantity = view.findViewById(R.id.tv_Quantity_Product_Payment);
        }
    }
}
