package com.example.goodphone.ui.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.databinding.ItemProductBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.ProductImages;

import java.util.Objects;

/** Product cards, used by the home sections and by the product list. */
public class ProductAdapter extends ListAdapter<ProductSummary, ProductAdapter.Holder> {
    private static final DiffUtil.ItemCallback<ProductSummary> DIFF =
            new DiffUtil.ItemCallback<ProductSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull ProductSummary a,
                                               @NonNull ProductSummary b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull ProductSummary a,
                                                  @NonNull ProductSummary b) {
                    return a.price == b.price && a.sold == b.sold && a.rating == b.rating
                            && Objects.equals(a.name, b.name)
                            && Objects.equals(a.imageUrl, b.imageUrl);
                }
            };

    /** Told when a product is tapped. */
    public interface Listener {
        void onOpen(@NonNull ProductSummary product);
    }

    private final Listener listener;

    public ProductAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        Holder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ProductSummary product) {
            binding.tvNameProductItem.setText(product.name);
            binding.tvPriceProductItem.setText(Money.format(product.price));
            binding.tvRatingItem.setText(itemView.getResources()
                    .getString(R.string.rating_value, product.rating));
            binding.tvSoldItem.setText(itemView.getResources()
                    .getString(R.string.sold_count, product.sold));
            binding.imgProductItem.setContentDescription(product.name);
            ProductImages.load(binding.imgProductItem, product.imageUrl);
            itemView.setOnClickListener(view -> listener.onOpen(product));
        }
    }
}
