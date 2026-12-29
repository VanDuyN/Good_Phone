package com.example.goodphone.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.databinding.ItemAdminProductBinding;
import com.example.goodphone.ui.common.ProductImages;

class AdminProductAdapter extends ListAdapter<ProductSummary, AdminProductAdapter.Holder> {
    interface Listener {
        void onEdit(ProductSummary product);

        void onDelete(ProductSummary product);
    }

    private static final DiffUtil.ItemCallback<ProductSummary> DIFF =
            new DiffUtil.ItemCallback<ProductSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull ProductSummary one,
                                               @NonNull ProductSummary other) {
                    return one.id.equals(other.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull ProductSummary one,
                                                  @NonNull ProductSummary other) {
                    return one.hasSameContent(other);
                }
            };

    private final Listener listener;

    AdminProductAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAdminProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ProductSummary product = getItem(position);
        holder.binding.tvName.setText(!product.isHidden ? product.name
                : holder.itemView.getResources().getString(R.string.product_hidden, product.name));
        ProductImages.load(holder.binding.itemImageView, product.imageUrl);
        holder.binding.layoutForeground.setOnClickListener(view -> listener.onEdit(product));
        holder.binding.btnDeleteSP.setContentDescription(holder.itemView.getResources()
                .getString(R.string.product_delete_item, product.name));
        holder.binding.btnDeleteSP.setOnClickListener(view -> listener.onDelete(product));
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemAdminProductBinding binding;

        Holder(@NonNull ItemAdminProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
