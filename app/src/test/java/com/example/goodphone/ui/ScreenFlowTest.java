package com.example.goodphone.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.admin.AdminHomeActivity;
import com.example.goodphone.ui.admin.AdminOrdersActivity;
import com.example.goodphone.ui.admin.CustomerDetailActivity;
import com.example.goodphone.ui.admin.CustomerDetailViewModel;
import com.example.goodphone.ui.admin.CustomerListActivity;
import com.example.goodphone.ui.admin.DiscountEditActivity;
import com.example.goodphone.ui.admin.DiscountEditViewModel;
import com.example.goodphone.ui.admin.ProductEditActivity;
import com.example.goodphone.ui.admin.ProductEditViewModel;
import com.example.goodphone.ui.admin.ProductHistoryActivity;
import com.example.goodphone.ui.admin.ProductHistoryViewModel;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.auth.SplashActivity;
import com.example.goodphone.ui.cart.CartActivity;
import com.example.goodphone.ui.chat.ChatActivity;
import com.example.goodphone.ui.chat.ChatListActivity;
import com.example.goodphone.ui.chat.ChatViewModel;
import com.example.goodphone.ui.checkout.CheckoutActivity;
import com.example.goodphone.ui.checkout.CheckoutViewModel;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.ui.home.HomeViewModel;
import com.example.goodphone.ui.order.OrderDetailActivity;
import com.example.goodphone.ui.order.OrderDetailViewModel;
import com.example.goodphone.ui.product.CompareActivity;
import com.example.goodphone.ui.product.CompareViewModel;
import com.example.goodphone.ui.product.ProductDetailActivity;
import com.example.goodphone.ui.product.ProductDetailViewModel;
import com.example.goodphone.ui.product.ProductListActivity;
import com.example.goodphone.ui.profile.ProfileActivity;
import com.example.goodphone.ui.review.ReviewListActivity;
import com.example.goodphone.ui.review.StaffReviewsActivity;

import com.google.android.material.chip.Chip;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dagger.hilt.android.testing.HiltAndroidRule;
import dagger.hilt.android.testing.HiltAndroidTest;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowDialog;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** What a person does on a screen, from the tap to the request the backend gets. */
@HiltAndroidTest
@RunWith(RobolectricTestRunner.class)
public class ScreenFlowTest {
    private static final String ID = "26a2ad76-4548-4daa-8d48-dc4fa2cfad2a";

    private final FakeBackend backend = new FakeBackend();
    @Rule
    public final RuleChain rules =
            RuleChain.outerRule(backend).around(new HiltAndroidRule(this));
    private ActivityController<? extends Activity> screen;

    @After
    public void close() {
        if (screen != null) {
            screen.close();
        }
    }

    @Test
    public void signingInOpensTheShop() {
        backend.answer("POST auth/login", session());
        open(new Intent(app(), LoginActivity.class));
        type(R.id.edtEmailLogin, "an@example.com");
        type(R.id.edtPassLogin, "correct horse 1");
        tap(R.id.btnLogin);

        assertSent("POST auth/login", "an@example.com");
        assertEquals(HomeActivity.class.getName(), nextScreen());
        assertNotNull(backend.store.stored);
    }

    @Test
    public void refusedSignInStaysOnTheForm() {
        backend.refuse("POST auth/login", "INVALID_CREDENTIALS");
        open(new Intent(app(), LoginActivity.class));
        type(R.id.edtEmailLogin, "an@example.com");
        type(R.id.edtPassLogin, "wrong horse 1");
        tap(R.id.btnLogin);

        assertSent("POST auth/login", "an@example.com");
        assertNull(nextScreen());
        assertFalse(screen.get().isFinishing());
        assertNull(backend.store.stored);
        assertShows(R.id.tv_login_error, app().getString(R.string.error_invalid_credentials));

        type(R.id.edtPassLogin, "correct horse 1");
        assertGone(R.id.tv_login_error);
    }

    @Test
    public void aMistypedEmailIsPointedOutUnderItsField() {
        open(new Intent(app(), LoginActivity.class));
        type(R.id.edtEmailLogin, "an@");
        type(R.id.edtPassLogin, "correct horse 1");
        tap(R.id.btnLogin);

        assertTrue(sent("POST auth/login").isEmpty());
        assertShows(R.id.tv_email_error, app().getString(R.string.invalid_email));
        assertGone(R.id.tv_password_error);
        assertGone(R.id.tv_login_error);
    }

