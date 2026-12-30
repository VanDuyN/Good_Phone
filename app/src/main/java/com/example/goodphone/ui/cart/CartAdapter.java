package com.example.goodphone.ui.cart;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.databinding.ItemCartBinding;
import com.example.goodphone.domain.CartSelection;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.ArrayList;
import java.util.List;

class CartAdapter extends ListAdapter<CartAdapter.Row, CartAdapter.Holder> {
    interface Listener {
        void onTick(CartLine line, boolean ticked);

        void onIncrease(CartLine line);

        void onDecrease(CartLine line);

        void onRemove(CartLine line);
    }

    /** A line together with its tick, so that the two are compared as one. */
    static final class Row {
        final CartLine line;
        final boolean ticked;

        Row(CartLine line, boolean ticked) {
            this.line = line;
            this.ticked = ticked;
        }
    }

    private static final DiffUtil.ItemCallback<Row> DIFF = new DiffUtil.ItemCallback<Row>() {
        @Override
        public boolean areItemsTheSame(@NonNull Row one, @NonNull Row other) {
            return one.line.product.id.equals(other.line.product.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Row one, @NonNull Row other) {
            return one.ticked == other.ticked && one.line.hasSameContent(other.line);
        }
    };

    private final Listener listener;

    CartAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    void show(@NonNull List<CartLine> lines, @NonNull CartSelection selection) {
        List<Row> rows = new ArrayList<>();
        for (CartLine line : lines) {
            rows.add(new Row(line, selection.contains(line.product.id)));
        }
        submitList(rows);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        Holder(@NonNull ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Row row, @NonNull Listener listener) {
            CartLine line = row.line;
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

            binding.radioItemCart.setContentDescription(itemView.getResources()
                    .getString(R.string.cart_select_item, line.product.name));
            binding.radioItemCart.setEnabled(line.available);
            binding.radioItemCart.setChecked(row.ticked);
            // A click listener reacts to the user only, not to setChecked above.
            binding.radioItemCart.setOnClickListener(view ->
                    listener.onTick(line, binding.radioItemCart.isChecked()));
            binding.btnCartPlus.setOnClickListener(view -> listener.onIncrease(line));
            binding.btnCartMinus.setOnClickListener(view -> listener.onDecrease(line));
            binding.btnDeleteProductCart.setContentDescription(itemView.getResources()
                    .getString(R.string.cart_remove, line.product.name));
            binding.btnDeleteProductCart.setOnClickListener(view -> listener.onRemove(line));
        }
    }
}
