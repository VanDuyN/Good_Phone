package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CustomerDetailViewModelTest {
    private static final String CUSTOMER = "{\"id\":\"c1\",\"email\":\"a@example.com\","
            + "\"firstName\":\"An\",\"lastName\":\"Nguyen\",\"orderCount\":4,"
            + "\"totalSpent\":12020000,\"isBlocked\":false}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Before
    public void setUp() {
        backend.signIn("admin");
    }

    @Test
    public void readsTheCustomerAndBlocksThem() throws Exception {
        backend.answer(200, CUSTOMER);
        CustomerDetailViewModel detail = open(new CustomerRepository(backend.api));
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1"));
        Customer shown = detail.customer().getValue().data;
        assertEquals("Nguyen An", shown.fullName());
        assertEquals(12_020_000L, shown.totalSpent);

        backend.answer(200, CUSTOMER.replace("\"isBlocked\":false", "\"isBlocked\":true"));
        detail.setBlocked(true);
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1/block"));
        assertTrue(detail.customer().getValue().data.isBlocked);
        assertEquals(R.string.customer_now_blocked, (int) detail.message().getValue().take());

        backend.answer(200, CUSTOMER);
        detail.setBlocked(false);
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1/unblock"));
        assertFalse(detail.customer().getValue().data.isBlocked);
        assertEquals(R.string.customer_now_unblocked, (int) detail.message().getValue().take());
    }

    @Test
    public void blocksAsConfirmedThoughTheCustomerChangedMeanwhile() throws Exception {
        backend.answer(200, CUSTOMER);
        CustomerDetailViewModel detail = open(new CustomerRepository(backend.api));
        String blocked = CUSTOMER.replace("\"isBlocked\":false", "\"isBlocked\":true");
        backend.answer(200, blocked);
        detail.refresh();
        assertTrue(detail.customer().getValue().data.isBlocked);
        backend.request();
        backend.request();

        backend.answer(200, blocked);
        detail.setBlocked(true);
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1/block"));
        assertTrue(detail.customer().getValue().data.isBlocked);
    }

    @Test
    public void aCustomerWhoIsGoneCanBeAskedForAgain() {
        backend.answerError(404, AppError.NOT_FOUND);
        CustomerDetailViewModel detail = open(new CustomerRepository(backend.api));
        assertEquals(AppError.NOT_FOUND, detail.customer().getValue().error.code);
        detail.setBlocked(true);
        detail.refresh();
        assertEquals(1, backend.server.getRequestCount());

        backend.answer(200, CUSTOMER);
        detail.load();
        assertEquals("c1", detail.customer().getValue().data.id);
    }

    @Test
    public void aFailedRequestLeavesTheCustomerOnTheScreen() {
        backend.answer(200, CUSTOMER);
        CustomerDetailViewModel detail = open(new CustomerRepository(backend.api));
        backend.answerError(404, AppError.NOT_FOUND);
        detail.setBlocked(true);
        assertEquals(R.string.error_not_found, (int) detail.message().getValue().take());
        assertEquals(false, detail.busy().getValue());

        backend.answerError(404, AppError.NOT_FOUND);
        detail.refresh();
        assertEquals(R.string.error_not_found, (int) detail.message().getValue().take());
        assertFalse(detail.customer().getValue().data.isBlocked);
    }

    @Test
    public void aRefreshAskedBeforeBlockingDoesNotUndoItOnTheScreen() {
        CustomerRepository customers = mock(CustomerRepository.class);
        List<ResultCallback<Customer>> answers = new ArrayList<>();
        doAnswer(call -> answers.add(call.getArgument(1))).when(customers).get(eq("c1"), any());
        Customer blocked = new Customer();
        blocked.isBlocked = true;
        doAnswer(call -> {
            call.<ResultCallback<Customer>>getArgument(2).onSuccess(blocked);
            return null;
        }).when(customers).setBlocked(eq("c1"), eq(true), any());
        CustomerDetailViewModel detail = open(customers);
        answers.get(0).onSuccess(new Customer());

        detail.refresh();
        detail.setBlocked(true);
        answers.get(1).onSuccess(new Customer());

        assertSame(blocked, detail.customer().getValue().data);
    }

    private static CustomerDetailViewModel open(CustomerRepository customers) {
        SavedStateHandle args = new SavedStateHandle();
        args.set(CustomerDetailViewModel.ARG_ID, "c1");
        return new CustomerDetailViewModel(customers, args);
    }
}