    @Test
    public void aMistypedEmailIsPointedOutOnLeavingItsField() {
        open(new Intent(app(), LoginActivity.class));
        View email = screen.get().findViewById(R.id.edtEmailLogin);
        email.requestFocus();
        type(R.id.edtEmailLogin, "an@");
        assertGone(R.id.tv_email_error);

        screen.get().findViewById(R.id.edtPassLogin).requestFocus();
        assertShows(R.id.tv_email_error, app().getString(R.string.invalid_email));
        assertTrue(screen.get().findViewById(R.id.edtPassLogin).isFocused());
        type(R.id.edtPassLogin, "correct horse 1");
        assertShows(R.id.tv_email_error, app().getString(R.string.invalid_email));

        type(R.id.edtEmailLogin, "an@example.com");
        assertGone(R.id.tv_email_error);
    }

    @Test
    public void countsTheItemsOfAnOrder() {
        Resources english = app().createConfigurationContext(in(Locale.ENGLISH)).getResources();
        assertEquals("1 item", english.getQuantityString(R.plurals.order_items, 1, 1));
        assertEquals("2 items", english.getQuantityString(R.plurals.order_items, 2, 2));
        Resources vietnamese = app().createConfigurationContext(
                in(Locale.forLanguageTag("vi"))).getResources();
        assertEquals("1 sản phẩm", vietnamese.getQuantityString(R.plurals.order_items, 1, 1));
    }

    private static Configuration in(Locale language) {
        Configuration configuration = new Configuration(
                app().getResources().getConfiguration());
        configuration.setLocale(language);
        return configuration;
    }

    @Test
    public void addsTheChosenQuantityToTheCart() {
        backend.signIn("customer");
        open(new Intent(app(), ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, ID));
        tap(R.id.btn_Add_Cart);
        Dialog dialog = ShadowDialog.getLatestDialog();
        tap(dialog.findViewById(R.id.btn_Add_Quantity));
        tap(dialog.findViewById(R.id.btn_Add_Quantity_Cart_Product));

        assertSent("POST cart/items", "\"quantity\":2");
        assertShows(com.google.android.material.R.id.snackbar_text,
                app().getString(R.string.added_to_cart));
        assertShows(com.google.android.material.R.id.snackbar_action,
                app().getString(R.string.view_cart));
        tap(com.google.android.material.R.id.snackbar_action);
        assertEquals(CartActivity.class.getName(), nextScreen());
        assertFalse("back returns to the product", screen.get().isFinishing());
    }

    @Test
    public void theCartMessageSitsOnTheBuyBar() {
        backend.signIn("customer");
        open(new Intent(app(), ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, ID));
        // The room that the bars of the system take must not push the message up.
        screen.get().findViewById(android.R.id.content).setPadding(0, 48, 0, 96);
        idle();
        tap(R.id.btn_Add_Cart);
        tap(ShadowDialog.getLatestDialog().findViewById(
                R.id.btn_Add_Quantity_Cart_Product));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        View message = (View) screen.get().findViewById(
                com.google.android.material.R.id.snackbar_text).getParent().getParent();
        int[] at = new int[2];
        message.getLocationInWindow(at);
        int bottom = at[1] + message.getHeight();
        screen.get().findViewById(R.id.optionPay).getLocationInWindow(at);
        assertTrue(bottom + " covers " + at[1], bottom <= at[1]);
        assertTrue(bottom + " floats above " + at[1], at[1] - bottom <= 32);
    }

    @Test
    public void asksToBeToldWhenASoldOutProductIsBack() {
        backend.signIn("customer");
        JsonObject soldOut = JsonParser.parseString(backend.answerTo("GET products/*"))
                .getAsJsonObject();
        soldOut.addProperty("stock", 0);
        backend.answer("GET products/*", soldOut.toString());
        open(new Intent(app(), ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, ID));
        TextView button = screen.get().findViewById(R.id.btn_stock_alert);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertFalse(screen.get().findViewById(R.id.btn_Buy_Now).isEnabled());
        assertFalse(screen.get().findViewById(R.id.btn_Add_Cart).isEnabled());
        assertShows(R.id.btn_Buy_Now, app().getString(R.string.out_of_stock));

        tap(R.id.btn_stock_alert);
        assertEquals(1, sent("PUT me/stock-alerts/*").size());
        assertEquals(app().getString(R.string.stock_alert_stop), button.getText().toString());
    }

