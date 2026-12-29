package com.example.goodphone.ui.order;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.CheckoutForm;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class DeliveryEditViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final OrderRepository orders = mock(OrderRepository.class);
    private final AdminOrderRepository adminOrders = mock(AdminOrderRepository.class);
    private final SavedStateHandle args = new SavedStateHandle();
    private final ArgumentCaptor<Delivery> sent = ArgumentCaptor.forClass(Delivery.class);
    private final Order order = new Order();

    @Before
    public void openOrder() {
        order.shippingAddress = Address.of("S", "W", "D");
        order.shippingAddress.city = "Hà Nội";
        args.set(OrderDetailViewModel.ARG_ID, "o1");
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1).onSuccess(order);
            return null;
        }).when(orders).get(eq("o1"), any());
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(1).onSuccess(order);
            return null;
        }).when(adminOrders).get(eq("o1"), any());
    }

    @Test
    public void theCustomerSendsEveryFieldAndKeepsTheCity() {
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(2).onSuccess(order);
            return null;
        }).when(orders).changeDelivery(eq("o1"), sent.capture(), any());
        DeliveryEditViewModel viewModel = open();

        viewModel.save(form("0912345678"));

        assertEquals("Bình", sent.getValue().recipientName);
        assertEquals("2 B, Y, X, Hà Nội", sent.getValue().shippingAddress.singleLine());
        assertEquals("", sent.getValue().note);
        assertNotNull(viewModel.saved().getValue());
        verifyNoInteractions(adminOrders);
    }

    @Test
    public void staffUseTheStaffRoute() {
        args.set(OrderDetailViewModel.ARG_STAFF, true);
        open().save(form("0912345678"));
        verify(adminOrders).changeDelivery(eq("o1"), any(), any());
        verifyNoInteractions(orders);
    }

    @Test
    public void aWrongPhoneNumberIsNotSent() {
        DeliveryEditViewModel viewModel = open();
        viewModel.save(form("12"));
        assertEquals(CheckoutForm.Problem.PHONE, viewModel.problem().getValue());
        verify(orders, never()).changeDelivery(any(), any(), any());
    }

    @Test
    public void anOrderThatMovedOnMeanwhileIsReported() {
        doAnswer(call -> {
            call.<ResultCallback<Order>>getArgument(2)
                    .onError(new AppError(409, AppError.INVALID_STATUS_CHANGE, null));
            return null;
        }).when(orders).changeDelivery(any(), any(), any());
        DeliveryEditViewModel viewModel = open();
        viewModel.save(form("0912345678"));
        assertNotNull(viewModel.message().getValue());
        assertNull(viewModel.saved().getValue());
        assertEquals(false, viewModel.busy().getValue());
    }

    private DeliveryEditViewModel open() {
        return new DeliveryEditViewModel(orders, adminOrders, args);
    }

    private static CheckoutForm form(String phone) {
        return new CheckoutForm(" Bình ", phone, "X", "Y", "2 B", "");
    }
}
