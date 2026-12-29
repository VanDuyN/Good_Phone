package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.goodphone.data.model.Cart;

import org.junit.Rule;
import org.junit.Test;

public class ApiCallTest {
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void unreachableServerIsANetworkError() throws Exception {
        backend.server.shutdown();
        RecordingCallback<Cart> callback = new RecordingCallback<>();
        ApiCall.enqueue(backend.api.cart(), callback);
        assertEquals(ApiError.NETWORK, callback.error.code);
        assertEquals(1, callback.calls);
    }

    @Test
    public void errorPageIsUnexpected() {
        backend.answer(502, "<html>Bad gateway</html>");
        RecordingCallback<Cart> callback = new RecordingCallback<>();
        ApiCall.enqueue(backend.api.cart(), callback);
        assertEquals(ApiError.UNEXPECTED, callback.error.code);
        assertEquals(502, callback.error.status);
    }

    @Test
    public void unreadableSuccessIsReportedAsAnError() {
        backend.answer(200, "{\"items\":\"not a list\"}");
        RecordingCallback<Cart> callback = new RecordingCallback<>();
        ApiCall.enqueue(backend.api.cart(), callback);
        assertNull(callback.result);
        assertEquals(ApiError.UNEXPECTED, callback.error.code);
    }

    @Test
    public void noContentIsASuccess() {
        backend.answerNoContent();
        RecordingCallback<Void> callback = new RecordingCallback<>();
        ApiCall.enqueue(backend.api.deleteProduct("p1"), callback);
        assertNull(callback.error);
        assertEquals(1, callback.calls);
    }
}
