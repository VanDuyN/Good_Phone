package com.example.goodphone.ui.chat;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Chat;
import com.example.goodphone.databinding.ActivityChatListBinding;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** The customers who wrote to the shop, newest message first. */
@AndroidEntryPoint
public class ChatListActivity extends AppCompatActivity {
    private ActivityChatListBinding binding;
    private ChatListViewModel viewModel;
    private ChatAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ChatListViewModel.class);
        adapter = new ChatAdapter(chat -> Navigator.openCustomerChat(
                this, chat.customer.id, chat.customer.fullName()));
        binding.titleBar.tvTitle.setText(R.string.admin_chats);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.chatList.setLayoutManager(new LinearLayoutManager(this));
        binding.chatList.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.chatList.setAdapter(adapter);
        binding.chatList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);
        binding.cbUnread.setOnCheckedChangeListener(
                (box, checked) -> viewModel.showUnreadOnly(checked));

        viewModel.items().observe(this, this::show);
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

    /** Back from a chat, whose messages were read there. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    @Override
    protected void onStop() {
        viewModel.stop();
        super.onStop();
    }

    private void show(UiState<List<Chat>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.chatState.showLoading();
        } else if (loaded.error != null) {
            binding.chatState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.chatState.showEmpty(viewModel.isUnreadOnly()
                    ? R.string.chats_all_read : R.string.chats_empty);
        } else {
            binding.chatState.hide();
        }
    }
}
