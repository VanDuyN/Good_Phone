package com.example.goodphone.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import com.example.goodphone.R;
import com.example.goodphone.ui.admin.*;
import com.example.goodphone.ui.admin.AdminHomeActivity;
import com.example.goodphone.ui.admin.AdminOrdersActivity;
import com.example.goodphone.ui.admin.AdminProductsActivity;
import com.example.goodphone.ui.admin.CustomerDetailActivity;
import com.example.goodphone.ui.admin.CustomerDetailViewModel;
import com.example.goodphone.ui.admin.CustomerListActivity;
import com.example.goodphone.ui.admin.DiscountEditActivity;
import com.example.goodphone.ui.admin.DiscountListActivity;
import com.example.goodphone.ui.admin.ProductEditActivity;
import com.example.goodphone.ui.admin.ProductEditViewModel;
import com.example.goodphone.ui.admin.ProductHistoryActivity;
import com.example.goodphone.ui.admin.ProductHistoryViewModel;
import com.example.goodphone.ui.admin.ProductPhotosActivity;
import com.example.goodphone.ui.admin.ProductPhotosViewModel;
import com.example.goodphone.ui.admin.SalesActivity;
import com.example.goodphone.ui.admin.StatsActivity;
import com.example.goodphone.ui.auth.*;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.auth.PasswordResetActivity;
import com.example.goodphone.ui.auth.RegisterActivity;
import com.example.goodphone.ui.auth.SplashActivity;
import com.example.goodphone.ui.cart.*;
import com.example.goodphone.ui.cart.CartActivity;
import com.example.goodphone.ui.checkout.*;
import com.example.goodphone.ui.chat.ChatActivity;
import com.example.goodphone.ui.chat.ChatListActivity;
import com.example.goodphone.ui.chat.ChatViewModel;
import com.example.goodphone.ui.checkout.CheckoutActivity;
import com.example.goodphone.ui.checkout.CheckoutViewModel;
import com.example.goodphone.ui.favourite.*;
import com.example.goodphone.ui.favourite.FavouriteListActivity;
import com.example.goodphone.ui.home.*;
import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.ui.order.*;
import com.example.goodphone.ui.order.DeliveryEditActivity;
import com.example.goodphone.ui.order.OrderDetailActivity;
import com.example.goodphone.ui.order.OrderDetailViewModel;
import com.example.goodphone.ui.order.OrdersActivity;
import com.example.goodphone.ui.product.*;
import com.example.goodphone.ui.product.ProductDetailActivity;
import com.example.goodphone.ui.product.ProductDetailViewModel;
import com.example.goodphone.ui.product.ProductListActivity;
import com.example.goodphone.ui.product.ProductListViewModel;
import com.example.goodphone.ui.profile.*;
import com.example.goodphone.ui.profile.AccountSecurityActivity;
import com.example.goodphone.ui.profile.ChangeEmailActivity;
import com.example.goodphone.ui.profile.ProfileActivity;
import com.example.goodphone.ui.review.*;
import com.example.goodphone.ui.review.ReviewListActivity;
import com.example.goodphone.ui.review.ReviewListViewModel;
import com.example.goodphone.ui.review.StaffReviewsActivity;

import dagger.hilt.android.testing.HiltAndroidRule;
import dagger.hilt.android.testing.HiltAndroidTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.runner.RunWith;
import org.robolectric.ParameterizedRobolectricTestRunner;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Every screen opens, and survives a backend that is empty, broken or slow to come back. */
@HiltAndroidTest
@RunWith(ParameterizedRobolectricTestRunner.class)
public class ScreenSmokeTest {
    private static final String ID = "26a2ad76-4548-4daa-8d48-dc4fa2cfad2a";
    private static final String OTHER_ID = "7c1f0a52-93be-4d0e-8a35-2f6d1be0c9e4";

    @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
    public static Collection<Object[]> screens() {
        return Arrays.asList(
                screen(SplashActivity.class, null),
                screen(LoginActivity.class, null),
                screen(RegisterActivity.class, null),
                screen(PasswordResetActivity.class, null),
                screen(HomeActivity.class, null),
                screen(ProductListActivity.class, null, ProductListViewModel.ARG_BRAND, "iPhone"),
                screen(ProductDetailActivity.class, "customer", ProductDetailViewModel.ARG_ID, ID),
                screen(ProductListActivity.class, null, ProductListActivity.ARG_COMPARE_WITH, ID),
                screen(CompareActivity.class, null, CompareViewModel.ARG_FIRST, ID,
                        CompareViewModel.ARG_SECOND, OTHER_ID),
                screen(ReviewListActivity.class, "customer", ReviewListViewModel.ARG_PRODUCT, ID),
                screen(FavouriteListActivity.class, "customer"),
                screen(CartActivity.class, "customer"),
                screen(CheckoutActivity.class, "customer", CheckoutViewModel.ARG_PRODUCT, ID,
                        CheckoutViewModel.ARG_QUANTITY, 1),
                screen(OrdersActivity.class, "customer"),
                screen(OrderDetailActivity.class, "customer", OrderDetailViewModel.ARG_ID, ID,
                        OrderDetailViewModel.ARG_STAFF, false),
                screen(ProfileActivity.class, "customer"),
                screen(AccountSecurityActivity.class, "customer"),
                screen(ChangeEmailActivity.class, "customer"),
                screen(AdminHomeActivity.class, "admin"),
                screen(AdminProductsActivity.class, "admin"),
                screen(ProductEditActivity.class, "admin", ProductEditViewModel.ARG_ID, ID),
                screen(ProductPhotosActivity.class, "admin", ProductPhotosViewModel.ARG_ID, ID),
                screen(DeliveryEditActivity.class, "customer", OrderDetailViewModel.ARG_ID, ID,
                        OrderDetailViewModel.ARG_STAFF, false),
                new Object[]{"OrderDetailActivityStaff", OrderDetailActivity.class, "admin",
                        new Object[]{OrderDetailViewModel.ARG_ID, ID,
                                OrderDetailViewModel.ARG_STAFF, true}},
                screen(AdminOrdersActivity.class, "admin"),
                screen(ProductHistoryActivity.class, "admin", ProductHistoryViewModel.ARG_ID, ID),
                screen(StaffReviewsActivity.class, "admin"),
                screen(CustomerListActivity.class, "admin"),
                screen(CustomerDetailActivity.class, "admin", CustomerDetailViewModel.ARG_ID, ID),
                screen(ChatActivity.class, "customer"),
                new Object[]{"ChatActivityStaff", ChatActivity.class, "admin",
                        new Object[]{ChatViewModel.ARG_CUSTOMER, ID,
                                ChatViewModel.ARG_NAME, "Nguyễn An"}},
                screen(ChatListActivity.class, "admin"),
                screen(DiscountListActivity.class, "admin"),
                screen(DiscountEditActivity.class, "admin"),
                screen(StatsActivity.class, "admin"),
                screen(SalesActivity.class, "admin"));
    }

