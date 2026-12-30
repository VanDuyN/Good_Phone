package com.example.goodphone.ui.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.User;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.ui.admin.AdminHomeActivity;
import com.example.goodphone.ui.admin.AdminOrdersActivity;
import com.example.goodphone.ui.admin.AdminOrdersViewModel;
import com.example.goodphone.ui.admin.AdminProductsActivity;
import com.example.goodphone.ui.admin.CustomerDetailActivity;
import com.example.goodphone.ui.admin.CustomerDetailViewModel;
import com.example.goodphone.ui.admin.CustomerListActivity;
import com.example.goodphone.ui.admin.DiscountEditActivity;
import com.example.goodphone.ui.admin.DiscountEditViewModel;
import com.example.goodphone.ui.admin.DiscountListActivity;
import com.example.goodphone.ui.admin.ProductEditActivity;
import com.example.goodphone.ui.admin.ProductEditViewModel;
import com.example.goodphone.ui.admin.ProductHistoryActivity;
import com.example.goodphone.ui.admin.ProductHistoryViewModel;
import com.example.goodphone.ui.admin.ProductPhotosActivity;
import com.example.goodphone.ui.admin.ProductPhotosViewModel;
import com.example.goodphone.ui.admin.SalesActivity;
import com.example.goodphone.ui.admin.StatsActivity;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.auth.PasswordResetActivity;
import com.example.goodphone.ui.auth.RegisterActivity;
import com.example.goodphone.ui.cart.CartActivity;
import com.example.goodphone.ui.chat.ChatActivity;
import com.example.goodphone.ui.chat.ChatListActivity;
import com.example.goodphone.ui.chat.ChatViewModel;
import com.example.goodphone.ui.checkout.CheckoutActivity;
import com.example.goodphone.ui.checkout.CheckoutViewModel;
import com.example.goodphone.ui.favourite.FavouriteListActivity;
import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.ui.order.DeliveryEditActivity;
import com.example.goodphone.ui.order.OrderDetailActivity;
import com.example.goodphone.ui.order.OrderDetailViewModel;
import com.example.goodphone.ui.order.OrdersActivity;
import com.example.goodphone.ui.product.CompareActivity;
import com.example.goodphone.ui.product.CompareViewModel;
import com.example.goodphone.ui.product.ProductDetailActivity;
import com.example.goodphone.ui.product.ProductDetailViewModel;
import com.example.goodphone.ui.product.ProductListActivity;
import com.example.goodphone.ui.product.ProductListViewModel;
import com.example.goodphone.ui.profile.AccountSecurityActivity;
import com.example.goodphone.ui.profile.ChangeEmailActivity;
import com.example.goodphone.ui.profile.ProfileActivity;
import com.example.goodphone.ui.review.ReviewListActivity;
import com.example.goodphone.ui.review.ReviewListViewModel;
import com.example.goodphone.ui.review.StaffReviewsActivity;
import com.example.goodphone.ui.review.StaffReviewsViewModel;

import java.util.ArrayList;
import java.util.List;

/** The only class that starts a screen of this app. */
public final class Navigator {
    /** The screens behind the bottom bar. */
    public enum Tab {
        HOME(HomeActivity.class),
        CART(CartActivity.class),
        ORDERS(OrdersActivity.class),
        PROFILE(ProfileActivity.class);

        private final Class<? extends Activity> screen;

        Tab(Class<? extends Activity> screen) {
            this.screen = screen;
        }

        public boolean isShownBy(@NonNull Activity activity) {
            return screen.isInstance(activity);
        }
    }

    private static final int NEW_START =
            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
    private static final int BACK_TO_EXISTING =
            Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP;

    private Navigator() {
    }

    /** The first screen for this user, with nothing behind it. A null user is a guest. */
    public static void start(@NonNull Activity from, @Nullable User user) {
        from.startActivity(firstScreen(from, user).addFlags(NEW_START));
    }

    /**
     * The first screen, fading in over the splash screen, which stays until then. As a new task it
     * would get an empty starting window from the system: a white moment between the two.
     */
    public static void startAfterSplash(@NonNull Activity splash, @Nullable User user) {
        if (!splash.isTaskRoot()) {
            start(splash, user);
            return;
        }
        splash.startActivity(firstScreen(splash, user), Motion.fadeToScreen(splash));
        splash.finish();
    }

    private static Intent firstScreen(Activity from, @Nullable User user) {
        return intent(from, user != null && user.isAdmin()
                ? AdminHomeActivity.class : HomeActivity.class);
    }

