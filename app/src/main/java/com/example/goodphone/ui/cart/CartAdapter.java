package com.example.goodphone.ui.cart;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.databinding.ItemCartBinding;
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
        return new Holder(ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemCartBinding binding;

        Holder(@NonNull ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CartLine line, CartSelection selection, Listener listener) {
            binding.tvNameProductCart.setText(line.product.name);
            if (line.available) {
                binding.tvPriceProductCart.setText(Money.format(line.product.price));
            } else if (line.product.isInStock()) {
                binding.tvPriceProductCart.setText(itemView.getResources()
                        .getString(R.string.cart_only_left, line.product.stock));
            } else {
                binding.tvPriceProductCart.setText(R.string.out_of_stock);
            }
            binding.tvQuantityProductCart.setText(String.valueOf(line.quantity));
            binding.imgProductCart.setContentDescription(line.product.name);
            ProductImages.load(binding.imgProductCart, line.product.imageUrl);

            binding.radioItemCart.setEnabled(line.available);
            binding.radioItemCart.setChecked(selection.contains(line.product.id));
            // A click listener reacts to the user only, not to setChecked above.
            binding.radioItemCart.setOnClickListener(view ->
                    listener.onTick(line, binding.radioItemCart.isChecked()));
            binding.btnCartPlus.setOnClickListener(view -> listener.onIncrease(line));
            binding.btnCartMinus.setOnClickListener(view -> listener.onDecrease(line));
            binding.btnDeleteProductCart.setOnClickListener(view -> listener.onRemove(line));
        }
    }
}
