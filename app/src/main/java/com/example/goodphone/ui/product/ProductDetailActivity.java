package com.example.goodphone.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.goodphone.AppContainer;
import com.example.goodphone.Payment;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.QuantityRules;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;

public class ProductDetailActivity extends AppCompatActivity {
    private static final String EXTRA_ID = "id";

    private ProductDetailViewModel viewModel;
    private StateView state;
    private View content;
    private Product product;
    private boolean started;

    public static Intent intent(@NonNull Context context, @NonNull String productId) {
        return new Intent(context, ProductDetailActivity.class).putExtra(EXTRA_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String productId = getIntent().getStringExtra(EXTRA_ID);
        if (productId == null) {
            finish();
            return;
        }
        setContentView(R.layout.detail_product);
        state = findViewById(R.id.product_state);
        content = findViewById(R.id.product_content);
        AppContainer app = AppContainer.of(this);
        viewModel = ViewModels.get(this, ProductDetailViewModel.class,
                () -> new ProductDetailViewModel(app.products, app.cart, productId));

        findViewById(R.id.img_return).setOnClickListener(view -> finish());
        findViewById(R.id.btn_Add_Cart).setOnClickListener(view -> addToCart());
        findViewById(R.id.btn_Buy_Now).setOnClickListener(view -> buyNow());
        findViewById(R.id.tv_Detail).setOnClickListener(view ->
                SpecsDialog.show(this, specsOf(product)));

        viewModel.product().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (started && viewModel != null) {
            viewModel.load();
        }
        started = true;
    }

    private void addToCart() {
        if (!AppContainer.of(this).sessions.isSignedIn()) {
            Dialogs.confirm(this, R.string.sign_in_required_title,
                    R.string.sign_in_required_detail, R.string.sign_in,
                    () -> startActivity(new Intent(this, LoginActivity.class)));
            return;
        }
        askQuantity(R.string.quantity_to_add, R.string.add_now, viewModel::addToCart);
    }

    private void buyNow() {
        askQuantity(R.string.quantity_to_buy, R.string.buy_now, quantity ->
                startActivity(new Intent(this, Payment.class)
                        .putExtra("id", product.id).putExtra("quantity", quantity)));
    }

    private void askQuantity(int title, int action, QuantityDialog.Listener listener) {
        int max = QuantityRules.max(AppContainer.of(this).sessions.isSignedIn(), product.stock);
        if (max == 0) {
            Toast.makeText(this, R.string.out_of_stock, Toast.LENGTH_SHORT).show();
            return;
        }
        QuantityDialog.show(this, title, action, max, listener);
    }

    private void show(UiState<Product> loaded) {
        product = loaded.data;
        content.setVisibility(product == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else {
            state.hide();
            bind(product);
        }
    }

    private void bind(Product shown) {
        ProductImages.load(findViewById(R.id.img_main), shown.imageUrl);
        findViewById(R.id.img_main).setContentDescription(shown.name);
        set(R.id.name_Product_Detail, shown.name);
        set(R.id.priceDetail, Money.format(shown.price));
        set(R.id.numRatingDetail, shown.rating > 0
                ? getString(R.string.rating_out_of_five, shown.rating)
                : getString(R.string.not_rated));
        set(R.id.tv_Quantity, shown.isInStock()
                ? getString(R.string.stock_left, shown.stock) : getString(R.string.out_of_stock));
        ProductSpecs specs = specsOf(shown);
        set(R.id.tv_Screen_Size, SpecsDialog.orDash(specs.screenSize));
        set(R.id.tv_Screen_Technology, SpecsDialog.orDash(specs.screenTechnology));
        set(R.id.tv_Screen_Feature, SpecsDialog.orDash(specs.screenFeature));
        set(R.id.tv_Rear_Camera, SpecsDialog.orDash(specs.rearCamera));
        set(R.id.tv_Front_Camera, SpecsDialog.orDash(specs.frontCamera));
        set(R.id.tv_Rom, SpecsDialog.orDash(specs.rom));
        set(R.id.tv_Chipset, SpecsDialog.orDash(specs.chipset));
    }

    private static ProductSpecs specsOf(Product product) {
        return product.specs == null ? new ProductSpecs() : product.specs;
    }

    private void set(@IdRes int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }
}
