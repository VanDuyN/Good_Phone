package com.example.goodphone.ui.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.databinding.ItemProductEventBinding;

class ProductHistoryAdapter extends ListAdapter<ProductEvent, ProductHistoryAdapter.Holder> {
    private static final DiffUtil.ItemCallback<ProductEvent> DIFF =
            new DiffUtil.ItemCallback<ProductEvent>() {
                @Override
                public boolean areItemsTheSame(@NonNull ProductEvent one,
                                               @NonNull ProductEvent other) {
                    return one.at.equals(other.at) && one.action.equals(other.action);
                }

                /** What happened does not change afterwards. */
                @Override
                public boolean areContentsTheSame(@NonNull ProductEvent one,
                                                  @NonNull ProductEvent other) {
                    return true;
                }
            };

    ProductHistoryAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductEventBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final ItemProductEventBinding binding;

        Holder(@NonNull ItemProductEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ProductEvent event) {
            Context context = itemView.getContext();
            binding.tvWhat.setText(ProductEventTexts.what(context, event));
            binding.tvMoment.setText(ProductEventTexts.moment(context, event));
        }
    }
}
