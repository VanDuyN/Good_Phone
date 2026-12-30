package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.repo.OrderFilter;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;

import okhttp3.HttpUrl;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class AdminListViewModelsTest {
    private static final String NOTHING = "{\"items\":[],\"pagination\":"
            + "{\"page\":1,\"limit\":20,\"total\":0,\"totalPages\":0}}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Before
    public void setUp() {
        backend.signIn("admin");
    }

    @Test
    public void deletingAProductReloadsTheList() throws Exception {
        AdminProductsViewModel products = products();
        backend.answerNoContent();
        backend.answer(200, NOTHING);
        products.delete(product());

        assertEquals("DELETE /api/v1/admin/products/p1 HTTP/1.1", backend.request().getRequestLine());
        assertEquals((Integer) R.string.product_deleted, products.message().getValue().take());
        assertTrue(products.items().getValue().data.isEmpty());
    }

    @Test
    public void aProductSomebodyElseDeletedDisappears() throws Exception {
        AdminProductsViewModel products = products();
        backend.answerError(404, AppError.NOT_FOUND);
        backend.answer(200, NOTHING);
        products.delete(product());

        assertTrue(products.items().getValue().data.isEmpty());
        assertEquals(Boolean.FALSE, products.busy().getValue());
    }

    @Test
    public void staffActionsUseTheStaffRoutes() throws Exception {
        AdminOrdersViewModel orders =
                new AdminOrdersViewModel(new AdminOrderRepository(backend.api),
                        new SavedStateHandle());
        backend.answer(200, "{\"items\":[{\"id\":\"o1\",\"code\":\"GP-1\",\"status\":\"pending\"}],"
                + "\"pagination\":{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}");
        orders.refresh();
        assertTrue(backend.request().getPath().startsWith("/api/v1/admin/orders?"));

        Order order = orders.items().getValue().data.get(0);
        backend.answer(200, "{\"id\":\"o1\",\"code\":\"GP-1\",\"status\":\"confirmed\"}");
        backend.answer(200, NOTHING);
        orders.proceed(order);
        assertEquals("/api/v1/admin/orders/o1/advance", backend.request().getPath());
        backend.request();

        backend.answer(200, "{\"id\":\"o1\",\"code\":\"GP-1\",\"status\":\"cancelled\"}");
        backend.answer(200, NOTHING);
        orders.cancel(order, "Hết hàng");
        assertEquals("/api/v1/admin/orders/o1/cancel", backend.request().getPath());
    }

    @Test
    public void theOrdersOfOneCustomerAreAskedFor() throws Exception {
        SavedStateHandle args = new SavedStateHandle();
        args.set(AdminOrdersViewModel.ARG_CUSTOMER, "c1");
        args.set(AdminOrdersViewModel.ARG_CUSTOMER_NAME, "Nguyễn An");
        AdminOrdersViewModel orders =
                new AdminOrdersViewModel(new AdminOrderRepository(backend.api), args);
        backend.answer(200, NOTHING);
        orders.refresh();

        assertEquals("c1", backend.request().getRequestUrl().queryParameter("customer"));
        assertEquals("Nguyễn An", orders.customerName());

        backend.answer(200, NOTHING);
        orders.filter(orders.filter().withSort(OrderFilter.Sort.OLDEST));
        HttpUrl sorted = backend.request().getRequestUrl();
        assertEquals("oldest", sorted.queryParameter("sort"));
        assertEquals("c1", sorted.queryParameter("customer"));
    }

    @Test
    public void customersAreSearchedAndSorted() throws Exception {
        backend.answer(200, "{\"items\":[{\"id\":\"c1\",\"email\":\"a@example.com\","
                + "\"firstName\":\"An\",\"lastName\":\"Nguyen\",\"orderCount\":4,"
                + "\"totalSpent\":12020000}],"
                + "\"pagination\":{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}");
        CustomerListViewModel customers =
                new CustomerListViewModel(new CustomerRepository(backend.api));
        assertEquals("newest", backend.request().getRequestUrl().queryParameter("sort"));
        Customer customer = customers.items().getValue().data.get(0);
        assertEquals("Nguyen An", customer.fullName());
        assertEquals(12_020_000L, customer.totalSpent);

        backend.answer(200, NOTHING);
        customers.search(" an ");
        assertEquals("an", backend.request().getRequestUrl().queryParameter("q"));
        customers.search("an");

        backend.answer(200, NOTHING);
        customers.putTopSpendingFirst(true);
        HttpUrl url = backend.request().getRequestUrl();
        assertEquals("top_spending", url.queryParameter("sort"));
        assertEquals("an", url.queryParameter("q"));
        assertNull(url.queryParameter("isBlocked"));

        backend.answer(200, NOTHING);
        customers.showBlockedOnly(true);
        assertEquals("true",
                backend.request().getRequestUrl().queryParameter("isBlocked"));
        assertEquals(4, backend.server.getRequestCount());
    }

    @Test
    public void blockingACustomerReadsTheListAgain() throws Exception {
        backend.answer(200, NOTHING);
        CustomerListViewModel customers =
                new CustomerListViewModel(new CustomerRepository(backend.api));
        backend.request();
        Customer customer = new Customer();
        customer.id = "c1";
        backend.answer(200, "{\"id\":\"c1\",\"isBlocked\":true}");
        backend.answer(200, NOTHING);
        customers.setBlocked(customer, true);
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1/block"));
        assertEquals(R.string.customer_now_blocked, (int) customers.message().getValue().take());
        assertTrue(backend.request().getPath().contains("/admin/customers?"));

        customer.isBlocked = true;
        backend.answerError(404, AppError.NOT_FOUND);
        customers.setBlocked(customer, false);
        assertTrue(backend.request().getPath().endsWith("/admin/customers/c1/unblock"));
        assertEquals(R.string.error_not_found, (int) customers.message().getValue().take());
    }

    @Test
    public void loggingOutEndsTheSession() {
        backend.answerNoContent();
        new AdminHomeViewModel(new AuthRepository(backend.api, backend.sessions)).logout();
        assertFalse(backend.sessions.isSignedIn());
    }

    private AdminProductsViewModel products() throws Exception {
        backend.answer(200, "{\"items\":[{\"id\":\"p1\",\"name\":\"Phone\"}],"
                + "\"pagination\":{\"page\":1,\"limit\":20,\"total\":1,\"totalPages\":1}}");
        AdminProductsViewModel products =
                new AdminProductsViewModel(new ProductRepository(backend.api));
        backend.request();
        return products;
    }

    private static ProductSummary product() {
        ProductSummary product = new ProductSummary();
        product.id = "p1";
        return product;
    }
}
