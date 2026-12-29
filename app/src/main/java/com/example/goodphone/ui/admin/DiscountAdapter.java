package com.example.goodphone.ui.admin;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.databinding.ItemDiscountBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;

class DiscountAdapter extends ListAdapter<Discount, DiscountAdapter.Holder> {
    interface Listener {
        void onOpen(@NonNull Discount discount);

        void onToggle(@NonNull Discount discount);
    }

    private static final DiffUtil.ItemCallback<Discount> DIFF =
            new DiffUtil.ItemCallback<Discount>() {
                @Override
                public boolean areItemsTheSame(@NonNull Discount one, @NonNull Discount other) {
                    return one.code.equals(other.code);
                }

                @Override
                public boolean areContentsTheSame(@NonNull Discount one, @NonNull Discount other) {
                    return one.hasSameContent(other);
                }
            };

    private final Listener listener;

    DiscountAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemDiscountBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemDiscountBinding binding;
        private final Resources resources;

        Holder(@NonNull ItemDiscountBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.resources = itemView.getResources();
        }

        void bind(Discount discount) {
            binding.tvCode.setText(discount.isActive ? discount.code
                    : resources.getString(R.string.discount_code_stopped, discount.code));
            binding.tvValue.setText(valueOf(discount));
            binding.tvMinimum.setVisibility(discount.minSubtotal > 0 ? View.VISIBLE : View.GONE);
            binding.tvMinimum.setText(resources.getString(
                    R.string.discount_minimum, Money.format(discount.minSubtotal)));
            String days = daysOf(discount);
            binding.tvDays.setVisibility(days == null ? View.GONE : View.VISIBLE);
            binding.tvDays.setText(days);
            itemView.setOnClickListener(view -> listener.onOpen(discount));
            String uses = discount.maxUses == null
                    ? resources.getString(R.string.discount_used, discount.timesUsed)
                    : resources.getString(R.string.discount_used_of,
                            discount.timesUsed, discount.maxUses);
            binding.tvUses.setText(discount.oncePerCustomer
                    ? resources.getString(R.string.discount_used_once_each, uses) : uses);
            binding.btnToggle.setText(
                    discount.isActive ? R.string.discount_stop : R.string.discount_start);
            binding.btnToggle.setOnClickListener(view -> listener.onToggle(discount));
        }

        private String valueOf(Discount discount) {
            if (!Discount.PERCENT.equals(discount.kind)) {
                return resources.getString(
                        R.string.discount_amount_off, Money.format(discount.value));
            }
            return discount.maxAmount == null
                    ? resources.getString(R.string.discount_percent_off, discount.value)
                    : resources.getString(R.string.discount_percent_off_most,
                            discount.value, Money.format(discount.maxAmount));
        }

        @Nullable
        private String daysOf(Discount discount) {
            if (discount.startsOn == null && discount.endsOn == null) {
                return null;
            }
            if (discount.endsOn == null) {
                return resources.getString(
                        R.string.discount_from, Timestamps.day(discount.startsOn));
            }
            return discount.startsOn == null
                    ? resources.getString(R.string.discount_until, Timestamps.day(discount.endsOn))
                    : resources.getString(R.string.discount_between,
                            Timestamps.day(discount.startsOn), Timestamps.day(discount.endsOn));
        }
    }
}
