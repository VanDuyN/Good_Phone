package com.example.goodphone.ui.cart;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.domain.CartSelection;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.Collections;
import java.util.List;

class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {
    interface Listener {
        void onTick(CartLine line, boolean ticked);

        void onIncrease(CartLine line);

        void onDecrease(CartLine line);

        void onRemove(CartLine line);
    }

    private final CartSelection selection;
    private final Listener listener;
    private List<CartLine> lines = Collections.emptyList();

    CartAdapter(@NonNull CartSelection selection, @NonNull Listener listener) {
        this.selection = selection;
        this.listener = listener;
    }

    /** A cart holds a handful of lines, so rebinding all of them costs nothing noticeable. */
    @SuppressLint("NotifyDataSetChanged")
    void show(@NonNull List<CartLine> newLines) {
        lines = newLines;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(lines.get(position), selection, listener);
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final CheckBox tick;
        private final ImageView image;
        private final TextView name;
        private final TextView price;
        private final TextView quantity;

        Holder(@NonNull View view) {
            super(view);
            tick = view.findViewById(R.id.radio_item_cart);
            image = view.findViewById(R.id.img_Product_Cart);
            name = view.findViewById(R.id.tv_Name_Product_Cart);
            price = view.findViewById(R.id.tv_Price_Product_Cart);
            quantity = view.findViewById(R.id.tv_Quantity_Product_Cart);
        }

        void bind(CartLine line, CartSelection selection, Listener listener) {
            name.setText(line.product.name);
            if (line.available) {
                price.setText(Money.format(line.product.price));
            } else if (line.product.isInStock()) {
                price.setText(itemView.getResources()
                        .getString(R.string.cart_only_left, line.product.stock));
            } else {
                price.setText(R.string.out_of_stock);
            }
            quantity.setText(String.valueOf(line.quantity));
            image.setContentDescription(line.product.name);
            ProductImages.load(image, line.product.imageUrl);

            tick.setEnabled(line.available);
            tick.setChecked(selection.contains(line.product.id));
            // A click listener reacts to the user only, not to setChecked above.
            tick.setOnClickListener(view -> listener.onTick(line, tick.isChecked()));
            itemView.findViewById(R.id.btn_cart_plus)
                    .setOnClickListener(view -> listener.onIncrease(line));
            itemView.findViewById(R.id.btn_cart_minus)
                    .setOnClickListener(view -> listener.onDecrease(line));
            itemView.findViewById(R.id.btn_Delete_Product_Cart)
                    .setOnClickListener(view -> listener.onRemove(line));
        }
    }
}
