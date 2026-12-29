package com.example.goodphone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.domain.ProductForm;

import java.util.Base64;
import java.util.Collections;
import java.util.UUID;
import java.util.function.Consumer;

import org.junit.Before;
import org.junit.Test;

/**
 * Drives the app's repositories against a real backend, to catch the two drifting apart.
 * Skipped unless a freshly seeded server is named:
 * {@code ./gradlew testDebugUnitTest -Pgoodphone.testServer=http://127.0.0.1:4000/}.
 * The accounts are the demo ones from the backend's .env.example.
 */
public class BackendContractTest {
    private static final String SERVER = System.getProperty("goodphone.testServer", "");
    private static final CheckoutForm FORM =
            new CheckoutForm("An Nguyen", "0912345678", "Ba Đình", "Kim Mã", "1 Kim Mã", "Gọi trước");
    private static final String REASON = "Contract test, not a real order";
    /** One transparent pixel. */
    private static final byte[] PNG = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAAB"
            + "CAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

    /** One phone with the app on it. */
    private static final class App {
        final SessionManager sessions = new SessionManager(new MemorySessionStore());
        final ApiService api = ApiServerRule.directApi(SERVER, sessions);
        final AuthRepository auth = new AuthRepository(api, sessions);
        final ProductRepository products = new ProductRepository(api);
        final CartRepository cart = new CartRepository(api);
        final AddressRepository addresses = new AddressRepository(api);
        final OrderRepository orders = new OrderRepository(api);
        final AdminOrderRepository adminOrders = new AdminOrderRepository(api);

        App signIn(String email, String password) {
            ok((ResultCallback<User> done) -> auth.login(email, password, done));
            return this;
        }

        App register(String email) {
            Requests.Register form = new Requests.Register();
            form.email = email;
            form.password = "first-Pass-123";
            form.firstName = "An";
            form.lastName = "Nguyen";
            form.phone = "0912345678";
            assertEquals(email,
                    ok((ResultCallback<User> done) -> auth.register(form, done)).email);
            return this;
        }

        ProductSummary productInStock() {
            Page<ProductSummary> page = ok(done -> products.list(
                    new ProductQuery("", null, ProductQuery.Sort.NEWEST), 1, done));
            for (ProductSummary product : page.items) {
                if (product.stock >= 5) {
                    return product;
                }
            }
            throw new AssertionError("Seed the backend first: nothing is in stock");
        }
    }

    @Before
    public void setUp() {
        assumeFalse("No backend named", SERVER.isEmpty());
    }

    @Test
    public void account() {
        App app = new App();
        String email = newEmail();
        assertEquals(AppError.INVALID_CREDENTIALS, error((ResultCallback<User> done) ->
                app.auth.login(email, "not-there-123", done)).code);
        app.register(email);

        Requests.UpdateProfile changes = new Requests.UpdateProfile();
        changes.firstName = "Bình";
        assertEquals("Bình",
                ok((ResultCallback<User> done) -> app.auth.updateProfile(changes, done)).firstName);

        assertNull(ok(app.addresses::getDefault));
        Address saved = ok(done -> app.addresses.saveDefault(null,
                Address.of("1 Kim Mã", "Kim Mã", "Ba Đình"), done));
        Address moved = ok(done -> app.addresses.saveDefault(saved.id,
                Address.of("2 Kim Mã", "Kim Mã", "Ba Đình"), done));
        assertEquals(saved.id, moved.id);
        assertEquals("2 Kim Mã", ok(app.addresses::getDefault).street);

        assertEquals(AppError.INVALID_CREDENTIALS, error((ResultCallback<User> done) ->
                app.auth.changePassword("wrong-Pass-123", "second-Pass-123", done)).code);
        ok((ResultCallback<User> done) ->
                app.auth.changePassword("first-Pass-123", "second-Pass-123", done));
        assertEquals("Bình", ok(app.auth::refreshProfile).firstName);
        new App().signIn(email, "second-Pass-123");
    }

    @Test
    public void catalogue() {
        App guest = new App();
        HomeSections home = ok(guest.products::home);
        assertFalse(home.sections.isEmpty());
        ProductSummary product = guest.productInStock();
        Product detail = ok(done -> guest.products.get(product.id, done));
        assertEquals(product.name, detail.name);
        assertNotNull(detail.specs);
        Page<ProductSummary> found = ok(done -> guest.products.list(
                new ProductQuery(product.name, null, ProductQuery.Sort.NEWEST), 1, done));
        assertTrue(found.pagination.total >= 1);
        assertEquals(AppError.NOT_FOUND,
                error((ResultCallback<Product> done) -> guest.products.get("missing", done)).code);
    }

