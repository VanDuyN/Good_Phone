package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.domain.CheckoutForm;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import okhttp3.HttpUrl;
import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;

public class OrderRepositoryTest {
    private static final String ORDER = "{\"id\":\"o1\",\"code\":\"GP-1\",\"status\":\"pending\","
            + "\"itemCount\":3,\"subtotal\":3000,\"shippingFee\":30000,\"total\":33000,"
            + "\"allowedActions\":[\"cancel\"]}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final RecordingCallback<Order> callback = new RecordingCallback<>();
    private OrderRepository orders;

    @Before
    public void setUp() {
        orders = new OrderRepository(backend.api);
    }

    @Test
    public void quoteSendsTheSelectionButNoCustomerDetails() throws Exception {
        backend.answer(200, "{\"items\":[{\"product\":{\"id\":\"p1\"},\"quantity\":1,"
                + "\"lineTotal\":3000,\"available\":true}],"
                + "\"subtotal\":3000,\"shippingFee\":30000,\"total\":33000}");
        OrderRequest request = OrderRequest.buyNow("p1", 1);
        request.phone = "0912345678";
        RecordingCallback<Quote> quote = new RecordingCallback<>();

        orders.quote(request, quote);

        RecordedRequest sent = backend.request();
        assertEquals("/api/v1/orders/quote", sent.getPath());
        assertEquals("{\"items\":[{\"productId\":\"p1\",\"quantity\":1}]}",
                sent.getBody().readUtf8());
        assertEquals(33_000L, quote.result.total);
        assertTrue(quote.result.isOrderable());
    }

    @Test
    public void placeSendsTheTotalTheCustomerSaw() throws Exception {
        backend.answer(201, ORDER);
        OrderRequest request = OrderRequest.fromCart(Arrays.asList("p1", "p2"));
        request.recipientName = "An";
        request.shippingAddress = Address.of("S", "W", "D");
        request.paymentMethod = "cod";
        request.expectedTotal = 33_000L;

        orders.place(request, "k1", callback);

        assertEquals("{\"cartProductIds\":[\"p1\",\"p2\"],\"recipientName\":\"An\","
                        + "\"shippingAddress\":{\"street\":\"S\",\"ward\":\"W\",\"district\":\"D\"},"
                        + "\"paymentMethod\":\"cod\",\"expectedTotal\":33000}",
                backend.request().getBody().readUtf8());
        assertEquals("GP-1", callback.result.code);
    }

    @Test
    public void changedTotalIsReported() {
        backend.answerError(409, AppError.TOTAL_CHANGED);
        orders.place(OrderRequest.buyNow("p1", 1), "k1", callback);
        assertTrue(callback.error.is(AppError.TOTAL_CHANGED));
    }

    @Test
    public void listAsksForOneGroupAtATime() throws Exception {
        backend.signIn("customer");
        backend.answer(200, "{\"items\":[" + ORDER + "],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}");
        RecordingCallback<Page<Order>> page = new RecordingCallback<>();

        orders.list(OrderGroup.CANCELLED, 1, page);

        HttpUrl url = backend.request().getRequestUrl();
        assertEquals("cancelled", url.queryParameter("group"));
        Order order = page.result.items.get(0);
        assertTrue(order.allows(Order.ACTION_CANCEL));
        assertFalse(order.allows(Order.ACTION_CONFIRM_RECEIVED));
    }

    @Test
    public void guestLooksUpAnOrderByCodeAndPhone() throws Exception {
        backend.answer(200, ORDER);
        orders.lookup("GP-1", "0912345678", callback);
        RecordedRequest sent = backend.request();
        assertEquals("POST /api/v1/orders/lookup HTTP/1.1", sent.getRequestLine());
        assertEquals("{\"code\":\"GP-1\",\"phone\":\"0912345678\"}", sent.getBody().readUtf8());
    }

    @Test
    public void anEmptyNoteIsSentSoThatItIsCleared() throws Exception {
        backend.signIn("customer");
        backend.answer(200, ORDER);

        orders.changeDelivery("o1", new CheckoutForm("An", "0912345678", "D", "W", "S", "")
                .toDelivery(null), callback);

        RecordedRequest sent = backend.request();
        assertEquals("PATCH /api/v1/orders/o1/delivery HTTP/1.1", sent.getRequestLine());
        assertEquals("{\"recipientName\":\"An\",\"phone\":\"0912345678\",\"shippingAddress\":"
                        + "{\"street\":\"S\",\"ward\":\"W\",\"district\":\"D\"},\"note\":\"\"}",
                sent.getBody().readUtf8());
    }

    @Test
    public void guestCancelsByCodeAndPhone() throws Exception {
        backend.answer(200, ORDER);
        orders.cancelAsGuest("GP-1", "0912345678", "Changed my mind", callback);
        RecordedRequest sent = backend.request();
        assertEquals("POST /api/v1/orders/lookup/cancel HTTP/1.1", sent.getRequestLine());
        JsonObject body = JsonParser.parseString(sent.getBody().readUtf8()).getAsJsonObject();
        assertEquals("GP-1", body.get("code").getAsString());
        assertEquals("0912345678", body.get("phone").getAsString());
        assertEquals("Changed my mind", body.get("reason").getAsString());
    }

    @Test
    public void adminAdvancesFromTheStatusOnTheScreen() throws Exception {
        backend.signIn("admin");
        backend.answer(200, ORDER);
        Order order = new Order();
        order.id = "o1";
        order.status = "confirmed";

        new AdminOrderRepository(backend.api).advance(order, callback);

        RecordedRequest sent = backend.request();
        assertEquals("/api/v1/admin/orders/o1/advance", sent.getPath());
        assertEquals("{\"from\":\"confirmed\"}", sent.getBody().readUtf8());
    }

    @Test
    public void adminSearchTrimsTheText() throws Exception {
        backend.signIn("admin");
        backend.answer(200, "{\"items\":[],\"pagination\":{\"page\":1,\"totalPages\":0}}");

        new AdminOrderRepository(backend.api).list(OrderGroup.ACTIVE, " GP-1 ", new OrderFilter(null), 1,
                new RecordingCallback<>());

        HttpUrl url = backend.request().getRequestUrl();
        assertEquals("/api/v1/admin/orders", url.encodedPath());
        assertEquals("GP-1", url.queryParameter("q"));
    }
}
