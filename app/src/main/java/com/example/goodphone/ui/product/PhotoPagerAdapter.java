package com.example.goodphone.ui.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ItemPhotoPageBinding;
import com.example.goodphone.ui.common.ProductImages;

import java.util.Collections;
import java.util.List;

/** The photos of one product, one per page. A product without any gets a placeholder page. */
class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.Holder> {
    private List<String> photos = Collections.emptyList();
    private String productName;

    /** Pages change only when the photos do, so the page being looked at stays. */
    void show(@NonNull String name, @NonNull List<String> paths) {
        if (name.equals(productName) && paths.equals(photos)) {
            return;
        }
        notifyItemRangeRemoved(0, getItemCount());
        productName = name;
        photos = paths;
        notifyItemRangeInserted(0, getItemCount());
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemPhotoPageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ProductImages.load(holder.binding.imgPhoto, photos.isEmpty() ? null : photos.get(position));
        holder.binding.imgPhoto.setContentDescription(photos.size() < 2 ? productName
                : productName + ", " + holder.itemView.getResources().getString(
                        R.string.photos_description, position + 1, photos.size()));
    }

    @Override
    public int getItemCount() {
        return Math.max(1, photos.size());
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemPhotoPageBinding binding;

        Holder(@NonNull ItemPhotoPageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
