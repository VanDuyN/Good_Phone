package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ApiErrorTest {
    @Test
    public void readsCodeAndDetails() {
        ApiError error = ApiError.parse(400, "{\"error\":{\"code\":\"VALIDATION_ERROR\","
                + "\"message\":\"m\",\"details\":[{\"field\":\"email\",\"message\":\"bad\"}]}}");

        assertEquals(400, error.status);
        assertTrue(error.is(ApiError.VALIDATION_ERROR));
        assertTrue(error.concerns("email"));
        assertFalse(error.concerns("phone"));
    }

    @Test
    public void anythingElseIsUnexpected() {
        for (String body : new String[]{null, "", "<html>502</html>", "[]", "{}", "{\"error\":{}}",
                "{\"error\":\"text\"}"}) {
            ApiError error = ApiError.parse(502, body);
            assertEquals(String.valueOf(body), ApiError.UNEXPECTED, error.code);
            assertTrue(error.details.isEmpty());
        }
    }

    @Test
    public void knowsWhichErrorsNeedASignIn() {
        assertTrue(ApiError.parse(401, "{\"error\":{\"code\":\"UNAUTHORIZED\"}}").isSignInRequired());
        assertFalse(ApiError.parse(401, "{\"error\":{\"code\":\"INVALID_CREDENTIALS\"}}")
                .isSignInRequired());
        assertFalse(ApiError.network().isSignInRequired());
    }
}
