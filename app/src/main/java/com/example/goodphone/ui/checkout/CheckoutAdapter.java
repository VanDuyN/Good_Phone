package com.example.goodphone.ui.checkout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.List;

/** The lines of a quote. */
class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.Holder> {
    private final List<CartLine> lines;

    CheckoutAdapter(@NonNull List<CartLine> lines) {
        this.lines = lines;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkout_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CartLine line = lines.get(position);
        holder.name.setText(line.product.name);
        if (line.available) {
            holder.price.setText(Money.format(line.product.price));
        } else {
            holder.price.setText(line.product.isInStock()
                    ? holder.itemView.getResources()
                            .getString(R.string.cart_only_left, line.product.stock)
                    : holder.itemView.getResources().getString(R.string.out_of_stock));
        }
        holder.quantity.setText(String.valueOf(line.quantity));
        holder.image.setContentDescription(line.product.name);
        ProductImages.load(holder.image, line.product.imageUrl);
    }

    @Override
    public int getItemCount() {
        return lines.size();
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