    @Test
    public void orderFromCartUntilReceived() {
        App customer = new App().register(newEmail());
        ProductSummary product = customer.productInStock();
        ok((ResultCallback<Cart> done) -> customer.cart.add(product.id, 1, done));
        Cart cart = ok(done -> customer.cart.setQuantity(product.id, 2, done));
        CartLine line = cart.items.get(0);
        assertEquals(2 * product.price, line.lineTotal);
        assertEquals(AppError.QUANTITY_LIMIT, error((ResultCallback<Cart> done) ->
                customer.cart.add(product.id, 10, done)).code);

        OrderRequest selection = OrderRequest.fromCart(Collections.singletonList(product.id));
        Quote quote = ok(done -> customer.orders.quote(selection, done));
        assertTrue(quote.isOrderable());
        String key = UUID.randomUUID().toString();
        assertEquals(AppError.TOTAL_CHANGED, error((ResultCallback<Order> done) ->
                customer.orders.place(FORM.toOrder(selection, quote.total - 1, true), key, done))
                .code);
        Order placed = ok(done -> customer.orders.place(
                FORM.toOrder(selection, quote.total, true), key, done));
        assertEquals(quote.total, placed.total);
        assertTrue(ok(customer.cart::get).items.isEmpty());
        assertEquals("1 Kim Mã", ok(customer.addresses::getDefault).street);

        Order repeated = ok(done -> customer.orders.place(
                FORM.toOrder(selection, quote.total, true), key, done));
        assertEquals(placed.id, repeated.id);
        CheckoutForm other = new CheckoutForm("Khác", "0912345678", "D", "W", "S", "");
        AppError reused = error((ResultCallback<Order> done) -> customer.orders.place(
                other.toOrder(selection, quote.total, true), key, done));
        assertEquals(AppError.IDEMPOTENCY_KEY_REUSED, reused.code);
        assertEquals(placed.code, reused.detail("code"));

        App staff = admin();
        Order seen = ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.ACTIVE, placed.code, null, 1, done)).items.get(0);
        for (String expected : new String[]{"confirmed", "shipping", "delivered"}) {
            assertTrue(seen.allows(Order.ACTION_ADVANCE));
            Order before = seen;
            seen = ok(done -> staff.adminOrders.advance(before, done));
            assertEquals(expected, seen.status);
            assertEquals(AppError.INVALID_STATUS_CHANGE, error((ResultCallback<Order> done) ->
                    staff.adminOrders.advance(before, done)).code);
        }
        Order arrived = ok(done -> customer.orders.get(placed.id, done));
        assertTrue(arrived.allows(Order.ACTION_CONFIRM_RECEIVED));
        assertEquals("completed",
                ok((ResultCallback<Order> done) ->
                        customer.orders.confirmReceived(placed.id, done)).status);
        assertEquals(placed.id, ok((ResultCallback<Page<Order>> done) ->
                customer.orders.list(OrderGroup.COMPLETED, 1, done)).items.get(0).id);
    }

    @Test
    public void guestOrder() {
        App guest = new App();
        ProductSummary product = guest.productInStock();
        OrderRequest selection = OrderRequest.buyNow(product.id, 1);
        Quote quote = ok(done -> guest.orders.quote(selection, done));
        Order placed = ok(done -> guest.orders.place(
                FORM.toOrder(selection, quote.total, false), UUID.randomUUID().toString(), done));
        assertTrue(placed.isGuest);
        Order found = ok(done -> guest.orders.lookup(placed.code, "0912345678", done));
        assertEquals(placed.code, found.code);
        assertEquals(AppError.NOT_FOUND, error((ResultCallback<Order> done) ->
                guest.orders.lookup(placed.code, "0912345679", done)).code);
        assertTrue(error((ResultCallback<Page<Order>> done) ->
                guest.orders.list(OrderGroup.ACTIVE, 1, done)).isSignInRequired());

        App staff = admin();
        assertEquals("cancelled", ok((ResultCallback<Order> done) ->
                staff.adminOrders.cancel(placed.id, REASON, done)).status);
        assertEquals(product.stock,
                ok((ResultCallback<Product> done) -> guest.products.get(product.id, done)).stock);
    }

    @Test
    public void productManagement() {
        App staff = admin();
        ProductSpecs specs = new ProductSpecs();
        specs.ram = "8 GB";
        Product created = ok(done -> staff.products.create(
                input("Contract phone", "7", specs), done));
        assertEquals("8 GB", created.specs.ram);
        assertNotNull(ok((ResultCallback<Product> done) ->
                staff.products.uploadImage(created.id, PNG, "image/png", done)).imageUrl);

        ProductInput stale = input("Contract phone 2", "9", specs);
        stale.expectedStock = 6;
        assertEquals(AppError.STOCK_CHANGED, error((ResultCallback<Product> done) ->
                staff.products.update(created.id, stale, done)).code);
        ProductInput fresh = input("Contract phone 2", "9", specs);
        fresh.expectedStock = 7;
        Product updated = ok(done -> staff.products.update(created.id, fresh, done));
        assertEquals("Contract phone 2", updated.name);
        assertEquals(9, updated.stock);

        App customer = new App().register(newEmail());
        assertEquals(AppError.FORBIDDEN, error((ResultCallback<Void> done) ->
                customer.products.delete(created.id, done)).code);
        ok((ResultCallback<Void> done) -> staff.products.delete(created.id, done));
        assertEquals(AppError.NOT_FOUND, error((ResultCallback<Product> done) ->
                staff.products.get(created.id, done)).code);
    }

    private static App admin() {
        return new App().signIn("admin@goodphone.test", "admin-demo-1234");
    }

    private static ProductInput input(String name, String stock, ProductSpecs specs) {
        return new ProductForm(name, "OPPO", "1000000", stock).toInput(specs);
    }

    private static String newEmail() {
        return "contract-" + UUID.randomUUID() + "@goodphone.test";
    }

    private static <T> T ok(Consumer<ResultCallback<T>> call) {
        RecordingCallback<T> done = new RecordingCallback<>();
        call.accept(done);
        assertNull(done.error == null ? null : done.error.code, done.error);
        assertEquals(1, done.calls);
        return done.result;
    }

    private static <T> AppError error(Consumer<ResultCallback<T>> call) {
        RecordingCallback<T> done = new RecordingCallback<>();
        call.accept(done);
        assertNotNull("Expected an error", done.error);
        return done.error;
    }
}
