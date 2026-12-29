package com.example.goodphone.ui.checkout;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.databinding.ItemCheckoutProductBinding;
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
        return new Holder(ItemCheckoutProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CartLine line = lines.get(position);
        holder.binding.tvNameProductPayment.setText(line.product.name);
        if (line.available) {
            holder.binding.tvPriceProductPayment.setText(Money.format(line.product.price));
        } else {
            holder.binding.tvPriceProductPayment.setText(line.product.isInStock()
                    ? holder.itemView.getResources()
                            .getString(R.string.cart_only_left, line.product.stock)
                    : holder.itemView.getResources().getString(R.string.out_of_stock));
        }
        holder.binding.tvQuantityProductPayment.setText(String.valueOf(line.quantity));
        holder.binding.imgProductPayment.setContentDescription(line.product.name);
        ProductImages.load(holder.binding.imgProductPayment, line.product.imageUrl);
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemCheckoutProductBinding binding;

        Holder(@NonNull ItemCheckoutProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
