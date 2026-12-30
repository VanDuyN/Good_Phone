package com.example.goodphone.ui.chat;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.databinding.ActivityChatBinding;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** A customer's chat with the shop. The customer and staff see the same screen. */
@AndroidEntryPoint
public class ChatActivity extends AppCompatActivity {
    private static final int MESSAGES_AHEAD = 6;

    private ActivityChatBinding binding;
    private ChatViewModel viewModel;
    private ChatMessageAdapter adapter;
    private LinearLayoutManager layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        adapter = new ChatMessageAdapter(viewModel.isStaff());
        String name = viewModel.customerName();
        if (name == null) {
            binding.titleBar.tvTitle.setText(R.string.chat_title);
        } else {
            binding.titleBar.tvTitle.setText(name);
        }
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        layout = new LinearLayoutManager(this);
        layout.setStackFromEnd(true);
        binding.messageList.setLayoutManager(layout);
        binding.messageList.setAdapter(adapter);
        binding.messageList.addOnScrollListener(new OlderMessages());
        binding.tvNotice.setOnClickListener(view -> viewModel.retry());
        binding.btnSend.setOnClickListener(
                view -> viewModel.send(binding.edtMessage.getText().toString()));

        viewModel.messages().observe(this, this::show);
        viewModel.notice().observe(this, this::showNotice);
        viewModel.sent().observe(this, this::clear);
        viewModel.busy().observe(this, busy -> binding.btnSend.setEnabled(!busy));
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.start();
    }

    @Override
    protected void onStop() {
        viewModel.stop();
        super.onStop();
    }

    private void show(UiState<List<ChatMessage>> loaded) {
        List<ChatMessage> messages = loaded.data;
        if (loaded.isLoading()) {
            binding.chatState.showLoading();
        } else if (loaded.error != null) {
            binding.chatState.showError(loaded.error, viewModel::load);
        } else if (messages == null || messages.isEmpty()) {
            binding.chatState.showEmpty(viewModel.isStaff()
                    ? R.string.chat_empty_staff : R.string.chat_empty);
        } else {
            binding.chatState.hide();
            submit(messages);
        }
    }

    /** Follows new messages, unless the reader has scrolled up to older ones. */
    private void submit(List<ChatMessage> messages) {
        int last = messages.size() - 1;
        int shown = adapter.getItemCount();
        boolean isNew = shown == 0
                || adapter.getCurrentList().get(shown - 1).id != messages.get(last).id;
        boolean follow = isNew && (adapter.isOwn(messages.get(last))
                || !binding.messageList.canScrollVertically(1));
        adapter.submitList(messages, () -> {
            if (follow) {
                binding.messageList.scrollToPosition(last);
            }
        });
    }

    private void showNotice(@Nullable Integer text) {
        binding.tvNotice.setVisibility(text == null ? View.GONE : View.VISIBLE);
        if (text != null) {
            binding.tvNotice.setText(text);
        }
    }

    /** Takes the sent text out of the field and leaves what was typed since. */
    private void clear(Event<String> sent) {
        String typed = sent.take();
        String now = binding.edtMessage.getText().toString();
        if (typed != null && now.startsWith(typed)) {
            binding.edtMessage.setText(now.substring(typed.length()));
            binding.edtMessage.setSelection(binding.edtMessage.length());
        }
    }

    private class OlderMessages extends RecyclerView.OnScrollListener {
        @Override
        public void onScrollStateChanged(@NonNull RecyclerView list, int state) {
            if (state == RecyclerView.SCROLL_STATE_DRAGGING) {
                viewModel.allowRetry();
            }
        }

        /** Also runs after a layout, so a history shorter than the screen is continued. */
        @Override
        public void onScrolled(@NonNull RecyclerView list, int dx, int dy) {
            if (adapter.getItemCount() > 0
                    && layout.findFirstVisibleItemPosition() < MESSAGES_AHEAD) {
                // Not allowed to change the list from inside a scroll callback.
                list.post(viewModel::loadOlder);
            }
        }
    }
}
