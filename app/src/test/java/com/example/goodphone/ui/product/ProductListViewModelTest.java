package com.example.goodphone.ui.product;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;

import org.junit.Rule;
import org.junit.Test;

public class ProductListViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void pagesAreAppendedUntilTheLast() {
        backend.answer(200, page(1, 2, "p1"));
        ProductListViewModel list = open();
        backend.answer(200, page(2, 2, "p2"));
        list.loadMore();
        assertEquals(2, list.items().getValue().data.size());
        list.loadMore();
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void aFailedPageKeepsTheListAndWaitsForTheUser() {
        backend.answer(200, page(1, 2, "p1"));
        ProductListViewModel list = open();
        backend.answerError(500, "INTERNAL_ERROR");
        list.loadMore();
        assertEquals(1, list.items().getValue().data.size());
        assertNotNull(list.message().getValue().take());
        list.loadMore();
        assertEquals(2, backend.server.getRequestCount());
        backend.answer(200, page(2, 2, "p2"));
        list.allowRetry();
        list.loadMore();
        assertEquals(2, list.items().getValue().data.size());
    }

    @Test
    public void aFailedFirstPageCanBeRetried() {
        backend.answerError(500, "INTERNAL_ERROR");
        ProductListViewModel list = open();
        assertNotNull(list.items().getValue().error);
        backend.answer(200, page(1, 1, "p1"));
        list.reload();
        assertNull(list.items().getValue().error);
        assertEquals(1, list.items().getValue().data.size());
    }

    @Test
    public void searchStartsOverOnlyWhenTheTextChanges() throws Exception {
        backend.answer(200, page(1, 1, "p1"));
        ProductListViewModel list = open();
        backend.request();
        backend.answer(200, "{\"items\":[],\"pagination\":"
                + "{\"page\":1,\"limit\":20,\"total\":0,\"totalPages\":0}}");
        list.search("nokia");
        assertTrue(backend.request().getPath().contains("q=nokia"));
        assertTrue(list.items().getValue().data.isEmpty());
        list.search("nokia");
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void sortingAndTheStockFilterStartOverAndKeepTheSearch() throws Exception {
        backend.answer(200, page(1, 1, "p1"));
        ProductListViewModel list = open();
        backend.request();
        backend.answer(200, page(1, 1, "p2"));
        list.search("nokia");
        backend.request();

        backend.answer(200, page(1, 1, "p3"));
        list.filter(list.query().withSort(ProductQuery.Sort.PRICE_DESC));
        String sorted = backend.request().getPath();
        assertTrue(sorted.contains("sort=price_desc") && sorted.contains("q=nokia"));

        backend.answer(200, page(1, 1, "p4"));
        list.filter(list.query().withInStockOnly(true));
        String filtered = backend.request().getPath();
        assertTrue(filtered.contains("inStock=true") && filtered.contains("sort=price_desc"));

        list.filter(list.query().withInStockOnly(true));
        list.filter(list.query().withSort(ProductQuery.Sort.PRICE_DESC));
        assertEquals(4, backend.server.getRequestCount());
    }

    @Test
    public void aChosenBrandStartsOverAndKeepsTheRest() throws Exception {
        backend.answer(200, page(1, 1, "p1"));
        ProductListViewModel list = open();
        backend.request();
        backend.answer(200, page(1, 1, "p2"));
        list.search("pro");
        backend.request();
        backend.answer(200, page(1, 1, "p3"));
        list.filter(list.query().withBrand("Xiaomi"));
        String path = backend.request().getPath();
        assertTrue(path.contains("brand=Xiaomi") && path.contains("q=pro"));
        backend.answer(200, page(1, 1, "p4"));
        list.filter(list.query().withBrand(""));
        assertFalse(backend.request().getPath().contains("brand="));
    }

    @Test
    public void brandsAreLoadedWhenAskedAndHandedOverOnce() throws Exception {
        backend.answer(200, page(1, 1, "p1"));
        ProductListViewModel list = open();
        backend.request();
        backend.answerError(500, "INTERNAL_ERROR");
        list.askBrands();
        backend.request();
        assertNull(list.brands().getValue());
        assertNotNull(list.message().getValue().take());

        backend.answer(200, "{\"items\":[{\"name\":\"Xiaomi\",\"productCount\":4}]}");
        list.askBrands();
        assertEquals("GET /api/v1/brands HTTP/1.1", backend.request().getRequestLine());
        assertEquals("Xiaomi", list.brands().getValue().take().get(0).name);
        assertNull(list.brands().getValue().take());
        assertEquals(1, list.items().getValue().data.size());
    }

    private ProductListViewModel open() {
        return new ProductListViewModel(new ProductRepository(backend.api),
                new ProductQuery("", null, ProductQuery.Sort.NEWEST));
    }

    private static String page(int page, int totalPages, String id) {
        return "{\"items\":[{\"id\":\"" + id + "\",\"name\":\"Phone\",\"brand\":\"OPPO\","
                + "\"price\":1000,\"stock\":1,\"imageUrl\":null,\"sold\":0,\"rating\":0}],"
                + "\"pagination\":{\"page\":" + page + ",\"limit\":1,\"total\":" + totalPages
                + ",\"totalPages\":" + totalPages + "}}";
    }
}
