package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Brand;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.result.AppError;

import okhttp3.HttpUrl;
import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

public class ProductRepositoryTest {
    private static final String SUMMARY = "{\"id\":\"p1\",\"name\":\"iPhone 15\",\"brand\":\"iPhone\","
            + "\"price\":19990000,\"stock\":3,\"sold\":7,\"rating\":4.5,"
            + "\"imageUrl\":\"/uploads/p1.jpg\"}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private ProductRepository products;

    @Before
    public void setUp() {
        products = new ProductRepository(backend.api);
    }

    @Test
    public void staffAskForHiddenProductsOnTheirOwnRoute() throws Exception {
        backend.answer(200, "{\"items\":[{\"id\":\"p1\",\"isHidden\":true}],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}");
        RecordingCallback<Page<ProductSummary>> callback = new RecordingCallback<>();
        products.listAll(new ProductQuery(null, null, ProductQuery.Sort.NEWEST)
                .withHiddenOnly(true), 1, callback);

        HttpUrl url = backend.request().getRequestUrl();
        assertEquals("/api/v1/admin/products", url.encodedPath());
        assertEquals("true", url.queryParameter("isHidden"));
        assertTrue(callback.result.items.get(0).isHidden);
    }

    @Test
    public void listSendsTheFiltersAndReadsThePage() throws Exception {
        backend.answer(200, "{\"items\":[" + SUMMARY + "],\"pagination\":"
                + "{\"page\":2,\"limit\":20,\"total\":41,\"totalPages\":3}}");
        RecordingCallback<Page<ProductSummary>> callback = new RecordingCallback<>();

        products.list(new ProductQuery("  pro max ", "iPhone", ProductQuery.Sort.PRICE_ASC), 2,
                callback);

        HttpUrl url = backend.request().getRequestUrl();
        assertEquals("/api/v1/products", url.encodedPath());
        assertEquals("pro max", url.queryParameter("q"));
        assertEquals("iPhone", url.queryParameter("brand"));
        assertEquals("price_asc", url.queryParameter("sort"));
        assertEquals("2", url.queryParameter("page"));
        ProductSummary first = callback.result.items.get(0);
        assertEquals(19_990_000L, first.price);
        assertEquals("/uploads/p1.jpg", first.imageUrl);
        assertTrue(callback.result.hasNext());
    }

    @Test
    public void brandsComeWithTheirNumberOfProducts() throws Exception {
        backend.answer(200, "{\"items\":[{\"name\":\"Xiaomi\",\"productCount\":4}]}");
        RecordingCallback<ItemList<Brand>> callback = new RecordingCallback<>();
        products.brands(callback);
        assertEquals("/api/v1/brands", backend.request().getPath());
        assertEquals("Xiaomi", callback.result.items.get(0).name);
        assertEquals(4, callback.result.items.get(0).productCount);
    }

    @Test
    public void aPriceBandIsSentWithItsClosedEndsOnly() throws Exception {
        ProductQuery all = new ProductQuery(null, null, ProductQuery.Sort.NEWEST);

        HttpUrl between = sent(all.withPrice(ProductQuery.Price.FROM_5_TO_10_MILLION));
        assertEquals("5000000", between.queryParameter("minPrice"));
        assertEquals("9999999", between.queryParameter("maxPrice"));
        assertNull(between.queryParameter("onSale"));

        HttpUrl expensive = sent(all.withPrice(ProductQuery.Price.FROM_20_MILLION)
                .withOnSaleOnly(true));
        assertEquals("20000000", expensive.queryParameter("minPrice"));
        assertNull(expensive.queryParameter("maxPrice"));
        assertEquals("true", expensive.queryParameter("onSale"));
    }

    private HttpUrl sent(ProductQuery query) throws InterruptedException {
        backend.answer(200, "{\"items\":[],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":0,\"totalPages\":0}}");
        products.list(query, 1, new RecordingCallback<>());
        return backend.request().getRequestUrl();
    }

    @Test
    public void allBrandsAndNoTextLeaveTheFiltersOut() throws Exception {
        backend.answer(200, "{\"items\":[],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":0,\"totalPages\":0}}");
        RecordingCallback<Page<ProductSummary>> callback = new RecordingCallback<>();

        products.list(new ProductQuery(" ", ProductQuery.ALL, ProductQuery.Sort.NEWEST), 1,
                callback);

        HttpUrl url = backend.request().getRequestUrl();
        assertNull(url.queryParameter("q"));
        assertNull(url.queryParameter("brand"));
        assertFalse(callback.result.hasNext());
    }

    @Test
    public void homeReadsTheSections() throws Exception {
        backend.answer(200, "{\"sections\":[{\"key\":\"all\",\"items\":[" + SUMMARY
                + "]},{\"key\":\"OPPO\",\"items\":[]}]}");
        RecordingCallback<HomeSections> callback = new RecordingCallback<>();

        products.home(callback);

        assertEquals("/api/v1/products/home?limit=10", backend.request().getPath());
        assertEquals("OPPO", callback.result.sections.get(1).key);
        assertEquals("p1", callback.result.sections.get(0).items.get(0).id);
    }

    @Test
    public void missingProductIsNotFound() {
        backend.answerError(404, AppError.NOT_FOUND);
        RecordingCallback<Product> callback = new RecordingCallback<>();
        products.get("gone", callback);
        assertTrue(callback.error.is(AppError.NOT_FOUND));
    }

    @Test
    public void updateLeavesOutEmptyFieldsExceptThoseThatNullClears() throws Exception {
        backend.signIn("admin");
        backend.answer(200, SUMMARY);
        ProductInput input = new ProductInput();
        input.price = 18_000_000L;

        products.update("p1", input, new RecordingCallback<>());

        RecordedRequest request = backend.request();
        assertEquals("PATCH", request.getMethod());
        assertEquals("Bearer access-1", request.getHeader("Authorization"));
        assertEquals("{\"price\":18000000,\"originalPrice\":null,\"model\":null,"
                + "\"versionName\":null}", request.getBody().readUtf8());
    }

    @Test
    public void imageIsSentAsAFormPart() throws Exception {
        backend.signIn("admin");
        backend.answer(200, SUMMARY);

        products.uploadImage("p1", "bytes".getBytes(StandardCharsets.UTF_8), "image/png",
                new RecordingCallback<>());

        RecordedRequest request = backend.request();
        assertEquals("PUT /api/v1/admin/products/p1/image HTTP/1.1", request.getRequestLine());
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("name=\"image\""));
        assertTrue(body.contains("Content-Type: image/png"));
    }

    @Test
    public void deleteAcceptsAnEmptyAnswer() throws Exception {
        backend.signIn("admin");
        backend.answerNoContent();
        RecordingCallback<Void> callback = new RecordingCallback<>();
        products.delete("p1", callback);
        assertEquals("DELETE", backend.request().getMethod());
        assertEquals(1, callback.calls);
        assertNull(callback.error);
    }
}
