package com.example.goodphone.ui.product;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.StockAlertRepository;
import com.example.goodphone.data.result.AppError;

import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;

public class StockAlertViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void aGuestSendsNothingWhenTheScreenOpens() {
        open().load();
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void anAlertIsFoundTurnedOffAndTurnedOn() throws Exception {
        backend.signIn("customer");
        StockAlertViewModel alert = open();
        backend.answer(200, "{\"productIds\":[\"p0\",\"p1\"]}");
        alert.load();
        assertEquals("/api/v1/me/stock-alerts", backend.request().getPath());
        assertEquals(Boolean.TRUE, alert.waiting().getValue());

        backend.answerNoContent();
        alert.toggle();
        assertEquals("DELETE /api/v1/me/stock-alerts/p1 HTTP/1.1",
                backend.request().getRequestLine());
        assertEquals(Boolean.FALSE, alert.waiting().getValue());

        backend.answerNoContent();
        alert.toggle();
        assertEquals("PUT /api/v1/me/stock-alerts/p1 HTTP/1.1",
                backend.request().getRequestLine());
        assertEquals(Boolean.TRUE, alert.waiting().getValue());
        assertEquals((Integer) R.string.stock_alert_set, alert.message().getValue().take());
    }

    @Test
    public void aProductThatIsBackAsksForANewLook() {
        backend.signIn("customer");
        StockAlertViewModel alert = open();
        backend.answerError(409, AppError.IN_STOCK);
        alert.toggle();
        assertEquals(Boolean.FALSE, alert.waiting().getValue());
        assertEquals((Integer) R.string.error_in_stock, alert.message().getValue().take());
        assertEquals(Boolean.TRUE, alert.backInStock().getValue().take());
        assertEquals(Boolean.FALSE, alert.busy().getValue());
    }

    private StockAlertViewModel open() {
        return new StockAlertViewModel(new StockAlertRepository(backend.api), backend.sessions,
                new SavedStateHandle(Collections.singletonMap(
                        ProductDetailViewModel.ARG_ID, "p1")));
    }
}
