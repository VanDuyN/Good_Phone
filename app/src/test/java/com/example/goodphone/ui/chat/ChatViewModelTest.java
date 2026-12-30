package com.example.goodphone.ui.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.ChatMessages;
import com.example.goodphone.data.repo.ChatRepository;
import com.example.goodphone.data.repo.ChatStream;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ChatViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final ChatRepository chats = mock(ChatRepository.class);
    private final ChatStream stream = mock(ChatStream.class);
    private final SavedStateHandle state = new SavedStateHandle();
    /** Requests for messages that still wait for an answer. */
    private final Deque<ResultCallback<ChatMessages>> asked = new ArrayDeque<>();
    private final List<Integer> askedAfter = new ArrayList<>();
    private final List<String> sentIds = new ArrayList<>();
    private ResultCallback<ChatMessage> sending;

    @Before
    public void setUp() {
        when(chats.listen(anyBoolean(), any())).thenReturn(stream);
        doAnswer(call -> asked.add(call.getArgument(1))).when(chats).latest(any(), any());
        doAnswer(call -> asked.add(call.getArgument(2))).when(chats)
                .before(any(), anyInt(), any());
        doAnswer(call -> {
            askedAfter.add(call.getArgument(1));
            return asked.add(call.getArgument(2));
        }).when(chats).after(any(), anyInt(), any());
        doAnswer(call -> {
            sentIds.add(call.getArgument(2));
            sending = call.getArgument(3);
            return null;
        }).when(chats).send(any(), any(), any(), any());
    }

    @Test
    public void loadsTheHistoryAndAddsWhatArrives() {
        ChatViewModel viewModel = customer();
        viewModel.start();
        assertTrue(viewModel.messages().getValue().isLoading());
        answer(false, 1, 2);
        viewModel.onOpen();
        answer(false);
        viewModel.onMessage(message(3, "staff"));
        viewModel.onMessage(message(3, "staff"));

        assertEquals("[1, 2, 3]", shown(viewModel));
        verify(chats).listen(eq(false), any());
        verify(chats, never()).markRead(any(), anyInt(), any());
    }

    @Test
    public void asksForWhatWasSentDuringAnInterruption() {
        ChatViewModel viewModel = opened(customer(), 1, 2);
        viewModel.onMessage(message(3, "staff"));
        viewModel.onDown();
        assertEquals(Integer.valueOf(R.string.chat_reconnecting), viewModel.notice().getValue());

        viewModel.onOpen();
        assertNull(viewModel.notice().getValue());
        assertEquals(Integer.valueOf(3), askedAfter.get(askedAfter.size() - 1));
        // One arrives before the answer about those that were missed.
        viewModel.onMessage(message(9, "staff"));
        answer(true, 4, 5);
        assertEquals(Integer.valueOf(5), askedAfter.get(askedAfter.size() - 1));
        answer(false, 6, 9);
        assertEquals("[1, 2, 3, 4, 5, 6, 9]", shown(viewModel));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aGapThatCouldNotBeFilledIsNotForgotten() {
        ChatViewModel viewModel = opened(customer(), 1, 2);
        viewModel.onDown();
        viewModel.onOpen();
        asked.remove().onError(AppError.network());
        assertEquals(Integer.valueOf(R.string.chat_behind), viewModel.notice().getValue());
        // Neither a later message nor one's own says anything about the ones between.
        viewModel.onMessage(message(8, "staff"));
        send(viewModel, "Hi", 9);

        viewModel.retry();
        assertEquals(Integer.valueOf(2), askedAfter.get(askedAfter.size() - 1));
        answer(false, 5, 8, 9);
        assertEquals("[1, 2, 5, 8, 9]", shown(viewModel));
        assertNull(viewModel.notice().getValue());
        viewModel.onOpen();
        assertEquals(Integer.valueOf(9), askedAfter.get(askedAfter.size() - 1));
    }

    @Test
    public void anInterruptionWhileCatchingUpIsCaughtUpWithToo() {
        ChatViewModel viewModel = opened(customer(), 1);
        viewModel.onOpen();
        viewModel.onDown();
        viewModel.onOpen();
        assertEquals(1, asked.size());
        answer(false, 2);
        assertEquals(1, asked.size());
        assertEquals(Integer.valueOf(2), askedAfter.get(askedAfter.size() - 1));
    }

    @Test
    public void aLostConnectionFirstLoadsOnceItIsBack() {
        ChatViewModel viewModel = customer();
        viewModel.start();
        asked.remove().onError(AppError.network());
        assertEquals(AppError.NETWORK, viewModel.messages().getValue().error.code);
        viewModel.onOpen();
        answer(false, 1);
        assertEquals("[1]", shown(viewModel));
    }

    @Test
    public void listensOnlyWhileTheScreenIsVisible() {
        ChatViewModel viewModel = opened(customer(), 1);
        viewModel.start();
        verify(chats, times(1)).listen(anyBoolean(), any());
        viewModel.stop();
        verify(stream).close();
        viewModel.start();
        verify(chats, times(2)).listen(anyBoolean(), any());
        verify(chats, times(1)).latest(any(), any());
    }

    @Test
    public void aRefusedStreamIsOpenedAgainOnRequest() {
        ChatViewModel viewModel = opened(customer(), 1);
        viewModel.onRefused(new AppError(403, AppError.FORBIDDEN, null));
        assertEquals(Integer.valueOf(R.string.chat_behind), viewModel.notice().getValue());
        viewModel.retry();
        verify(chats, times(2)).listen(anyBoolean(), any());
    }

    @Test
    public void olderMessagesGoOnTopUntilNoneAreLeft() {
        ChatViewModel viewModel = customer();
        viewModel.start();
        answer(true, 5, 6);
        viewModel.loadOlder();
        viewModel.loadOlder();
        assertEquals(1, asked.size());
        asked.remove().onError(AppError.network());
        viewModel.loadOlder();
        assertTrue("Waits for the next gesture", asked.isEmpty());

        viewModel.allowRetry();
        viewModel.loadOlder();
        verify(chats, times(2)).before(any(), eq(5), any());
        answer(false, 3, 4);
        assertEquals("[3, 4, 5, 6]", shown(viewModel));
        viewModel.loadOlder();
        assertTrue(asked.isEmpty());
    }

    @Test
    public void theSameTextIsSentAgainUnderTheSameId() {
        ChatViewModel viewModel = opened(customer(), 1);
        viewModel.send("  ");
        assertTrue(sentIds.isEmpty());
        viewModel.send("Hi ");
        viewModel.send("Hi ");
        assertEquals("One at a time", 1, sentIds.size());
        sending.onError(AppError.network());
        assertNull(viewModel.sent().getValue());

        // The app was closed and opened again in between.
        ChatViewModel later = opened(new ChatViewModel(chats, state), 1);
        send(later, "Hi", 2);
        assertEquals(sentIds.get(0), sentIds.get(1));
        assertEquals("Hi", later.sent().getValue().take());
        assertEquals("[1, 2]", shown(later));

        send(later, "Hi", 3);
        assertNotEquals("A new message", sentIds.get(1), sentIds.get(2));
    }

    @Test
    public void anotherTextGetsAnotherId() {
        ChatViewModel viewModel = opened(customer(), 1);
        viewModel.send("Hi");
        sending.onError(AppError.network());
        viewModel.send("Hello");
        assertNotEquals(sentIds.get(0), sentIds.get(1));
    }

    @Test
    public void staffSeeOneCustomerAndMarkTheirMessagesRead() {
        List<ResultCallback<Void>> marked = new ArrayList<>();
        doAnswer(call -> marked.add(call.getArgument(2))).when(chats)
                .markRead(any(), anyInt(), any());
        state.set(ChatViewModel.ARG_CUSTOMER, "c1");
        ChatViewModel viewModel = new ChatViewModel(chats, state);
        viewModel.start();
        asked.remove().onSuccess(page(false, message(1, "customer"), message(2, "staff")));
        verify(chats).listen(eq(true), any());
        verify(chats).markRead(eq("c1"), eq(1), any());

        ChatMessage other = message(3, "customer");
        other.customerId = "c2";
        viewModel.onMessage(other);
        assertEquals("[1, 2]", shown(viewModel));

        viewModel.onMessage(message(4, "customer"));
        marked.get(0).onSuccess(null);
        verify(chats).markRead(eq("c1"), eq(4), any());
        marked.get(1).onError(AppError.network());

        // Not on the screen, so not read.
        viewModel.stop();
        viewModel.onMessage(message(5, "customer"));
        assertEquals(2, marked.size());
        viewModel.start();
        verify(chats).markRead(eq("c1"), eq(5), any());
    }

    private ChatViewModel customer() {
        return new ChatViewModel(chats, state);
    }

    private ChatViewModel opened(ChatViewModel viewModel, int... history) {
        viewModel.start();
        answer(false, history);
        viewModel.onOpen();
        answer(false);
        return viewModel;
    }

    private void send(ChatViewModel viewModel, String text, int id) {
        viewModel.send(text);
        sending.onSuccess(message(id, "customer"));
    }

    private void answer(boolean hasMore, int... ids) {
        ChatMessage[] found = new ChatMessage[ids.length];
        for (int i = 0; i < ids.length; i++) {
            found[i] = message(ids[i], "staff");
        }
        asked.remove().onSuccess(page(hasMore, found));
    }

    private static ChatMessages page(boolean hasMore, ChatMessage... found) {
        ChatMessages page = new ChatMessages();
        page.items = List.of(found);
        page.hasMore = hasMore;
        return page;
    }

    private static ChatMessage message(int id, String sender) {
        ChatMessage message = new ChatMessage();
        message.id = id;
        message.customerId = "c1";
        message.sender = sender;
        message.text = "Text " + id;
        return message;
    }

    private static String shown(ChatViewModel viewModel) {
        List<Integer> ids = new ArrayList<>();
        for (ChatMessage message : viewModel.messages().getValue().data) {
            ids.add(message.id);
        }
        return ids.toString();
    }
}
