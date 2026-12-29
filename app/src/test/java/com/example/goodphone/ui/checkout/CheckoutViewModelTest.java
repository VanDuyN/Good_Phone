package com.example.goodphone.ui.checkout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.domain.CheckoutForm;

import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Rule;
import org.junit.Test;

public class CheckoutViewModelTest {
    private final SavedStateHandle args = new SavedStateHandle();
    private static final CheckoutForm FORM =
            new CheckoutForm("An", "0900000000", "D", "W", "S", "");
    private static final String ORDER = "{\"id\":\"o1\",\"code\":\"GP-1\",\"status\":\"pending\","
            + "\"itemCount\":1,\"total\":31000,\"allowedActions\":[]}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void ordersAtTheTotalThatWasShown() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answer(201, ORDER);
        checkout.place(FORM);
        String body = backend.request().getBody().readUtf8();
        assertTrue(body, body.contains("\"expectedTotal\":31000"));
        assertFalse(body, body.contains("saveAddress"));
        assertEquals("GP-1", checkout.placed().getValue().code);
    }

    @Test
    public void anOrderIsPlacedOnlyOnce() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answer(201, ORDER);
        checkout.place(FORM);
        checkout.place(FORM);
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void aRetryCarriesTheSameKey() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answerError(500, "INTERNAL_ERROR");
        checkout.place(FORM);
        String first = backend.request().getHeader("Idempotency-Key");
        backend.answer(201, ORDER);
        checkout.place(FORM);
        assertNotNull(first);
        assertEquals(first, backend.request().getHeader("Idempotency-Key"));
    }

    @Test
    public void aRestoredScreenKeepsTheKeyOfItsFirstTry() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answerError(500, "INTERNAL_ERROR");
        checkout.place(FORM);
        String first = backend.request().getHeader("Idempotency-Key");

        backend.answer(200, quote(31000, true));
        CheckoutViewModel restored = create();
        backend.request();
        backend.answer(201, ORDER);
        restored.place(FORM);
        assertEquals(first, backend.request().getHeader("Idempotency-Key"));
    }

    @Test
    public void anEditedRetryReportsTheOrderThatExists() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answer(409, "{\"error\":{\"code\":\"IDEMPOTENCY_KEY_REUSED\",\"message\":\"\","
                + "\"details\":[{\"field\":\"code\",\"message\":\"GP-1\"}]}}");
        checkout.place(FORM);
        assertEquals("GP-1", checkout.earlierOrder().getValue());
        assertFalse(checkout.canPlace());
    }

    @Test
    public void aChangedTotalIsShownBeforeTheNextTry() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answerError(409, "TOTAL_CHANGED");
        backend.answer(200, quote(35000, true));
        checkout.place(FORM);
        assertNull(checkout.placed().getValue());
        assertEquals(35000L, checkout.quote().getValue().data.total);
        assertNotNull(checkout.message().getValue().take());
    }

    @Test
    public void nothingIsSentForAnUnavailableProduct() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, false));
        assertFalse(checkout.canPlace());
        checkout.place(FORM);
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void theFirstAddressOfAnAccountIsSaved() throws Exception {
        backend.signIn("customer");
        backend.answer(200, quote(31000, true));
        backend.answer(200, "{\"items\":[]}");
        CheckoutViewModel checkout = open(true);
        backend.request();
        backend.request();
        backend.answer(201, ORDER);
        checkout.place(FORM);
        RecordedRequest request = backend.request();
        String body = request.getBody().readUtf8();
        assertTrue(body, body.contains("\"saveAddress\":true"));
    }

    @Test
    public void ordersWithTheDiscountThatWasShown() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answer(200, quote(30500, true));
        checkout.useDiscount(" tet2027 ");
        assertTrue(body().contains("\"discountCode\":\"tet2027\""));
        backend.answer(201, ORDER);
        checkout.place(FORM);
        String order = body();
        assertTrue(order, order.contains("\"discountCode\":\"tet2027\""));
        assertTrue(order, order.contains("\"expectedTotal\":30500"));
    }

    @Test
    public void aRefusedDiscountLeavesThePriceWithoutIt() throws Exception {
        CheckoutViewModel checkout = guest(quote(31000, true));
        backend.answerError(409, "DISCOUNT_NOT_VALID");
        backend.answer(200, quote(31000, true));
        checkout.useDiscount("OLD");
        assertEquals((Integer) R.string.error_discount_not_valid,
                checkout.message().getValue().take());
        assertTrue(checkout.canPlace());
        backend.request();
        assertFalse(body().contains("discountCode"));
    }

    @Test
    public void aDiscountThatRanOutMeanwhileIsTakenOff() throws Exception {
        args.set("discount", "TET");
        CheckoutViewModel checkout = guest(quote(30500, true));
        backend.answerError(409, "DISCOUNT_NOT_VALID");
        backend.answer(200, quote(31000, true));
        checkout.place(FORM);
        assertTrue(body().contains("\"discountCode\":\"TET\""));
        assertFalse(body().contains("discountCode"));
        assertEquals(31000L, checkout.quote().getValue().data.total);
    }

    private String body() throws Exception {
        return backend.request().getBody().readUtf8();
    }

    private CheckoutViewModel guest(String quote) throws Exception {
        backend.answer(200, quote);
        CheckoutViewModel checkout = open(false);
        backend.request();
        return checkout;
    }

    private CheckoutViewModel open(boolean signedIn) {
        if (signedIn) {
            backend.signIn("customer");
        }
        args.set(CheckoutViewModel.ARG_PRODUCT, "p1");
        args.set(CheckoutViewModel.ARG_QUANTITY, 1);
        return create();
    }

    private CheckoutViewModel create() {
        return new CheckoutViewModel(new OrderRepository(backend.api),
                new AddressRepository(backend.api), backend.sessions, args);
    }

    private static String quote(long total, boolean available) {
        return "{\"items\":[{\"productId\":\"p1\",\"name\":\"A\",\"unitPrice\":1000,"
                + "\"quantity\":1,\"lineTotal\":1000,\"available\":" + available + "}],"
                + "\"subtotal\":1000,\"shippingFee\":30000,\"total\":" + total + "}";
    }
}