    public static void openLogin(@NonNull Context from) {
        from.startActivity(intent(from, LoginActivity.class));
    }

    /** After an admin signs out: the login screen, with nothing behind it. */
    public static void startAtLogin(@NonNull Activity from) {
        from.startActivity(intent(from, LoginActivity.class).addFlags(NEW_START));
    }

    /** After the session ended: the login screen, with the shop behind it. */
    public static void startAtLoginOverHome(@NonNull Activity from) {
        from.startActivities(new Intent[]{
                intent(from, HomeActivity.class).addFlags(NEW_START),
                intent(from, LoginActivity.class)});
    }

    public static void openRegister(@NonNull Context from) {
        from.startActivity(intent(from, RegisterActivity.class));
    }

    /** Back to the home screen that is already open. */
    public static void backToHome(@NonNull Context from) {
        from.startActivity(intent(from, HomeActivity.class).addFlags(BACK_TO_EXISTING));
    }

    /** Home stays at the bottom, so Back from any other tab leads there. */
    public static void openTab(@NonNull Activity from, @NonNull Tab tab) {
        Intent intent = intent(from, tab.screen).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        if (tab == Tab.HOME) {
            from.startActivity(intent.addFlags(BACK_TO_EXISTING));
            return;
        }
        from.startActivity(intent);
        if (!Tab.HOME.isShownBy(from)) {
            from.finish();
        }
    }

    /** The cart over the product that was just added, so that "back" returns to it. */
    public static void openCart(@NonNull Context from) {
        from.startActivity(intent(from, CartActivity.class));
    }

    public static void openBrand(@NonNull Context from, @NonNull String brand) {
        from.startActivity(intent(from, ProductListActivity.class)
                .putExtra(ProductListViewModel.ARG_BRAND, brand));
    }

    public static void openSearch(@NonNull Context from, @NonNull String text) {
        from.startActivity(intent(from, ProductListActivity.class)
                .putExtra(ProductListViewModel.ARG_SEARCH, text));
    }