    @Test
    public void anotherVersionTakesThePlaceOfTheOneOnScreen() {
        open(new Intent(app(), ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, ID));
        ViewGroup versions = screen.get().findViewById(R.id.versions);
        assertEquals(3, versions.getChildCount());
        assertTrue(((Chip) versions.getChildAt(0)).isChecked());

        tap(versions.getChildAt(1));

        Intent next = Shadows.shadowOf(screen.get()).getNextStartedActivity();
        assertEquals(ProductDetailActivity.class.getName(), next.getComponent().getClassName());
        assertEquals("b1f0c1de-0000-4000-8000-000000000256",
                next.getStringExtra(ProductDetailViewModel.ARG_ID));
        assertTrue(screen.get().isFinishing());
    }

    @Test
    public void asksBeforeRemovingFromTheCart() {
        backend.signIn("customer");
        open(new Intent(app(), CartActivity.class));
        tap(row(R.id.rcv_Cart, 0).findViewById(R.id.btn_Delete_Product_Cart));
        assertTrue(sent("DELETE cart/items/*").isEmpty());

        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        assertEquals(1, sent("DELETE cart/items/*").size());
    }

    @Test
    public void asksBeforeClearingTheCart() {
        backend.signIn("customer");
        open(new Intent(app(), CartActivity.class));
        View button = screen.get().findViewById(R.id.btn_clear_cart);
        tap(button);
        assertTrue(sent("DELETE cart").isEmpty());

        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        assertEquals(1, sent("DELETE cart").size());
        assertEquals(View.GONE, button.getVisibility());
    }

    @Test
    public void choosingABrandFiltersTheList() {
        open(new Intent(app(), ProductListActivity.class));
        assertTrue(sent("GET brands").isEmpty());
        tap(R.id.btn_brand);
        AlertDialog choice = (AlertDialog) ShadowDialog.getLatestDialog();
        assertEquals(4, choice.getListView().getCount());
        choice.getListView().performItemClick(null, 2, 2);
        idle();

        assertEquals(app().getString(R.string.brand_filter, "Samsung"),
                ((TextView) screen.get().findViewById(R.id.btn_brand)).getText().toString());
        assertEquals(1, sent("GET brands").size());
    }

