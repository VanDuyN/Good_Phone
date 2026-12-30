package com.example.goodphone.ui.chat;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Chat;
import com.example.goodphone.databinding.ItemChatBinding;
import com.example.goodphone.domain.Timestamps;

class ChatAdapter extends ListAdapter<Chat, ChatAdapter.Holder> {
    interface Listener {
        void onOpen(@NonNull Chat chat);
    }

    private static final DiffUtil.ItemCallback<Chat> DIFF = new DiffUtil.ItemCallback<Chat>() {
        @Override
        public boolean areItemsTheSame(@NonNull Chat one, @NonNull Chat other) {
            return one.customer.id.equals(other.customer.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Chat one, @NonNull Chat other) {
            return one.hasSameContent(other);
        }
    };

    private final Listener listener;

    ChatAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemChatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemChatBinding binding;

        Holder(@NonNull ItemChatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Chat chat) {
            Resources resources = itemView.getResources();
            binding.tvName.setText(chat.customer.fullName());
            binding.tvLastMessage.setText(!chat.lastMessage.isFromStaff() ? chat.lastMessage.text
                    : resources.getString(R.string.chat_shop_wrote, chat.lastMessage.text));
            binding.tvTime.setText(Timestamps.format(chat.lastMessage.createdAt));
            binding.tvUnread.setVisibility(chat.unreadCount > 0 ? View.VISIBLE : View.GONE);
            binding.tvUnread.setText(
                    resources.getString(R.string.chat_unread_count, chat.unreadCount));
            itemView.setOnClickListener(view -> listener.onOpen(chat));
        }
    }
}
