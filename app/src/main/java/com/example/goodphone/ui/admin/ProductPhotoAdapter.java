package com.example.goodphone.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.data.model.Photo;
import com.example.goodphone.databinding.ItemProductPhotoBinding;
import com.example.goodphone.ui.common.ProductImages;

class ProductPhotoAdapter extends ListAdapter<Photo, ProductPhotoAdapter.Holder> {
    interface Listener {
        void onDelete(@NonNull Photo photo);
    }

    private static final DiffUtil.ItemCallback<Photo> DIFF = new DiffUtil.ItemCallback<Photo>() {
        @Override
        public boolean areItemsTheSame(@NonNull Photo one, @NonNull Photo other) {
            return one.id.equals(other.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Photo one, @NonNull Photo other) {
            return one.url.equals(other.url);
        }
    };

    private final Listener listener;

    ProductPhotoAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductPhotoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Photo photo = getItem(position);
        ProductImages.load(holder.binding.imgPhoto, photo.url);
        holder.binding.btnDeletePhoto.setOnClickListener(view -> listener.onDelete(photo));
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemProductPhotoBinding binding;

        Holder(@NonNull ItemProductPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
