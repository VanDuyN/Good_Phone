package com.example.goodphone.ui.product;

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
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ImageView image;
        private final TextView name;
        private final TextView price;
        private final TextView rating;
        private final TextView sold;

        Holder(@NonNull View view) {
            super(view);
            image = view.findViewById(R.id.img_Product_Item);
            name = view.findViewById(R.id.tv_Name_Product_Item);
            price = view.findViewById(R.id.tv_Price_Product_Item);
            rating = view.findViewById(R.id.tv_Rating_Item);
            sold = view.findViewById(R.id.tv_Sold_Item);
        }

        void bind(ProductSummary product) {
            name.setText(product.name);
            price.setText(Money.format(product.price));
            rating.setText(itemView.getResources().getString(R.string.rating_value, product.rating));
            sold.setText(itemView.getResources().getString(R.string.sold_count, product.sold));
            image.setContentDescription(product.name);
            ProductImages.load(image, product.imageUrl);
            itemView.setOnClickListener(view -> listener.onOpen(product));
        }
    }
}
