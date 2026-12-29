package com.example.goodphone.ui.admin;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.databinding.ItemCustomerBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;

class CustomerAdapter extends ListAdapter<Customer, CustomerAdapter.Holder> {
    interface Listener {
        void onOpen(@NonNull Customer customer);

        void onToggleBlocked(@NonNull Customer customer);
    }

    private static final DiffUtil.ItemCallback<Customer> DIFF =
            new DiffUtil.ItemCallback<Customer>() {
                @Override
                public boolean areItemsTheSame(@NonNull Customer one, @NonNull Customer other) {
                    return one.id.equals(other.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull Customer one, @NonNull Customer other) {
                    return one.hasSameContent(other);
                }
            };

    private final Listener listener;

    CustomerAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCustomerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemCustomerBinding binding;

        Holder(@NonNull ItemCustomerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Customer customer) {
            Resources resources = itemView.getResources();
            binding.tvName.setText(!customer.isBlocked ? customer.fullName()
                    : resources.getString(R.string.customer_blocked, customer.fullName()));
            binding.tvEmail.setText(customer.email);
            binding.tvPhone.setText(customer.phone);
            binding.tvOrders.setText(
                    resources.getString(R.string.customer_orders, customer.orderCount));
            binding.tvSpent.setText(resources.getString(
                    R.string.customer_spent, Money.format(customer.totalSpent)));
            binding.tvSince.setText(resources.getString(
                    R.string.customer_since, Timestamps.format(customer.createdAt)));
            binding.btnBlock.setText(
                    customer.isBlocked ? R.string.customer_unblock : R.string.customer_block);
            binding.btnBlock.setOnClickListener(view -> listener.onToggleBlocked(customer));
            itemView.setOnClickListener(view -> listener.onOpen(customer));
        }
    }
}
