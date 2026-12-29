package com.example.goodphone.ui.common;

import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.TouchDelegate;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.databinding.ItemProductBinding;
import com.example.goodphone.domain.Money;

import java.util.Collections;
import java.util.List;
import java.util.Set;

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
                    return a.hasSameContent(b);
                }
            };

    /** Told when a product is tapped. */
    public interface Listener {
        void onOpen(@NonNull ProductSummary product);
    }

    /** Told when the heart of a product is tapped. */
    public interface HeartListener {
        void onHeart(@NonNull String productId);
    }

    private static final Object HEART = new Object();

    private final Listener listener;
    private HeartListener heartListener = productId -> { };
    private Set<String> favourites = Collections.emptySet();

    public ProductAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setHeartListener(@NonNull HeartListener heartListener) {
        this.heartListener = heartListener;
    }

    /** Changes the hearts only, without loading any picture again. */
    public void showFavourites(@NonNull Set<String> productIds) {
        if (!productIds.equals(favourites)) {
            favourites = productIds;
            notifyItemRangeChanged(0, getItemCount(), HEART);
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        RecyclerView.LayoutManager layout = ((RecyclerView) parent).getLayoutManager();
        if (layout != null && layout.canScrollVertically()) {
            // In a grid the column sets the width; a fixed one runs off narrow phones.
            binding.getRoot().getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        }
        return new Holder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position,
                                 @NonNull List<Object> changes) {
        if (changes.isEmpty()) {
            onBindViewHolder(holder, position);
        } else {
            holder.bindHeart(getItem(position));
        }
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        Holder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            itemView.addOnLayoutChangeListener((view, left, top, right, bottom,
                                                oldLeft, oldTop, oldRight, oldBottom) ->
                    enlargeHeart());
        }

        /** The heart is drawn small; the corner of the card around it counts as the heart too. */
        private void enlargeHeart() {
            Rect area = new Rect();
            binding.imgFavouriteItem.getDrawingRect(area);
            binding.getRoot().offsetDescendantRectToMyCoords(binding.imgFavouriteItem, area);
            int margin = itemView.getResources().getDimensionPixelSize(R.dimen.space_15);
            area.inset(-margin, -margin);
            itemView.setTouchDelegate(new TouchDelegate(area, binding.imgFavouriteItem));
        }

        void bindHeart(ProductSummary product) {
            Favourites.show(binding.imgFavouriteItem, favourites.contains(product.id));
            binding.imgFavouriteItem.setOnClickListener(view -> heartListener.onHeart(product.id));
        }

        void bind(ProductSummary product) {
            binding.tvNameProductItem.setText(product.name);
            binding.tvPriceProductItem.setText(Money.format(product.price));
            SalePrice.show(binding.tvOriginalPrice, product);
            binding.tvRatingItem.setText(itemView.getResources()
                    .getString(R.string.rating_value, product.rating));
            binding.tvSoldItem.setText(itemView.getResources()
                    .getString(R.string.sold_count, product.sold));
            binding.imgProductItem.setContentDescription(product.name);
            ProductImages.load(binding.imgProductItem, product.imageUrl);
            bindHeart(product);
            itemView.setOnClickListener(view -> listener.onOpen(product));
        }
    }
}