    @Test
    public void homeOutlinesItsProductsUntilTheyArrive() {
        open(new Intent(app(), HomeActivity.class));
        // The fake backend answers at once, so the wait is put back by hand.
        MutableLiveData<UiState<HomeSections>> sections =
                (MutableLiveData<UiState<HomeSections>>) new ViewModelProvider(
                        (HomeActivity) screen.get()).get(HomeViewModel.class).sections();
        UiState<HomeSections> loaded = sections.getValue();

        sections.setValue(UiState.loading());
        assertEquals(View.VISIBLE, screen.get().findViewById(R.id.home_loading).getVisibility());
        assertGone(R.id.home_content);
        assertGone(R.id.home_state);

        sections.setValue(loaded);
        // The products are there before the outlines have faded away.
        View content = screen.get().findViewById(R.id.home_content);
        assertEquals(View.VISIBLE, content.getVisibility());
        assertEquals(1f, content.getAlpha(), 0f);
        assertFalse("would show through the first heading",
                screen.get().findViewById(R.id.tv_home_loading).isShown());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));
        assertGone(R.id.home_loading);
    }

    @Test
    public void anEmptyFilterResultOffersToClearTheFilters() {
        String everything = backend.answerTo("GET products");
        open(new Intent(app(), ProductListActivity.class));
        CompoundButton inStock = screen.get().findViewById(R.id.cb_in_stock);
        backend.answer("GET products", "{\"items\":[],\"nextCursor\":null}");
        tap(inStock);
        assertShows(R.id.state_message, app().getString(R.string.no_filtered_products));

        backend.answer("GET products", everything);
        int before = backend.requests().size();
        tap(R.id.state_action);
        assertFalse(inStock.isChecked());
        assertEquals("the list loads once", before + 1, backend.requests().size());
        assertGone(R.id.product_list_state);
    }

    @Test
    public void comparesAPhoneWithOnePickedFromTheList() {
        open(new Intent(app(), ProductDetailActivity.class)
                .putExtra(ProductDetailViewModel.ARG_ID, ID));
        tap(R.id.btn_compare);
        assertEquals(ProductListActivity.class.getName(), nextScreen());

        String listed = JsonParser.parseString(backend.answerTo("GET products")).getAsJsonObject()
                .getAsJsonArray("items").get(0).getAsJsonObject().get("id").getAsString();
        open(new Intent(app(), ProductListActivity.class)
                .putExtra(ProductListActivity.ARG_COMPARE_WITH, listed));
        tap(row(R.id.recycleView_product, 0));
        assertNull("a phone is not compared with itself", nextScreen());

        open(new Intent(app(), ProductListActivity.class)
                .putExtra(ProductListActivity.ARG_COMPARE_WITH, ID.equals(listed) ? "p2" : ID));
        tap(row(R.id.recycleView_product, 0));
        assertEquals(CompareActivity.class.getName(), nextScreen());
        assertTrue(screen.get().isFinishing());
    }

    @Test
    public void showsOnlyWhatDiffersBetweenTwoPhones() {
        open(new Intent(app(), CompareActivity.class)
                .putExtra(CompareViewModel.ARG_FIRST, ID)
                .putExtra(CompareViewModel.ARG_SECOND, "7c1f0a52-93be-4d0e-8a35-2f6d1be0c9e4"));
        ViewGroup rows = screen.get().findViewById(R.id.compare_rows);
        assertEquals(19, rows.getChildCount());
        tap(R.id.cb_only_differences);
        assertEquals(6, rows.getChildCount());
    }

    @Test
    public void checksOutTheTickedLines() {
        backend.signIn("customer");
        open(new Intent(app(), CartActivity.class));
        assertFalse("nothing is ticked yet",
                screen.get().findViewById(R.id.btn_Oder_Cart).isEnabled());
        assertShows(R.id.tv_cart_reason, app().getString(R.string.cart_nothing_selected));

        tap(row(R.id.rcv_Cart, 0).findViewById(R.id.radio_item_cart));
        assertGone(R.id.tv_cart_reason);
        tap(R.id.btn_Oder_Cart);
        assertEquals(CheckoutActivity.class.getName(), nextScreen());
    }

    @Test
    public void placesAnOrderOnceItIsConfirmed() {
        backend.signIn("customer");
        backend.answer("POST orders", backend.answerTo("GET orders/*"));
        open(new Intent(app(), CheckoutActivity.class)
                .putExtra(CheckoutViewModel.ARG_PRODUCT, ID)
                .putExtra(CheckoutViewModel.ARG_QUANTITY, 1));
        tap(R.id.btn_Oder_Payment);
        assertTrue(sent("POST orders ").isEmpty());
        TextView total = screen.get().findViewById(R.id.pricePayment);
        TextView detail = ShadowDialog.getLatestDialog().findViewById(R.id.tv_Detail_Confirm);
        assertTrue(detail.getText().toString().contains(total.getText()));
        TextView place = ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm);
        assertEquals(app().getString(R.string.checkout_confirm_title), place.getText().toString());

        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        assertEquals(1, sent("POST orders ").size());
        TextView code = ShadowDialog.getLatestDialog().findViewById(R.id.tv_idOther);
        assertEquals("GP-HJ2HW45R", code.getText().toString());
        idle();
        assertEquals("only the answer is left on screen", 1, ShadowDialog.getShownDialogs()
                .stream().filter(Dialog::isShowing).count());
    }

    @Test
    public void aConfirmationStaysUntilItsActionHasShownWhatComesNext() {
        open(new Intent(app(), LoginActivity.class));
        boolean[] shownDuringAction = new boolean[1];
        Dialogs.confirm(screen.get(), R.string.confirm, "?", R.string.confirm, () ->
                shownDuringAction[0] = ShadowDialog.getLatestDialog().isShowing());
        Dialog dialog = ShadowDialog.getLatestDialog();
        tap(dialog.findViewById(R.id.btn_Confirm));
        assertTrue(shownDuringAction[0]);
        assertFalse(dialog.isShowing());

        Dialogs.cancelReason(screen.get(), R.string.order_cancel_detail, reason ->
                shownDuringAction[0] = reason.equals("Khách đổi ý")
                        && ShadowDialog.getLatestDialog().isShowing());
        dialog = ShadowDialog.getLatestDialog();
        shownDuringAction[0] = false;
        ((TextView) dialog.findViewById(R.id.edt_Confirm)).setText("Khách đổi ý");
        tap(dialog.findViewById(R.id.btn_Confirm));
        assertTrue(shownDuringAction[0]);
        assertFalse(dialog.isShowing());
    }

    /** The screen behind takes no taps until the closing one is gone. */
    @Test
    public void goingBackIsQuick() {
        open(new Intent(app(), LoginActivity.class));
        TypedArray style = screen.get().obtainStyledAttributes(
                screen.get().getWindow().getAttributes().windowAnimations,
                new int[]{android.R.attr.activityCloseEnterAnimation,
                        android.R.attr.activityCloseExitAnimation});
        for (int i = 0; i < 2; i++) {
            assertTrue(AnimationUtils.loadAnimation(screen.get(), style.getResourceId(i, 0))
                    .getDuration() <= 180);
        }
        style.recycle();
    }

    @Test
    public void signingOutOpensHomeInTheSameTaskWithNothingBehindIt() {
        backend.signIn("customer");
        open(new Intent(app(), ProfileActivity.class));
        tap(R.id.btn_LogOut_Profile);
        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        Intent home = Shadows.shadowOf(app()).getNextStartedActivity();
        assertEquals(HomeActivity.class.getName(), home.getComponent().getClassName());
        assertEquals(0, home.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);
        assertTrue(screen.get().isFinishing());
    }

    /** A new task gets an empty starting window: a white moment after the splash screen. */
    @Test
    public void theSplashScreenLeadsToHomeInTheSameTask() {
        open(new Intent(app(), SplashActivity.class));
        assertNull(Shadows.shadowOf(app()).getNextStartedActivity());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2));
        Intent home = Shadows.shadowOf(app()).getNextStartedActivity();
        assertEquals(HomeActivity.class.getName(), home.getComponent().getClassName());
        assertEquals(0, home.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);
        assertTrue(screen.get().isFinishing());
    }

    @Test
    public void aDiscountCodeIsAppliedAndTakenOff() {
        String discounted = backend.answerTo("POST orders/quote");
        JsonObject plain = JsonParser.parseString(discounted).getAsJsonObject();
        plain.remove("discountCode");
        backend.answer("POST orders/quote", plain.toString());
        open(new Intent(app(), CheckoutActivity.class)
                .putExtra(CheckoutViewModel.ARG_PRODUCT, ID)
                .putExtra(CheckoutViewModel.ARG_QUANTITY, 1));
        TextView field = screen.get().findViewById(R.id.edt_discount);
        View row = screen.get().findViewById(R.id.row_discount);
        assertEquals(View.GONE, row.getVisibility());

        backend.answer("POST orders/quote", discounted);
        type(R.id.edt_discount, "TET2027");
        tap(R.id.btn_discount);
        assertEquals(1, backend.requests().stream()
                .filter(request -> request.contains("\"discountCode\":\"TET2027\"")).count());
        assertFalse(field.isEnabled());
        assertEquals(View.VISIBLE, row.getVisibility());

        backend.answer("POST orders/quote", plain.toString());
        tap(R.id.btn_discount);
        assertTrue(field.isEnabled());
        assertEquals(View.GONE, row.getVisibility());
    }

    @Test
    public void aTapOnACustomerOpensThem() {
        backend.signIn("admin");
        open(new Intent(app(), CustomerListActivity.class));
        tap(row(R.id.customer_list, 0));

        assertEquals(CustomerDetailActivity.class.getName(), nextScreen());
    }

    @Test
    public void asksBeforeBlockingACustomer() {
        backend.signIn("admin");
        JsonObject customer = JsonParser.parseString(backend.answerTo("GET admin/customers/*"))
                .getAsJsonObject();
        customer.addProperty("isBlocked", true);
        backend.answer("POST admin/customers/*/block", customer.toString());
        open(new Intent(app(), CustomerDetailActivity.class)
                .putExtra(CustomerDetailViewModel.ARG_ID, ID));
        tap(R.id.btn_block);
        assertTrue(sent("POST admin/customers/*/block").isEmpty());

        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        assertEquals(1, sent("POST admin/customers/*/block").size());
        assertEquals(app().getString(R.string.customer_unblock_account),
                ((TextView) screen.get().findViewById(R.id.btn_block)).getText().toString());

        tap(R.id.btn_orders);
        assertEquals(AdminOrdersActivity.class.getName(), nextScreen());
    }

    @Test
    public void confirmingABlockNeverUnblocksACustomerBlockedMeanwhile() {
        backend.signIn("admin");
        JsonObject customer = JsonParser.parseString(backend.answerTo("GET admin/customers/*"))
                .getAsJsonObject();
        open(new Intent(app(), CustomerDetailActivity.class)
                .putExtra(CustomerDetailViewModel.ARG_ID, ID));
        tap(R.id.btn_block);
        Dialog question = ShadowDialog.getLatestDialog();

        customer.addProperty("isBlocked", true);
        backend.answer("GET admin/customers/*", customer.toString());
        backend.answer("POST admin/customers/*/block", customer.toString());
        screen.pause().stop().restart().start().resume();
        idle();
        assertEquals(app().getString(R.string.customer_unblock_account),
                ((TextView) screen.get().findViewById(R.id.btn_block)).getText().toString());

        tap(question.findViewById(R.id.btn_Confirm));
        assertEquals(1, sent("POST admin/customers/*/block").size());
        assertTrue(sent("POST admin/customers/*/unblock").isEmpty());
    }

    @Test
    public void staffMustGiveAReasonToCancel() {
        backend.signIn("admin");
        open(new Intent(app(), AdminOrdersActivity.class));
        tap(row(R.id.order_list, 0).findViewById(R.id.btn_order_cancel));
        Dialog dialog = ShadowDialog.getLatestDialog();
        TextView keep = dialog.findViewById(R.id.btn_Refuse);
        assertEquals(app().getString(R.string.keep_order), keep.getText().toString());
        TextView reason = dialog.findViewById(R.id.edt_Confirm);
        TextView count = dialog.findViewById(R.id.tv_confirm_count);
        View help = dialog.findViewById(R.id.tv_confirm_help);
        View error = dialog.findViewById(R.id.tv_confirm_error);
        assertTrue(help.isShown());
        assertFalse(error.isShown());
        assertEquals("0/500", count.getText().toString());

        reason.setText("  test ");
        assertEquals("only what is sent counts", "4/500", count.getText().toString());
        tap(dialog.findViewById(R.id.btn_Confirm));
        assertTrue(sent("POST admin/orders/*/cancel").isEmpty());
        assertTrue(dialog.isShowing());
        assertTrue(error.isShown());
        assertTrue(reason.isActivated());
        assertFalse(help.isShown());

        reason.setText("Khách đổi ý");
        assertFalse(error.isShown());
        assertFalse(reason.isActivated());
        assertTrue(help.isShown());
        tap(dialog.findViewById(R.id.btn_Confirm));
        assertSent("POST admin/orders/*/cancel", "Khách đổi ý");
    }

    @Test
    public void anAnnouncedCodeKeepsItsValueButNotItsLimits() {
        backend.signIn("admin");
        DiscountForm form = new DiscountForm();
        form.code = "TET2027";
        form.value = "50000";
        form.maxUses = "100";
        open(new Intent(app(), DiscountEditActivity.class)
                .putExtra(DiscountEditViewModel.ARG_FORM, form));

        assertFalse(screen.get().findViewById(R.id.edt_value).isEnabled());
        assertEquals("50000",
                ((TextView) screen.get().findViewById(R.id.edt_value)).getText().toString());
        type(R.id.edt_max_uses, "200");
        tap(R.id.btn_save_discount);
        assertSent("PATCH admin/discounts/TET2027", "\"maxUses\":200");
        assertTrue(screen.get().isFinishing());
    }

    @Test
    public void staffReadTheReviewsOfAHiddenProductToo() {
        backend.signIn("admin");
        JsonObject product = JsonParser.parseString(backend.answerTo("GET admin/products/*"))
                .getAsJsonObject();
        for (boolean hidden : new boolean[]{false, true}) {
            product.addProperty("isHidden", hidden);
            backend.answer("GET admin/products/*", product.toString());
            open(new Intent(app(), ProductEditActivity.class)
                    .putExtra(ProductEditViewModel.ARG_ID, "p1"));
            tap(R.id.btn_reviews);
            assertEquals((hidden ? StaffReviewsActivity.class : ReviewListActivity.class).getName(),
                    nextScreen());
        }
    }

    @Test
    public void aProductsHistoryIsPutIntoWords() {
        backend.signIn("admin");
        open(new Intent(app(), ProductHistoryActivity.class)
                .putExtra(ProductHistoryViewModel.ARG_ID, "p1"));
        View first = row(R.id.history_list, 0);
        String what = ((TextView) first.findViewById(R.id.tv_what)).getText().toString();
        assertEquals(app().getString(R.string.history_change,
                app().getString(R.string.product_price),
                Money.format(12_990_000), Money.format(11_990_000)), what.split("\n")[0]);
        assertEquals(app().getString(R.string.history_change,
                app().getString(R.string.product_stock), "4", "12"), what.split("\n")[2]);
        assertTrue(((TextView) first.findViewById(R.id.tv_moment)).getText().toString()
                .contains("Lan Nguyễn"));
        assertEquals(3, ((TextView) row(R.id.history_list, 1).findViewById(R.id.tv_what))
                .getText().toString().split("\n").length);
    }

    @Test
    public void staffRefundAReturnAndKeepThePhonesAside() {
        backend.signIn("admin");
        JsonObject order = JsonParser.parseString(backend.answerTo("GET admin/orders/*"))
                .getAsJsonObject();
        order.add("return", JsonParser.parseString("{\"status\":\"accepted\","
                + "\"reason\":\"Màn hình nhấp nháy\",\"requestedAt\":\"2026-12-30T01:00:00.000Z\","
                + "\"decidedAt\":\"2026-12-30T02:00:00.000Z\"}"));
        order.add("allowedActions", JsonParser.parseString("[\"refund_return\"]"));
        backend.answer("GET admin/orders/*", order.toString());
        backend.answer("POST admin/orders/*/return/refund", order.toString());
        open(new Intent(app(), OrderDetailActivity.class)
                .putExtra(OrderDetailViewModel.ARG_ID, order.get("id").getAsString())
                .putExtra(OrderDetailViewModel.ARG_STAFF, true));

        tap(R.id.btn_refund_return);
        AlertDialog choice = (AlertDialog) ShadowDialog.getLatestDialog();
        choice.getListView().performItemClick(null, 1, 1);
        idle();
        assertTrue(sent("POST admin/orders/*/return").isEmpty());
        tap(ShadowDialog.getLatestDialog().findViewById(R.id.btn_Confirm));
        assertSent("POST admin/orders/*/return/refund", "\"restock\":false");
    }

    @Test
    public void aCustomerWritesToTheShop() throws InterruptedException {
        backend.signIn("customer");
        open(new Intent(app(), ProfileActivity.class));
        tap(R.id.btn_support_chat);
        assertEquals(ChatActivity.class.getName(), nextScreen());

        open(new Intent(app(), ChatActivity.class));
        RecyclerView messages = screen.get().findViewById(R.id.message_list);
        assertEquals(4, messages.getAdapter().getItemCount());
        TextView field = screen.get().findViewById(R.id.edt_message);
        tap(R.id.btn_send);
        assertTrue(sent("POST me/chat/messages").isEmpty());

        backend.answer("POST me/chat/messages", chatMessage(9, "customer", "Còn hàng không?"));
        type(R.id.edt_message, "Còn hàng không? ");
        tap(R.id.btn_send);
        assertSent("POST me/chat/messages", "\"text\":\"Còn hàng không?\"");
        assertEquals("", field.getText().toString());
        waitForRows(messages, 5);
        assertTrue(sent("POST admin/chats/*/read").isEmpty());
    }

    @Test
    public void aMessageThatFailedStaysInTheFieldAndKeepsItsId() {
        backend.signIn("customer");
        open(new Intent(app(), ChatActivity.class));
        backend.refuse("POST me/chat/messages", "INTERNAL");
        type(R.id.edt_message, "Xin chào");
        tap(R.id.btn_send);
        TextView field = screen.get().findViewById(R.id.edt_message);
        assertEquals("Xin chào", field.getText().toString());
        assertTrue(screen.get().findViewById(R.id.btn_send).isEnabled());

        backend.answer("POST me/chat/messages", chatMessage(9, "customer", "Xin chào"));
        tap(R.id.btn_send);
        List<String> attempts = sent("POST me/chat/messages");
        assertEquals(2, attempts.size());
        assertEquals(attempts.get(0), attempts.get(1));
        assertEquals("", field.getText().toString());
    }

    @Test
    public void staffReadAndAnswerACustomer() {
        backend.signIn("admin");
        open(new Intent(app(), AdminHomeActivity.class));
        tap(R.id.btn_chats);
        assertEquals(ChatListActivity.class.getName(), nextScreen());

        open(new Intent(app(), ChatListActivity.class));
        tap(row(R.id.chat_list, 0));
        Intent chat = Shadows.shadowOf(screen.get()).getNextStartedActivity();
        assertEquals("Nguyen An", chat.getStringExtra(ChatViewModel.ARG_NAME));

        open(chat);
        assertSent("POST admin/chats/*/read", "\"upTo\":5");
        backend.answer("POST admin/chats/*/messages", chatMessage(9, "staff", "Dạ còn"));
        type(R.id.edt_message, "Dạ còn");
        tap(R.id.btn_send);
        assertSent("POST admin/chats/*/messages", "\"text\":\"Dạ còn\"");
    }

    @Test
    public void staffWriteToACustomerFromTheirDetails() {
        backend.signIn("admin");
        open(new Intent(app(), CustomerDetailActivity.class)
                .putExtra(CustomerDetailViewModel.ARG_ID, ID));
        tap(R.id.btn_chat);
        assertEquals(ChatActivity.class.getName(), nextScreen());
    }

    @Test
    public void staffHaveNoChatOfTheirOwn() {
        backend.signIn("admin");
        open(new Intent(app(), ProfileActivity.class));
        assertEquals(View.GONE,
                screen.get().findViewById(R.id.btn_support_chat).getVisibility());
    }

    private static String chatMessage(int id, String sender, String text) {
        return "{\"id\":" + id + ",\"customerId\":\"" + ID + "\",\"sender\":\"" + sender
                + "\",\"text\":\"" + text + "\",\"createdAt\":\"2026-12-30T03:00:00.000Z\"}";
    }

    private static android.app.Application app() {
        return RuntimeEnvironment.getApplication();
    }

    private String session() {
        JsonObject session = new JsonObject();
        session.add("user", JsonParser.parseString(backend.answerTo("GET me")));
        session.addProperty("accessToken", "access");
        session.addProperty("refreshToken", "refresh");
        session.addProperty("expiresIn", 900);
        return session.toString();
    }

    @SuppressWarnings("unchecked")
    private void open(Intent intent) {
        try {
            Class<? extends Activity> type = (Class<? extends Activity>)
                    Class.forName(intent.getComponent().getClassName());
            screen = Robolectric.buildActivity(type, intent).setup();
        } catch (ClassNotFoundException e) {
            throw new AssertionError(e);
        }
        idle();
    }

    private void type(int field, String text) {
        ((TextView) screen.get().findViewById(field)).setText(text);
    }

    private void tap(int view) {
        tap(screen.get().findViewById(view));
    }

    private static void tap(View view) {
        assertTrue("cannot be tapped", view.isShown() && view.isEnabled());
        view.performClick();
        idle();
    }

    private View row(int list, int position) {
        return ((RecyclerView) screen.get().findViewById(list)).getChildAt(position);
    }

    private void assertShows(int view, String text) {
        TextView shown = screen.get().findViewById(view);
        assertTrue(shown.isShown());
        assertEquals(text, shown.getText().toString());
    }

    private void assertGone(int view) {
        assertEquals(View.GONE, screen.get().findViewById(view).getVisibility());
    }

    private String nextScreen() {
        Intent next = Shadows.shadowOf(screen.get()).getNextStartedActivity();
        return next == null ? null : next.getComponent().getClassName();
    }

    private List<String> sent(String route) {
        return backend.requests().stream()
                .filter(request -> request.startsWith(route)).collect(Collectors.toList());
    }

    private void assertSent(String route, String body) {
        List<String> sent = sent(route);
        assertEquals(backend.requests().toString(), 1, sent.size());
        assertTrue(sent.get(0), sent.get(0).contains(body));
    }

    /** A list compares its old and new rows on a thread of its own before it shows the new ones. */
    private static void waitForRows(RecyclerView list, int count)
            throws InterruptedException {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (list.getAdapter().getItemCount() != count && System.nanoTime() < end) {
            Thread.sleep(20);
            idle();
        }
        assertEquals(count, list.getAdapter().getItemCount());
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
