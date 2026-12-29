package com.example.goodphone.ui.profile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.AuthRepository;

import org.junit.Rule;
import org.junit.Test;

public class ProfileViewModelTest {
    private static final String USER = "{\"id\":\"u1\",\"email\":\"customer@example.com\","
            + "\"firstName\":\"An\",\"lastName\":\"Nguyen\",\"phone\":\"0912345678\","
            + "\"role\":\"customer\",\"createdAt\":\"2026-12-29T16:45:00.000Z\"}";
    private static final String ADDRESS = "{\"id\":\"a1\",\"street\":\"1 Le Loi\",\"ward\":\"1\","
            + "\"district\":\"3\",\"city\":\"TP. HCM\",\"isDefault\":true}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private ProfileViewModel open() {
        return new ProfileViewModel(new AuthRepository(backend.api, backend.sessions),
                new AddressRepository(backend.api), backend.sessions);
    }

    @Test
    public void aGuestHasNoAccountAndNothingIsRequested() {
        assertNull(open().user().getValue());
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void anEmailChangedElsewhereIsShownOnReturn() {
        ProfileViewModel profile = signedIn();
        User changed = new User();
        changed.id = "u1";
        changed.email = "new@example.com";
        backend.sessions.updateUser(changed);
        profile.showStored();
        assertEquals("new@example.com", profile.user().getValue().email);
    }

    @Test
    public void wrongPhoneIsNotSent() {
        ProfileViewModel profile = signedIn();
        Requests.UpdateProfile changes = changes();
        changes.phone = "12";
        profile.save(changes, null);
        assertEquals(R.string.invalid_phone, (int) profile.message().getValue().take());
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void halfAnAddressIsNotSent() {
        ProfileViewModel profile = signedIn();
        profile.save(changes(), Address.of("1 Le Loi", "", "3"));
        assertEquals(R.string.invalid_address, (int) profile.message().getValue().take());
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void savingChangesTheExistingAddressInsteadOfAddingOne() throws Exception {
        ProfileViewModel profile = signedIn();
        backend.request();
        backend.request();
        backend.answer(200, USER);
        backend.answer(200, ADDRESS);

        profile.save(changes(), Address.of("2 Le Loi", "1", "3"));

        backend.request();
        assertTrue(backend.request().getPath().endsWith("/addresses/a1"));
        assertTrue(profile.saved().getValue().take());
    }

    private ProfileViewModel signedIn() {
        backend.signIn("customer");
        backend.answer(200, USER);
        backend.answer(200, "{\"items\":[" + ADDRESS + "]}");
        return open();
    }

    private static Requests.UpdateProfile changes() {
        Requests.UpdateProfile changes = new Requests.UpdateProfile();
        changes.firstName = "An";
        changes.lastName = "Nguyen";
        changes.phone = "0912345678";
        return changes;
    }
}
