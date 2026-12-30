package com.example.goodphone.ui.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.model.Chat;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.ChatRepository;
import com.example.goodphone.data.repo.ChatStream;
import com.example.goodphone.data.result.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class ChatListViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final ChatRepository chats = mock(ChatRepository.class);
    private final ChatStream stream = mock(ChatStream.class);
    private final Deque<ResultCallback<Page<Chat>>> asked = new ArrayDeque<>();

    @Before
    public void setUp() {
        when(chats.listen(anyBoolean(), any())).thenReturn(stream);
        doAnswer(call -> asked.add(call.getArgument(2))).when(chats)
                .chats(anyBoolean(), anyInt(), any());
    }

    @Test
    public void manyMessagesAtOnceAskForTheListOnceMore() {
        ChatListViewModel viewModel = new ChatListViewModel(chats);
        viewModel.start();
        viewModel.onOpen();
        viewModel.onMessage(new ChatMessage());
        viewModel.onMessage(new ChatMessage());
        assertEquals(1, asked.size());

        asked.remove().onSuccess(page(1));
        assertEquals(1, asked.size());
        asked.remove().onSuccess(page(2));
        assertTrue(asked.isEmpty());
        assertEquals(2, viewModel.items().getValue().data.get(0).unreadCount);

        viewModel.onMessage(new ChatMessage());
        assertEquals(1, asked.size());
    }

    @Test
    public void showsUnreadChatsOnlyWhenAsked() {
        ChatListViewModel viewModel = new ChatListViewModel(chats);
        viewModel.showUnreadOnly(true);
        verify(chats).chats(eq(true), eq(1), any());
        assertTrue(viewModel.isUnreadOnly());
    }

    @Test
    public void stopsListeningWhenHidden() {
        ChatListViewModel viewModel = new ChatListViewModel(chats);
        viewModel.start();
        viewModel.start();
        verify(chats).listen(eq(true), any());
        viewModel.stop();
        verify(stream).close();
    }

    private static Page<Chat> page(int unread) {
        Chat chat = new Chat();
        chat.customer = new User();
        chat.customer.id = "c1";
        chat.lastMessage = new ChatMessage();
        chat.unreadCount = unread;
        Page<Chat> page = new Page<>();
        page.items = List.of(chat);
        return page;
    }
}
