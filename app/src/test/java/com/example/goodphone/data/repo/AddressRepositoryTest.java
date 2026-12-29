package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Address;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import okhttp3.mockwebserver.RecordedRequest;

public class AddressRepositoryTest {
    private static final String ADDRESS = "{\"id\":\"a2\",\"street\":\"1 Le Loi\",\"ward\":\"W\","
            + "\"district\":\"D\",\"city\":\"C\",\"isDefault\":true}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final RecordingCallback<Address> callback = new RecordingCallback<>();
    private AddressRepository addresses;

    @Before
    public void setUp() {
        backend.signIn("customer");
        addresses = new AddressRepository(backend.api);
    }

    @Test
    public void picksTheDefaultAddress() {
        backend.answer(200, "{\"items\":[{\"id\":\"a1\",\"isDefault\":false}," + ADDRESS + "]}");
        addresses.getDefault(callback);
        assertEquals("a2", callback.result.id);
        assertEquals("1 Le Loi, W, D, C", callback.result.singleLine());
    }

    @Test
    public void noAddressYetIsNotAnError() {
        backend.answer(200, "{\"items\":[]}");
        addresses.getDefault(callback);
        assertEquals(1, callback.calls);
        assertNull(callback.result);
        assertNull(callback.error);
    }

    @Test
    public void createsTheFirstAddressAndEditsItAfterwards() throws Exception {
        backend.answer(201, ADDRESS);
        backend.answer(200, ADDRESS);
        Address address = Address.of("1 Le Loi", "W", "D");

        addresses.saveDefault(null, address, callback);
        addresses.saveDefault("a2", address, callback);

        RecordedRequest create = backend.request();
        assertEquals("POST /api/v1/addresses HTTP/1.1", create.getRequestLine());
        assertEquals("{\"street\":\"1 Le Loi\",\"ward\":\"W\",\"district\":\"D\"}",
                create.getBody().readUtf8());
        assertEquals("PATCH /api/v1/addresses/a2 HTTP/1.1", backend.request().getRequestLine());
    }
}
