package com.example.goodphone.ui.product;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.databinding.ActivityProductDetailBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProductDetailActivity extends AppCompatActivity {
    private ActivityProductDetailBinding binding;
    private ProductDetailViewModel viewModel;
    private Product product;
    private boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!getIntent().hasExtra(ProductDetailViewModel.ARG_ID)) {
            finish();
            return;
        }
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ProductDetailViewModel.class);

        binding.imgReturn.setOnClickListener(view -> finish());
        binding.btnAddCart.setOnClickListener(view -> addToCart());
        binding.btnBuyNow.setOnClickListener(view -> buyNow());
        binding.tvDetail.setOnClickListener(view ->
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
        if (!viewModel.isSignedIn()) {
            Dialogs.confirm(this, R.string.sign_in_required_title,
                    R.string.sign_in_required_detail, R.string.sign_in,
                    () -> Navigator.openLogin(this));
            return;
        }
        askQuantity(R.string.quantity_to_add, R.string.add_now, viewModel::addToCart);
    }

    private void buyNow() {
        askQuantity(R.string.quantity_to_buy, R.string.buy_now, quantity ->
                Navigator.buyNow(this, product.id, quantity));
    }

    private void askQuantity(int title, int action, QuantityDialog.Listener listener) {
        int max = viewModel.maxQuantity();
        if (max == 0) {
            Toast.makeText(this, R.string.out_of_stock, Toast.LENGTH_SHORT).show();
            return;
        }
        QuantityDialog.show(this, title, action, max, listener);
    }

    private void show(UiState<Product> loaded) {
        product = loaded.data;
        binding.productContent.setVisibility(product == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.productState.showLoading();
        } else if (loaded.error != null) {
            binding.productState.showError(loaded.error, viewModel::load);
        } else {
            binding.productState.hide();
            bind(product);
        }
    }

    private void bind(Product shown) {
        ProductImages.load(binding.imgMain, shown.imageUrl);
        binding.imgMain.setContentDescription(shown.name);
        set(binding.nameProductDetail, shown.name);
        set(binding.priceDetail, Money.format(shown.price));
        set(binding.numRatingDetail, shown.rating > 0
                ? getString(R.string.rating_out_of_five, shown.rating)
                : getString(R.string.not_rated));
        set(binding.tvQuantity, shown.isInStock()
                ? getString(R.string.stock_left, shown.stock) : getString(R.string.out_of_stock));
        ProductSpecs specs = specsOf(shown);
        set(binding.tvScreenSize, SpecsDialog.orDash(specs.screenSize));
        set(binding.tvScreenTechnology, SpecsDialog.orDash(specs.screenTechnology));
        set(binding.tvScreenFeature, SpecsDialog.orDash(specs.screenFeature));
        set(binding.tvRearCamera, SpecsDialog.orDash(specs.rearCamera));
        set(binding.tvFrontCamera, SpecsDialog.orDash(specs.frontCamera));
        set(binding.tvRom, SpecsDialog.orDash(specs.rom));
        set(binding.tvChipset, SpecsDialog.orDash(specs.chipset));
    }

    private static ProductSpecs specsOf(Product product) {
        return product.specs == null ? new ProductSpecs() : product.specs;
    }

    private void set(TextView view, String text) {
        view.setText(text);
    }
}
