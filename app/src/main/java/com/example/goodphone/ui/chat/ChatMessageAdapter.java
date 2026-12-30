package com.example.goodphone.ui.chat;

import android.content.res.Resources;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.databinding.ItemChatMessageBinding;
import com.example.goodphone.domain.Timestamps;

/** Messages of one's own side stand at the end of the line, the others at its start. */
class ChatMessageAdapter extends ListAdapter<ChatMessage, ChatMessageAdapter.Holder> {
    private static final DiffUtil.ItemCallback<ChatMessage> DIFF =
            new DiffUtil.ItemCallback<ChatMessage>() {
                @Override
                public boolean areItemsTheSame(@NonNull ChatMessage one,
                                               @NonNull ChatMessage other) {
                    return one.id == other.id;
                }

                /** A message never changes once it is sent. */
                @Override
                public boolean areContentsTheSame(@NonNull ChatMessage one,
                                                  @NonNull ChatMessage other) {
                    return true;
                }
            };

    private final boolean forStaff;

    ChatMessageAdapter(boolean forStaff) {
        super(DIFF);
        this.forStaff = forStaff;
    }

    boolean isOwn(@NonNull ChatMessage message) {
        return message.isFromStaff() == forStaff;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemChatMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemChatMessageBinding binding;

        Holder(@NonNull ItemChatMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ChatMessage message) {
            Resources resources = itemView.getResources();
            boolean own = isOwn(message);
            int near = resources.getDimensionPixelSize(R.dimen.space_12);
            int far = resources.getDimensionPixelSize(R.dimen.space_50);
            binding.getRoot().setGravity(own ? Gravity.END : Gravity.START);
            binding.getRoot().setPaddingRelative(own ? far : near, binding.getRoot().getPaddingTop(),
                    own ? near : far, binding.getRoot().getPaddingBottom());
            binding.tvText.setBackgroundResource(
                    own ? R.drawable.shape_chat_own : R.drawable.shape_chat_other);
            binding.tvText.setText(message.text);
            binding.tvSent.setText(resources.getString(R.string.chat_sent_by,
                    resources.getString(writer(message)), Timestamps.format(message.createdAt)));
        }

        @StringRes
        private int writer(ChatMessage message) {
            if (message.isFromStaff()) {
                return R.string.chat_shop;
            }
            return forStaff ? R.string.chat_customer : R.string.chat_you;
        }
    }
}
