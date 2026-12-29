package com.example.goodphone.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.ui.common.ProductImages;

import java.util.Objects;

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
                    return one.name.equals(other.name)
                            && Objects.equals(one.imageUrl, other.imageUrl);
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
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ProductSummary product = getItem(position);
        holder.name.setText(product.name);
        ProductImages.load(holder.image, product.imageUrl);
        holder.itemView.findViewById(R.id.layout_foreground)
                .setOnClickListener(view -> listener.onEdit(product));
        holder.itemView.findViewById(R.id.btn_Delete_SP)
                .setOnClickListener(view -> listener.onDelete(product));
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView name;
        private final ImageView image;

        Holder(@NonNull View view) {
            super(view);
            name = view.findViewById(R.id.tv_name);
            image = view.findViewById(R.id.item_image_view);
        }
    }
}
