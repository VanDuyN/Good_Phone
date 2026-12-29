package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ApiBaseUrlTest {
    private static String refusal(String url, boolean debug) {
        return assertThrows(IllegalStateException.class,
                () -> ApiBaseUrl.require(url, debug)).getMessage();
    }

    @Test
    public void releaseAcceptsHttps() {
        assertEquals("https://shop.example/", ApiBaseUrl.require("https://shop.example/", false));
    }

    @Test
    public void releaseRefusesPlainHttp() {
        assertTrue(refusal("http://10.0.2.2:4000/", false).contains("https"));
    }

    @Test
    public void debugAcceptsTheLocalBackend() {
        assertEquals("http://10.0.2.2:4000/", ApiBaseUrl.require("http://10.0.2.2:4000/", true));
    }

    @Test
    public void missingAddressNamesTheProperty() {
        assertTrue(refusal("", false).contains("goodphone.apiBaseUrl"));
        assertTrue(refusal(null, true).contains("goodphone.apiBaseUrl"));
    }

    @Test
    public void refusesAnAddressRetrofitCannotUse() {
        refusal("shop.example", true);
        refusal("https://shop.example/base", false);
    }
}
