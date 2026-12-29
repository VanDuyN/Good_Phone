package com.example.goodphone.ui.order;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class OrderDetailViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final OrderRepository orders = mock(OrderRepository.class);
    private final AdminOrderRepository adminOrders = mock(AdminOrderRepository.class);
    private final SavedStateHandle args = new SavedStateHandle();

    @Test
    public void aCustomerSeesTheirOwnOrder() {
        Order order = new Order();
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1).onSuccess(order);
            return null;
        }).when(orders).get(eq("o1"), any());
        args.set(OrderDetailViewModel.ARG_ID, "o1");

        assertSame(order, open().order().getValue().data);
        verifyNoInteractions(adminOrders);
    }

    @Test
    public void staffUseTheStaffRoute() {
        args.set(OrderDetailViewModel.ARG_ID, "o1");
        args.set(OrderDetailViewModel.ARG_STAFF, true);

        open();
        verify(adminOrders).get(eq("o1"), any());
        verifyNoInteractions(orders);
    }

    @Test
    public void aGuestLooksTheOrderUpByCodeAndPhone() {
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(2)
                    .onError(new AppError(404, AppError.NOT_FOUND, null));
            return null;
        }).when(orders).lookup(eq("GP-1"), eq("0912345678"), any());
        args.set(OrderDetailViewModel.ARG_CODE, "GP-1");
        args.set(OrderDetailViewModel.ARG_PHONE, "0912345678");

        assertEquals(AppError.NOT_FOUND, open().order().getValue().error.code);
    }

    @Test
    public void aRefreshThatFailsKeepsTheOrderOnTheScreen() {
        Order order = new Order();
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1).onSuccess(order);
            return null;
        }).doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1)
                    .onError(new AppError(0, AppError.NETWORK, null));
            return null;
        }).when(orders).get(eq("o1"), any());
        args.set(OrderDetailViewModel.ARG_ID, "o1");
        OrderDetailViewModel viewModel = open();

        viewModel.refresh();

        assertSame(order, viewModel.order().getValue().data);
        assertNotNull(viewModel.message().getValue());
    }

    @Test
    public void aGuestCancelsWithTheCodeAndPhoneOfTheLookup() {
        Order cancelled = new Order();
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(3).onSuccess(cancelled);
            return null;
        }).when(orders).cancelAsGuest(eq("GP-1"), eq("0912345678"), eq("Đặt nhầm màu máy"), any());
        args.set(OrderDetailViewModel.ARG_CODE, "GP-1");
        args.set(OrderDetailViewModel.ARG_PHONE, "0912345678");
        OrderDetailViewModel viewModel = open();

        viewModel.cancelAsGuest("Đặt nhầm màu máy");

        assertSame(cancelled, viewModel.order().getValue().data);
        assertEquals(false, viewModel.busy().getValue());
        assertNotNull(viewModel.message().getValue());
    }

    @Test
    public void aReturnThatIsNoLongerPossibleLoadsTheOrderAgain() {
        args.set(OrderDetailViewModel.ARG_ID, "o1");
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1).onSuccess(new Order());
            return null;
        }).when(orders).get(eq("o1"), any());
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(2)
                    .onError(new AppError(409, AppError.RETURN_NOT_POSSIBLE, null));
            return null;
        }).when(orders).requestReturn(eq("o1"), eq("Màn hình nhấp nháy"), any());

        OrderDetailViewModel viewModel = open();
        viewModel.requestReturn("Màn hình nhấp nháy");

        assertEquals(R.string.error_return_not_possible,
                (int) viewModel.message().getValue().take());
        assertEquals(false, viewModel.busy().getValue());
        verify(orders, times(2)).get(eq("o1"), any());
    }

    @Test
    public void aRefreshAskedBeforeAChangeDoesNotUndoItOnTheScreen() {
        args.set(OrderDetailViewModel.ARG_ID, "o1");
        List<ResultCallback<Order>> answers = new ArrayList<>();
        doAnswer(call -> answers.add(call.getArgument(1))).when(orders).get(eq("o1"), any());
        Order changed = new Order();
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(2).onSuccess(changed);
            return null;
        }).when(orders).requestReturn(eq("o1"), eq("Màn hình nhấp nháy"), any());
        OrderDetailViewModel viewModel = open();
        answers.get(0).onSuccess(new Order());

        viewModel.refresh();
        viewModel.requestReturn("Màn hình nhấp nháy");
        answers.get(1).onSuccess(new Order());

        assertSame(changed, viewModel.order().getValue().data);
    }

    private OrderDetailViewModel open() {
        return new OrderDetailViewModel(orders, adminOrders, args);
    }
}
