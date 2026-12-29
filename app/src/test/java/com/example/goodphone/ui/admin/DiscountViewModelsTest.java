package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.DiscountRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.domain.DiscountForm;

import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class DiscountViewModelsTest {
    private static final String TET = "{\"code\":\"TET2027\",\"kind\":\"percent\",\"value\":10,"
            + "\"minSubtotal\":0,\"timesUsed\":0,\"isActive\":%s}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Before
    public void setUp() {
        backend.signIn("admin");
    }

    @Test
    public void aWorkingCodeIsStoppedAndTheListReadAgain() throws Exception {
        backend.answer(200, page(true));
        DiscountListViewModel list =
                new DiscountListViewModel(new DiscountRepository(backend.api));
        backend.request();
        backend.answer(200, String.format(TET, false));
        backend.answer(200, page(false));
        list.toggle(list.items().getValue().data.get(0));

        RecordedRequest change = backend.request();
        assertEquals("PATCH /api/v1/admin/discounts/TET2027 HTTP/1.1", change.getRequestLine());
        assertEquals("{\"isActive\":false}", change.getBody().readUtf8());
        assertEquals((Integer) R.string.discount_stopped, list.message().getValue().take());
        assertFalse(list.items().getValue().data.get(0).isActive);
        assertEquals(Boolean.FALSE, list.busy().getValue());
    }

    @Test
    public void aWrongFormIsNotSent() {
        DiscountCreateViewModel create = create();
        create.create(new DiscountForm());
        assertEquals((Integer) R.string.discount_invalid_code, create.message().getValue().take());
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void aNewCodeIsSentWithoutTheLimitsLeftEmpty() throws Exception {
        DiscountCreateViewModel create = create();
        backend.answer(201, String.format(TET, true));
        create.create(form());
        assertEquals("{\"code\":\"TET2027\",\"kind\":\"amount\",\"value\":50000}",
                backend.request().getBody().readUtf8());
        assertTrue(create.created().getValue().take());
    }

    @Test
    public void aTakenCodeKeepsTheForm() {
        DiscountCreateViewModel create = create();
        backend.answerError(409, AppError.DISCOUNT_EXISTS);
        create.create(form());
        assertEquals((Integer) R.string.error_discount_exists,
                create.message().getValue().take());
        assertNull(create.created().getValue());
    }

    private DiscountCreateViewModel create() {
        return new DiscountCreateViewModel(new DiscountRepository(backend.api));
    }

    private static DiscountForm form() {
        DiscountForm form = new DiscountForm();
        form.code = "TET2027";
        form.value = "50000";
        return form;
    }

    private static String page(boolean active) {
        return "{\"items\":[" + String.format(TET, active) + "],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}";
    }
}