    private static Object[] screen(Class<? extends Activity> type, String role, Object... extras) {
        return new Object[]{type.getSimpleName(), type, role, extras};
    }

    private final FakeBackend backend = new FakeBackend();
    @Rule
    public final RuleChain rules =
            RuleChain.outerRule(backend).around(new HiltAndroidRule(this));

    private final String name;
    private final Class<? extends Activity> type;
    private final String role;
    private final Object[] extras;

    public ScreenSmokeTest(String name, Class<? extends Activity> type, String role,
                           Object[] extras) {
        this.name = name;
        this.type = type;
        this.role = role;
        this.extras = extras;
    }

    @Test
    public void opensAndIsRecreated() {
        try (ActivityController<? extends Activity> screen = open()) {
            save(screen.get(), "full");
            assertLooksRight(screen.get());
            saveBottom(screen.get());
            screen.recreate();
            idle();
            assertLooksRight(screen.get());
        }
    }

    @Test
    public void opensInEnglishWithLargeText() {
        RuntimeEnvironment.setQualifiers("+en");
        RuntimeEnvironment.setFontScale(1.5f);
        try (ActivityController<? extends Activity> screen = open()) {
            save(screen.get(), "en-large");
            assertLooksRight(screen.get());
        }
    }

    @Test
    public void showsEmptyLists() {
        backend.emptyLists();
        try (ActivityController<? extends Activity> screen = open()) {
            save(screen.get(), "empty");
            assertLooksRight(screen.get());
        }
    }

    @Test
    public void survivesABrokenBackend() {
        backend.setDown(true);
        try (ActivityController<? extends Activity> screen = open()) {
            save(screen.get(), "error");
            assertEquals(Collections.emptyList(), cutOff(screen.get()));
            View retry = screen.get().findViewById(R.id.state_action);
            backend.setDown(false);
            if (retry != null && retry.isShown()) {
                retry.performClick();
                idle();
                save(screen.get(), "retried");
                assertLooksRight(screen.get());
            }
        }
    }

    private ActivityController<? extends Activity> open() {
        if (role != null) {
            backend.signIn(role);
        }
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), type);
        for (int i = 0; i < extras.length; i += 2) {
            if (extras[i + 1] instanceof String) {
                intent.putExtra((String) extras[i], (String) extras[i + 1]);
            } else if (extras[i + 1] instanceof Integer) {
                intent.putExtra((String) extras[i], (int) extras[i + 1]);
            } else {
                intent.putExtra((String) extras[i], (boolean) extras[i + 1]);
            }
        }
        ActivityController<? extends Activity> screen =
                Robolectric.buildActivity(type, intent).setup();
        idle();
        return screen;
    }

    private static void assertLooksRight(Activity activity) {
        View root = activity.getWindow().getDecorView();
        assertNull("shows an error", ScreenChecks.textView(root, activity.getString(R.string.retry)));
        assertEquals(Collections.emptyList(), cutOff(activity));
    }

    private static List<String> cutOff(Activity activity) {
        return ScreenChecks.cutOff(activity.getWindow().getDecorView());
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    /** The part of a long form that is below the first screen. */
    private void saveBottom(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        ScrollView page = findScrollView(content);
        if (page != null && page.canScrollVertically(1)) {
            page.scrollTo(0, page.getChildAt(0).getHeight());
            idle();
            save(activity, "bottom");
        }
    }

    private static ScrollView findScrollView(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof ScrollView && child.isShown()) {
                return (ScrollView) child;
            }
            ScrollView inside = child instanceof ViewGroup
                    ? findScrollView((ViewGroup) child) : null;
            if (inside != null) {
                return inside;
            }
        }
        return null;
    }

    /** Pictures for a person to look at, in build/screens. */
    private void save(Activity activity, String state) {
        View window = activity.getWindow().getDecorView();
        Bitmap picture = Bitmap.createBitmap(
                window.getWidth(), window.getHeight(), Bitmap.Config.ARGB_8888);
        window.draw(new Canvas(picture));
        File folder = new File("build/screens");
        folder.mkdirs();
        try (FileOutputStream out =
                     new FileOutputStream(new File(folder, name + "-" + state + ".png"))) {
            picture.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
    }
}
