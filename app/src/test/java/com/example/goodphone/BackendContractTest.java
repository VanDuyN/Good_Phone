package com.example.goodphone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Brand;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Photo;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.model.ReviewInput;
import com.example.goodphone.data.model.ReviewPage;
import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.repo.DiscountRepository;
import com.example.goodphone.data.repo.FavouriteRepository;
import com.example.goodphone.data.repo.OrderFilter;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.repo.StockAlertRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.domain.ProductForm;
import com.example.goodphone.domain.SalesPeriod;

import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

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
        final ReviewRepository reviews = new ReviewRepository(api);
        final FavouriteRepository favourites = new FavouriteRepository(api);
        final StockAlertRepository alerts = new StockAlertRepository(api);
        final CustomerRepository customers = new CustomerRepository(api);
        final DiscountRepository discounts = new DiscountRepository(api);
        final StatsRepository stats = new StatsRepository(api);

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
        for (ProductSummary other : ok((ResultCallback<ItemList<ProductSummary>> done) ->
                guest.products.related(product.id, done)).items) {
            assertNotEquals(product.id, other.id);
        }
        Page<ProductSummary> found = ok(done -> guest.products.list(
                new ProductQuery(product.name, null, ProductQuery.Sort.NEWEST), 1, done));
        assertTrue(found.pagination.total >= 1);
        assertFalse(ok((ResultCallback<Page<ProductSummary>> done) -> guest.products.list(
                new ProductQuery(null, null, ProductQuery.Sort.TOP_RATED), 1, done))
                .items.isEmpty());
        Page<ProductSummary> bargains = ok(done -> guest.products.list(
                new ProductQuery(null, null, ProductQuery.Sort.PRICE_ASC)
                        .withPrice(ProductQuery.Price.FROM_20_MILLION).withOnSaleOnly(true),
                1, done));
        for (ProductSummary bargain : bargains.items) {
            assertTrue(bargain.price >= 20_000_000 && bargain.originalPrice != null);
        }
        Brand brand = ok(guest.products::brands).items.get(0);
        Page<ProductSummary> ofBrand = ok(done -> guest.products.list(
                new ProductQuery(null, brand.name, ProductQuery.Sort.NEWEST), 1, done));
        assertEquals(brand.productCount, ofBrand.pagination.total);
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
        ok((ResultCallback<Cart> done) -> customer.cart.add(product.id, 1, done));
        assertTrue(ok(customer.cart::clear).items.isEmpty());
        assertEquals("1 Kim Mã", ok(customer.addresses::getDefault).street);

        Order repeated = ok(done -> customer.orders.place(
                FORM.toOrder(selection, quote.total, true), key, done));
        assertEquals(placed.id, repeated.id);
        CheckoutForm other = new CheckoutForm("Khác", "0912345678", "D", "W", "S", "");
        AppError reused = error((ResultCallback<Order> done) -> customer.orders.place(
                other.toOrder(selection, quote.total, true), key, done));
        assertEquals(AppError.IDEMPOTENCY_KEY_REUSED, reused.code);
        assertEquals(placed.code, reused.detail("code"));

        assertTrue(placed.allows(Order.ACTION_CHANGE_DELIVERY));
        Order moved = ok(done -> customer.orders.changeDelivery(
                placed.id, other.toDelivery(placed.shippingAddress.city), done));
        assertEquals("Khác", moved.recipientName);
        assertEquals("S", moved.shippingAddress.street);
        assertEquals(placed.shippingAddress.city, moved.shippingAddress.city);
        assertEquals("", moved.note == null ? "" : moved.note);

        App staff = admin();
        Order seen = ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.ACTIVE, placed.code, new OrderFilter(null), 1, done)).items.get(0);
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
    public void discountCodes() {
        App staff = admin();
        DiscountForm form = new DiscountForm();
        form.code = "c-" + UUID.randomUUID().toString().substring(0, 8);
        form.value = "1000";
        form.maxUses = "1";
        form.startsOn = "01/01/2026";
        assertEquals(DiscountForm.Problem.NONE, form.check());
        Discount made = ok((ResultCallback<Discount> done) ->
                staff.discounts.create(form.toInput(), done));
        assertEquals(form.code.toUpperCase(java.util.Locale.ROOT), made.code);
        assertEquals("2026-01-01", made.startsOn);
        assertTrue(made.isActive);
        assertEquals(AppError.DISCOUNT_EXISTS, error((ResultCallback<Discount> done) ->
                staff.discounts.create(form.toInput(), done)).code);
        assertEquals(made.code, ok((ResultCallback<Page<Discount>> done) ->
                staff.discounts.list(1, done)).items.get(0).code);

        App guest = new App();
        OrderRequest selection = OrderRequest.buyNow(guest.productInStock().id, 1);
        long before = ok((ResultCallback<Quote> done) ->
                guest.orders.quote(selection, done)).total;
        selection.discountCode = form.code;
        ok((ResultCallback<Discount> done) ->
                staff.discounts.setActive(made.code, false, done));
        assertEquals(AppError.DISCOUNT_NOT_VALID, error((ResultCallback<Quote> done) ->
                guest.orders.quote(selection, done)).code);
        ok((ResultCallback<Discount> done) -> staff.discounts.setActive(made.code, true, done));
        Quote quote = ok(done -> guest.orders.quote(selection, done));
        assertEquals(1000, quote.discount);
        assertEquals(before - 1000, quote.total);
        Order placed = ok(done -> guest.orders.place(
                FORM.toOrder(selection, quote.total, false), UUID.randomUUID().toString(), done));
        assertEquals(made.code, placed.discountCode);
        assertEquals(quote.total, placed.total);
        assertEquals(AppError.DISCOUNT_NOT_VALID, error((ResultCallback<Quote> done) ->
                guest.orders.quote(selection, done)).code);
    }

    @Test
    public void changingADiscountCode() {
        App staff = admin();
        DiscountForm form = new DiscountForm();
        form.code = "E-" + UUID.randomUUID().toString().substring(0, 8);
        form.percent = true;
        form.value = "10";
        form.maxAmount = "1000";
        form.maxUses = "5";
        form.endsOn = "31/12/2099";
        Discount made = ok((ResultCallback<Discount> done) ->
                staff.discounts.create(form.toInput(), done));
        assertFalse(made.oncePerCustomer);

        DiscountForm changed = DiscountForm.of(made);
        changed.maxAmount = "2000";
        changed.maxUses = "";
        changed.endsOn = "";
        changed.oncePerCustomer = true;
        Discount after = ok((ResultCallback<Discount> done) ->
                staff.discounts.change(made.code, changed.toLimits(), done));
        assertEquals((Long) 2000L, after.maxAmount);
        assertNull(after.maxUses);
        assertNull(after.endsOn);
        assertTrue(after.oncePerCustomer);

        App guest = new App();
        OrderRequest selection = OrderRequest.buyNow(guest.productInStock().id, 1);
        selection.discountCode = made.code;
        assertEquals(AppError.DISCOUNT_NOT_VALID, error((ResultCallback<Quote> done) ->
                guest.orders.quote(selection, done)).code);
        App customer = new App().register(newEmail());
        assertEquals(2000, ok((ResultCallback<Quote> done) ->
                customer.orders.quote(selection, done)).discount);

        DiscountForm amount = new DiscountForm();
        amount.code = "F-" + UUID.randomUUID().toString().substring(0, 8);
        amount.value = "1000";
        Discount plain = ok((ResultCallback<Discount> done) ->
                staff.discounts.create(amount.toInput(), done));
        ok((ResultCallback<Discount> done) -> staff.discounts.change(
                plain.code, DiscountForm.of(plain).toLimits(), done));
    }

    @Test
    public void productHistory() {
        App staff = admin();
        Product made = ok((ResultCallback<Product> done) -> staff.products.create(
                input("History " + UUID.randomUUID(), "3", new ProductSpecs()), done));
        ProductInput cheaper = new ProductInput();
        cheaper.price = made.price - 1000;
        ok((ResultCallback<Product> done) -> staff.products.update(made.id, cheaper, done));

        List<ProductEvent> events = ok((ResultCallback<Page<ProductEvent>> done) ->
                staff.products.history(made.id, 1, done)).items;
        assertEquals(2, events.size());
        assertEquals(ProductEvent.CREATED, events.get(1).action);
        ProductEvent.Change change = events.get(0).changes.get(0);
        assertEquals("price", change.field);
        assertEquals(made.price, ((Number) change.from).longValue());
        assertEquals(made.price - 1000, ((Number) change.to).longValue());
        ok((ResultCallback<Void> done) -> staff.products.delete(made.id, done));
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
        CheckoutForm corrected = new CheckoutForm("Khác", "0912345679", "D", "W", "S", "N");
        Order moved = ok(done -> staff.adminOrders.changeDelivery(
                placed.id, corrected.toDelivery(null), done));
        assertEquals("0912345679", moved.phone);
        assertEquals("admin", moved.deliveryChange.by);
        assertEquals("guest", moved.history.get(0).by);
        assertEquals("N", moved.note);
        assertEquals("cancelled", ok((ResultCallback<Order> done) ->
                staff.adminOrders.cancel(placed.id, REASON, done)).status);
        assertEquals(product.stock,
                ok((ResultCallback<Product> done) -> guest.products.get(product.id, done)).stock);

        Order regretted = ok(done -> guest.orders.place(
                FORM.toOrder(selection, quote.total, false), UUID.randomUUID().toString(), done));
        assertTrue(regretted.allows(Order.ACTION_CANCEL_BY_LOOKUP));
        Order dropped = ok(done ->
                guest.orders.cancelAsGuest(regretted.code, "0912345678", REASON, done));
        assertEquals("cancelled", dropped.status);
        assertFalse(dropped.allows(Order.ACTION_CANCEL_BY_LOOKUP));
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

        Photo extra = ok((ResultCallback<Product> done) ->
                staff.products.addPhoto(created.id, PNG, "image/png", done))
                .photos.get(0);
        assertEquals(2, ok((ResultCallback<Product> done) ->
                staff.products.get(created.id, done)).allPhotos().size());
        ok((ResultCallback<Void> done) ->
                staff.products.deletePhoto(created.id, extra.id, done));

        ProductInput stale = input("Contract phone 2", "9", specs);
        stale.expectedStock = 6;
        assertEquals(AppError.STOCK_CHANGED, error((ResultCallback<Product> done) ->
                staff.products.update(created.id, stale, done)).code);
        ProductInput fresh = input("Contract phone 2", "9", specs);
        fresh.expectedStock = 7;
        Product updated = ok(done -> staff.products.update(created.id, fresh, done));
        assertEquals("Contract phone 2", updated.name);
        assertEquals(9, updated.stock);

        String model = "Contract " + UUID.randomUUID();
        ProductInput small = input("Contract phone 2", "9", specs);
        small.model = model;
        small.versionName = "128 GB";
        ok((ResultCallback<Product> done) -> staff.products.update(created.id, small, done));
        ProductInput large = input("Contract phone 2 large", "3", specs);
        large.model = model;
        large.versionName = "256 GB";
        large.price = 1_100_000L;
        Product other = ok(done -> staff.products.create(large, done));
        assertTrue(other.hasOtherVersions());
        assertEquals(created.id, other.versions.get(0).id);
        assertEquals("256 GB", other.versions.get(1).versionName);
        assertFalse(ok((ResultCallback<Product> done) -> staff.products.update(other.id,
                input("Contract phone 2 large", "3", specs), done)).hasOtherVersions());

        ProductInput hide = new ProductInput();
        hide.isHidden = true;
        assertTrue(ok((ResultCallback<Product> done) ->
                staff.products.update(created.id, hide, done)).isHidden);
        assertEquals(AppError.NOT_FOUND, error((ResultCallback<Product> done) ->
                staff.products.get(created.id, done)).code);
        assertEquals("Contract phone 2", ok((ResultCallback<Product> done) ->
                staff.products.getAny(created.id, done)).name);
        assertTrue(ok((ResultCallback<Page<ProductSummary>> done) -> staff.products.listAll(
                new ProductQuery(null, null, ProductQuery.Sort.NEWEST).withHiddenOnly(true),
                1, done)).items.stream().anyMatch(hidden -> hidden.id.equals(created.id)));

        assertTrue(ok((ResultCallback<Page<Review>> done) ->
                staff.reviews.listAll(created.id, false, 1, done)).items.isEmpty());

        App customer = new App().register(newEmail());
        assertEquals(AppError.FORBIDDEN, error((ResultCallback<Void> done) ->
                customer.products.delete(created.id, done)).code);
        ok((ResultCallback<Void> done) -> staff.products.delete(created.id, done));
        assertEquals(AppError.NOT_FOUND, error((ResultCallback<Product> done) ->
                staff.products.get(created.id, done)).code);
    }

    @Test
    public void stockAlerts() {
        App staff = admin();
        App customer = new App().register(newEmail());
        String soldOut = ok((ResultCallback<Product> done) -> staff.products.create(
                input("Contract sold out", "0", new ProductSpecs()), done)).id;
        ok((ResultCallback<Void> done) -> customer.alerts.set(soldOut, true, done));
        assertTrue(ok((ResultCallback<Boolean> done) ->
                customer.alerts.isWaiting(soldOut, done)));
        ok((ResultCallback<Void> done) -> customer.alerts.set(soldOut, false, done));
        assertFalse(ok((ResultCallback<Boolean> done) ->
                customer.alerts.isWaiting(soldOut, done)));
        String inStock = customer.productInStock().id;
        assertEquals(AppError.IN_STOCK, error((ResultCallback<Void> done) ->
                customer.alerts.set(inStock, true, done)).code);
        ok((ResultCallback<Void> done) -> staff.products.delete(soldOut, done));
    }

    @Test
    public void favourites() {
        App customer = new App().register(newEmail());
        String product = customer.productInStock().id;
        ok((ResultCallback<Void> done) -> customer.favourites.set(product, true, done));
        assertEquals(Collections.singleton(product), ok(customer.favourites::ids));
        assertEquals(product, ok((ResultCallback<Page<ProductSummary>> done) ->
                customer.favourites.list(1, done)).items.get(0).id);
        ok((ResultCallback<Void> done) -> customer.favourites.set(product, false, done));
        assertTrue(ok(customer.favourites::ids).isEmpty());
    }

    @Test
    public void reviewOfAReceivedProduct() {
        App customer = new App().register(newEmail());
        String product = customer.productInStock().id;
        assertFalse(ok((ResultCallback<MyReview> done) ->
                customer.reviews.mine(product, done)).canReview);
        assertEquals(AppError.NOT_PURCHASED, error((ResultCallback<Review> done) ->
                customer.reviews.save(product, new ReviewInput(5, "Tốt"), done)).code);

        receive(customer, product);
        assertTrue(ok((ResultCallback<MyReview> done) ->
                customer.reviews.mine(product, done)).canReview);
        Review written = ok(done ->
                customer.reviews.save(product, new ReviewInput(4, "Tốt"), done));
        Review replaced = ok(done ->
                customer.reviews.save(product, new ReviewInput(5, null), done));
        assertEquals(written.id, replaced.id);
        assertFalse(replaced.hasComment());
        ReviewPage fiveStars = ok(done -> customer.reviews.list(product, 5, 1, done));
        assertEquals(written.id, fiveStars.items.get(0).id);
        assertEquals(fiveStars.pagination.total, fiveStars.count(5));
        assertTrue(fiveStars.countAll() >= fiveStars.count(5));

        App staff = admin();
        ok((ResultCallback<Review> done) -> staff.reviews.reply(written.id, "Cảm ơn bạn", done));
        assertEquals("Cảm ơn bạn", ok((ResultCallback<ReviewPage> done) ->
                customer.reviews.list(product, 5, 1, done)).items.get(0).replyText());
        ok((ResultCallback<Void> done) -> staff.reviews.deleteReply(written.id, done));
        Review waiting = ok((ResultCallback<Page<Review>> done) ->
                staff.reviews.listAll(null, true, 1, done)).items.get(0);
        assertEquals(written.id, waiting.id);
        assertEquals(product, waiting.product.id);
        assertTrue(ok((ResultCallback<Page<Review>> done) -> staff.reviews.listAll(
                product, false, 1, done)).items.stream()
                .allMatch(review -> review.product.id.equals(product)));
        ok((ResultCallback<Void> done) -> staff.reviews.delete(written.id, done));
        assertNull(ok((ResultCallback<MyReview> done) ->
                customer.reviews.mine(product, done)).review);
        ok((ResultCallback<Void> done) -> customer.reviews.deleteMine(product, done));
    }

    @Test
    public void customersAndFigures() {
        App staff = admin();
        Stats before = ok(staff.stats::get);
        String email = newEmail();
        App customer = new App().register(email);
        receive(customer, customer.productInStock().id);

        Customer found = ok((ResultCallback<Page<Customer>> done) ->
                staff.customers.list(email, true, false, 1, done)).items.get(0);
        assertEquals(email, found.email);
        assertEquals(1, found.orderCount);
        assertTrue(found.hasSameContent(ok((ResultCallback<Customer> done) ->
                staff.customers.get(found.id, done))));
        List<Order> theirs = ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.COMPLETED, "", new OrderFilter(found.id), 1, done)).items;
        assertEquals(1, theirs.size());
        String code = theirs.get(0).code;
        assertEquals(1, ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.COMPLETED, code, new OrderFilter(null)
                        .withSort(OrderFilter.Sort.HIGHEST_TOTAL)
                        .withPeriod(OrderFilter.Period.TODAY)
                        .withBuyer(OrderFilter.Buyer.WITH_ACCOUNT), 1, done)).pagination.total);
        assertEquals(0, ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.COMPLETED, code, new OrderFilter(null)
                        .withBuyer(OrderFilter.Buyer.GUEST), 1, done)).pagination.total);

        assertTrue(ok((ResultCallback<Customer> done) ->
                staff.customers.setBlocked(found.id, true, done)).isBlocked);
        assertEquals(1, ok((ResultCallback<Page<Customer>> done) ->
                staff.customers.list(email, false, true, 1, done)).items.size());
        assertEquals(AppError.ACCOUNT_BLOCKED, error((ResultCallback<User> done) ->
                new App().auth.login(email, "first-Pass-123", done)).code);
        assertFalse(ok((ResultCallback<Customer> done) ->
                staff.customers.setBlocked(found.id, false, done)).isBlocked);
        assertEquals(0, ok((ResultCallback<Page<Customer>> done) ->
                staff.customers.list(email, false, true, 1, done)).items.size());
        customer.signIn(email, "first-Pass-123");

        Stats after = ok(staff.stats::get);
        assertEquals(7, after.salesByDay.size());
        assertTrue(after.revenueToday >= before.revenueToday + found.totalSpent);
        assertEquals(AppError.FORBIDDEN, error((ResultCallback<Stats> done) ->
                customer.stats.get(done)).code);
    }

    @Test
    public void mailedCodesAndAccountDeletion() {
        String email = newEmail();
        App customer = new App().register(email);
        ok((ResultCallback<Void> done) -> customer.auth.requestPasswordReset(email, done));
        assertEquals(AppError.INVALID_RESET_CODE, error((ResultCallback<Void> done) ->
                customer.auth.resetPassword(email, "00000000", "second-Pass-123", done)).code);

        String wanted = newEmail();
        assertEquals(AppError.INVALID_CREDENTIALS, error((ResultCallback<Void> done) ->
                customer.auth.requestEmailChange(wanted, "wrong-Pass-123", done)).code);
        ok((ResultCallback<Void> done) ->
                customer.auth.requestEmailChange(wanted, "first-Pass-123", done));
        assertEquals(AppError.INVALID_EMAIL_CODE, error((ResultCallback<User> done) ->
                customer.auth.confirmEmailChange("00000000", done)).code);
        assertEquals(email, ok(customer.auth::refreshProfile).email);

        assertEquals(AppError.INVALID_CREDENTIALS, error((ResultCallback<Void> done) ->
                customer.auth.deleteAccount("wrong-Pass-123", done)).code);
        ok((ResultCallback<Void> done) -> customer.auth.deleteAccount("first-Pass-123", done));
        assertNull(customer.sessions.current());
        assertEquals(AppError.INVALID_CREDENTIALS, error((ResultCallback<User> done) ->
                customer.auth.login(email, "first-Pass-123", done)).code);
    }

    /** Buys one of the product and has it delivered. */
    @Test
    public void salesOfAPeriod() {
        App customer = new App().register(newEmail());
        String productId = customer.productInStock().id;
        receive(customer, productId);

        App staff = admin();
        for (SalesPeriod period : SalesPeriod.values()) {
            long now = System.currentTimeMillis();
            SalesReport report = ok((ResultCallback<SalesReport> done) ->
                    staff.stats.sales(period.from(now), period.to(now), done));
            assertEquals(period.from(now), report.from);
            assertEquals(period.to(now), report.days.get(report.days.size() - 1).day);
            if (period == SalesPeriod.THIS_MONTH) {
                assertTrue(report.orders >= 1);
                assertFalse(report.topProducts.isEmpty());
                byte[] file = ok((ResultCallback<byte[]> done) ->
                        staff.adminOrders.export(period.from(now), period.to(now), done));
                String csv = new String(file, StandardCharsets.UTF_8);
                assertTrue(csv, csv.split("\n").length > 1);
            }
        }
        assertEquals(AppError.FORBIDDEN, error((ResultCallback<byte[]> done) ->
                customer.adminOrders.export("2026-01-01", "2026-01-02", done)).code);
    }

    @Test
    public void sendingAnOrderBack() {
        App customer = new App().register(newEmail());
        String id = receive(customer, customer.productInStock().id);
        Order delivered = ok((ResultCallback<Order> done) -> customer.orders.get(id, done));
        assertTrue(delivered.allows(Order.ACTION_REQUEST_RETURN));
        assertNull(delivered.returned);

        Order asked = ok((ResultCallback<Order> done) ->
                customer.orders.requestReturn(id, REASON, done));
        assertEquals("requested", asked.returned.status);
        assertEquals(AppError.RETURN_NOT_POSSIBLE, error((ResultCallback<Order> done) ->
                customer.orders.requestReturn(id, REASON, done)).code);

        App staff = admin();
        assertTrue(ok(staff.stats::get).openReturns.requested >= 1);
        assertEquals(1, ok((ResultCallback<Page<Order>> done) -> staff.adminOrders.list(
                OrderGroup.COMPLETED, asked.code, new OrderFilter(null).withReturn("requested"),
                1, done)).pagination.total);
        Order accepted = ok((ResultCallback<Order> done) ->
                staff.adminOrders.acceptReturn(id, done));
        assertTrue(accepted.allows(Order.ACTION_REFUND_RETURN));
        assertFalse(accepted.allows(Order.ACTION_REJECT_RETURN));
        Order refunded = ok((ResultCallback<Order> done) ->
                staff.adminOrders.refundReturn(id, true, done));
        assertEquals("refunded", refunded.returned.status);
        assertEquals("refunded", refunded.payment.status);

        String other = receive(customer, customer.productInStock().id);
        ok((ResultCallback<Order> done) -> customer.orders.requestReturn(other, REASON, done));
        assertEquals(REASON, ok((ResultCallback<Order> done) ->
                staff.adminOrders.rejectReturn(other, REASON, done)).returned.answer);
    }

    private static String receive(App customer, String productId) {
        OrderRequest selection = OrderRequest.buyNow(productId, 1);
        Quote quote = ok(done -> customer.orders.quote(selection, done));
        Order order = ok(done -> customer.orders.place(FORM.toOrder(selection, quote.total, false),
                UUID.randomUUID().toString(), done));
        App staff = admin();
        for (int step = 0; step < 3; step++) {
            Order current = order;
            order = ok(done -> staff.adminOrders.advance(current, done));
        }
        String id = order.id;
        ok((ResultCallback<Order> done) -> customer.orders.confirmReceived(id, done));
        return id;
    }

    private static App admin() {
        return new App().signIn("admin@goodphone.test", "admin-demo-1234");
    }

    private static ProductInput input(String name, String stock, ProductSpecs specs) {
        return new ProductForm(name, "OPPO", "1000000", "1200000", stock).toInput(specs);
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
