package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.result.AppError;

import org.junit.Test;

public class ApiErrorParserTest {
    @Test
    public void readsCodeAndDetails() {
        AppError error = ApiErrorParser.parse(400, "{\"error\":{\"code\":\"VALIDATION_ERROR\","
                + "\"message\":\"m\",\"details\":[{\"field\":\"email\",\"message\":\"bad\"}]}}");

        assertEquals(400, error.status);
        assertTrue(error.is(AppError.VALIDATION_ERROR));
        assertTrue(error.concerns("email"));
        assertFalse(error.concerns("phone"));
    }

    @Test
    public void anythingElseIsUnexpected() {
        for (String body : new String[]{null, "", "<html>502</html>", "[]", "{}", "{\"error\":{}}",
                "{\"error\":\"text\"}"}) {
            AppError error = ApiErrorParser.parse(502, body);
            assertEquals(String.valueOf(body), AppError.UNEXPECTED, error.code);
            assertTrue(error.details.isEmpty());
        }
    }

    @Test
    public void knowsWhichErrorsNeedASignIn() {
        assertTrue(ApiErrorParser.parse(401, "{\"error\":{\"code\":\"UNAUTHORIZED\"}}").isSignInRequired());
        assertFalse(ApiErrorParser.parse(401, "{\"error\":{\"code\":\"INVALID_CREDENTIALS\"}}")
                .isSignInRequired());
        assertFalse(AppError.network().isSignInRequired());
    }
}