    public static void openProduct(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, productId), Motion.fadeToScreen(from));
    }

    /** Shows another version in place of this one, so that "back" leaves the phone. */
    public static void switchProduct(@NonNull Activity from, @NonNull String productId) {
        openProduct(from, productId);
        from.finish();
    }

    /** The product list, where a tap picks the phone to compare this one with. */
    public static void chooseToCompare(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ProductListActivity.class)
                .putExtra(ProductListActivity.ARG_COMPARE_WITH, productId));
    }

    public static void compare(@NonNull Context from, @NonNull String firstId,
                               @NonNull String secondId) {
        from.startActivity(intent(from, CompareActivity.class)
                .putExtra(CompareViewModel.ARG_FIRST, firstId)
                .putExtra(CompareViewModel.ARG_SECOND, secondId));
    }

    public static void openProductPhotos(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ProductPhotosActivity.class)
                .putExtra(ProductPhotosViewModel.ARG_ID, productId));
    }

    public static void openProductHistory(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ProductHistoryActivity.class)
                .putExtra(ProductHistoryViewModel.ARG_ID, productId));
    }

    public static void openReviews(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ReviewListActivity.class)
                .putExtra(ReviewListViewModel.ARG_PRODUCT, productId));
    }

    public static void buyNow(@NonNull Context from, @NonNull String productId, int quantity) {
        from.startActivity(intent(from, CheckoutActivity.class)
                .putExtra(CheckoutViewModel.ARG_PRODUCT, productId)
                .putExtra(CheckoutViewModel.ARG_QUANTITY, quantity));
    }

    public static void checkOutCart(@NonNull Context from, @NonNull List<String> productIds) {
        from.startActivity(intent(from, CheckoutActivity.class)
                .putStringArrayListExtra(CheckoutViewModel.ARG_CART_PRODUCTS,
                        new ArrayList<>(productIds)));
    }

    public static void openOrder(@NonNull Context from, @NonNull String id, boolean staff) {
        from.startActivity(intent(from, OrderDetailActivity.class)
                .putExtra(OrderDetailViewModel.ARG_ID, id)
                .putExtra(OrderDetailViewModel.ARG_STAFF, staff));
    }

    /** Corrects where an order goes, as its customer or as staff. */
    public static void editDelivery(@NonNull Context from, @NonNull String id, boolean staff) {
        from.startActivity(intent(from, DeliveryEditActivity.class)
                .putExtra(OrderDetailViewModel.ARG_ID, id)
                .putExtra(OrderDetailViewModel.ARG_STAFF, staff));
    }

    /** A guest's order, found by its code and the phone number it was placed with. */
    public static void lookUpOrder(@NonNull Context from, @NonNull String code,
                                   @NonNull String phone) {
        from.startActivity(intent(from, OrderDetailActivity.class)
                .putExtra(OrderDetailViewModel.ARG_CODE, code)
                .putExtra(OrderDetailViewModel.ARG_PHONE, phone));
    }

    public static void openProfile(@NonNull Context from) {
        from.startActivity(intent(from, ProfileActivity.class));
    }

    public static void openPasswordReset(@NonNull Context from) {
        from.startActivity(intent(from, PasswordResetActivity.class));
    }

    public static void openAccountSecurity(@NonNull Context from) {
        from.startActivity(intent(from, AccountSecurityActivity.class));
    }

    public static void openChangeEmail(@NonNull Context from) {
        from.startActivity(intent(from, ChangeEmailActivity.class));
    }

    public static void openFavourites(@NonNull Context from) {
        from.startActivity(intent(from, FavouriteListActivity.class));
    }

    /** The signed-in customer's own chat with the shop. */
    public static void openSupportChat(@NonNull Context from) {
        from.startActivity(intent(from, ChatActivity.class));
    }

    /** Every customer's chat, for staff. */
    public static void openChats(@NonNull Context from) {
        from.startActivity(intent(from, ChatListActivity.class));
    }

    /** One customer's chat, for staff. */
    public static void openCustomerChat(@NonNull Context from, @NonNull String customerId,
                                        @NonNull String customerName) {
        from.startActivity(intent(from, ChatActivity.class)
                .putExtra(ChatViewModel.ARG_CUSTOMER, customerId)
                .putExtra(ChatViewModel.ARG_NAME, customerName));
    }

    public static void openAdminProducts(@NonNull Context from) {
        from.startActivity(intent(from, AdminProductsActivity.class));
    }

    public static void openAdminOrders(@NonNull Context from) {
        from.startActivity(intent(from, AdminOrdersActivity.class));
    }

    public static void openSales(@NonNull Context from) {
        from.startActivity(intent(from, SalesActivity.class));
    }

    public static void openStats(@NonNull Context from) {
        from.startActivity(intent(from, StatsActivity.class));
    }

    public static void openCustomers(@NonNull Context from) {
        from.startActivity(intent(from, CustomerListActivity.class));
    }

    public static void openCustomer(@NonNull Context from, @NonNull String customerId) {
        from.startActivity(intent(from, CustomerDetailActivity.class)
                .putExtra(CustomerDetailViewModel.ARG_ID, customerId));
    }

    public static void openCustomerOrders(@NonNull Context from, @NonNull String customerId,
                                          @NonNull String customerName) {
        from.startActivity(intent(from, AdminOrdersActivity.class)
                .putExtra(AdminOrdersViewModel.ARG_CUSTOMER, customerId)
                .putExtra(AdminOrdersViewModel.ARG_CUSTOMER_NAME, customerName));
    }

    /** Orders whose return is at one step. */
    public static void openReturns(@NonNull Context from, @NonNull String returnStatus) {
        from.startActivity(intent(from, AdminOrdersActivity.class)
                .putExtra(AdminOrdersViewModel.ARG_RETURN, returnStatus));
    }

    public static void openAllReviews(@NonNull Context from) {
        from.startActivity(intent(from, StaffReviewsActivity.class));
    }

    /** The shop shows no reviews of a hidden product; only staff can still read them. */
    public static void openHiddenProductReviews(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, StaffReviewsActivity.class)
                .putExtra(StaffReviewsViewModel.ARG_PRODUCT, productId));
    }

    public static void openDiscounts(@NonNull Context from) {
        from.startActivity(intent(from, DiscountListActivity.class));
    }

    public static void editDiscount(@NonNull Context from, @NonNull Discount discount) {
        from.startActivity(intent(from, DiscountEditActivity.class)
                .putExtra(DiscountEditViewModel.ARG_FORM, DiscountForm.of(discount)));
    }

    public static void addDiscount(@NonNull Context from) {
        from.startActivity(intent(from, DiscountEditActivity.class));
    }

    public static void addProduct(@NonNull Context from) {
        from.startActivity(intent(from, ProductEditActivity.class));
    }

    public static void editProduct(@NonNull Context from, @NonNull String productId) {
        from.startActivity(intent(from, ProductEditActivity.class)
                .putExtra(ProductEditViewModel.ARG_ID, productId));
    }

    private static Intent intent(Context from, Class<? extends Activity> screen) {
        return new Intent(from, screen);
    }
}
