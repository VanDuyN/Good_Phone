package com.example.goodphone.ui.product;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.databinding.ActivityProductDetailBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.FavouritesViewModel;
import com.example.goodphone.ui.common.Motion;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.SalePrice;
import com.example.goodphone.ui.common.UiState;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProductDetailActivity extends AppCompatActivity {
    private static final float UNAVAILABLE_ALPHA = 0.5f;

    private ActivityProductDetailBinding binding;
    private ProductDetailViewModel viewModel;
    private StockAlertViewModel stockAlert;
    private final PhotoPagerAdapter photos = new PhotoPagerAdapter();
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

        binding.photoPager.setAdapter(photos);
        binding.photoPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                showPosition(position);
            }
        });
        binding.imgReturn.setOnClickListener(view -> finish());
        binding.btnAddCart.setOnClickListener(view -> addToCart());
        binding.btnBuyNow.setOnClickListener(view -> buyNow());
        binding.tvDetail.setOnClickListener(view ->
                SpecsDialog.show(this, specsOf(product)));
        binding.btnReviews.setOnClickListener(view -> Navigator.openReviews(this, product.id));
        binding.btnCompare.setOnClickListener(
                view -> Navigator.chooseToCompare(this, product.id));
        FavouritesViewModel hearts = Favourites.bind(this);
        bindHeart(hearts, getIntent().getStringExtra(ProductDetailViewModel.ARG_ID));
        bindRelated(hearts);
        bindStockAlert();

        viewModel.product().observe(this, this::show);
        viewModel.message().observe(this, this::showCartMessage);
    }

    private void showCartMessage(Event<Integer> event) {
        Integer text = event.take();
        if (text == null) {
            return;
        }
        if (text != R.string.added_to_cart) {
            Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            return;
        }
        Snackbar.make(binding.getRoot(), text, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.optionPay)
                .setActionTextColor(ContextCompat.getColor(this, R.color.brand_soft))
                .setAction(R.string.view_cart, view -> Navigator.openCart(this))
                .show();
    }

    private void showMessage(Event<Integer> event) {
        Integer text = event.take();
        if (text != null) {
            Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (started && viewModel != null) {
            viewModel.load();
        }
        started = true;
    }

    private void bindRelated(FavouritesViewModel hearts) {
        ProductAdapter related =
                new ProductAdapter(other -> Navigator.openProduct(this, other.id));
        related.setHeartListener(hearts::toggle);
        hearts.saved().observe(this, event -> {
            String saved = event.take();
            if (saved == null) {
                return;
            }
            if (saved.equals(getIntent().getStringExtra(ProductDetailViewModel.ARG_ID))) {
                Motion.pop(binding.btnFavourite);
            }
            related.popHeart(saved);
        });
        hearts.ids().observe(this, related::showFavourites);
        binding.relatedList.setAdapter(related);
        new ViewModelProvider(this).get(RelatedProductsViewModel.class).items()
                .observe(this, items -> {
                    binding.relatedSection.setVisibility(
                            items.isEmpty() ? View.GONE : View.VISIBLE);
                    related.submitList(items);
                });
    }

    private void bindStockAlert() {
        stockAlert = new ViewModelProvider(this).get(StockAlertViewModel.class);
        stockAlert.waiting().observe(this, waiting -> binding.btnStockAlert.setText(
                waiting ? R.string.stock_alert_stop : R.string.stock_alert_ask));
        stockAlert.message().observe(this, this::showMessage);
        stockAlert.backInStock().observe(this, event -> {
            if (event.take() != null) {
                viewModel.load();
            }
        });
        binding.btnStockAlert.setOnClickListener(view -> {
            if (askToSignIn()) {
                return;
            }
            stockAlert.toggle();
        });
    }

    /** True when nobody is signed in and the dialog about it is open. */
    private boolean askToSignIn() {
        if (viewModel.isSignedIn()) {
            return false;
        }
        Dialogs.confirm(this, R.string.sign_in_required_title,
                R.string.sign_in_required_detail, R.string.sign_in,
                () -> Navigator.openLogin(this));
        return true;
    }

    private void bindHeart(FavouritesViewModel hearts, String productId) {
        hearts.ids().observe(this, ids ->
                Favourites.show(binding.btnFavourite, ids.contains(productId)));
        binding.btnFavourite.setOnClickListener(view -> hearts.toggle(productId));
    }

    private void addToCart() {
        if (askToSignIn()) {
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
        if (product == null) {
            binding.productPage.setVisibility(View.GONE);
        } else {
            Motion.reveal(binding.productPage);
        }
        if (loaded.isLoading()) {
            binding.productState.showLoading();
        } else if (loaded.error != null) {
            binding.productState.showError(loaded.error, viewModel::load);
        } else {
            binding.productState.hide();
            bind(product);
        }
    }

    private void showPosition(int position) {
        int count = photos.getItemCount();
        binding.tvPhotoPosition.setVisibility(count > 1 ? View.VISIBLE : View.GONE);
        binding.tvPhotoPosition.setText(getString(R.string.photos_position, position + 1, count));
    }

    private void bind(Product shown) {
        photos.show(shown.name, shown.allPhotos());
        showPosition(binding.photoPager.getCurrentItem());
        binding.nameProductDetail.setText(shown.name);
        binding.priceDetail.setText(Money.format(shown.price));
        SalePrice.show(binding.tvOriginalPrice, shown);
        VersionChips.show(binding.versions, shown, id -> Navigator.switchProduct(this, id));
        binding.numRatingDetail.setText(shown.rating > 0
                ? getString(R.string.rating_out_of_five, shown.rating)
                : getString(R.string.not_rated));
        binding.tvQuantity.setText(shown.isInStock()
                ? getString(R.string.stock_left, shown.stock) : getString(R.string.out_of_stock));
        allowBuying(shown.isInStock());
        binding.btnStockAlert.setVisibility(shown.isInStock() ? View.GONE : View.VISIBLE);
        if (!shown.isInStock()) {
            stockAlert.load();
        }
        binding.btnReviews.setText(getString(R.string.reviews_open, shown.ratingCount));
        ProductSpecs specs = specsOf(shown);
        binding.tvScreenSize.setText(SpecsDialog.orDash(specs.screenSize));
        binding.tvScreenTechnology.setText(SpecsDialog.orDash(specs.screenTechnology));
        binding.tvScreenFeature.setText(SpecsDialog.orDash(specs.screenFeature));
        binding.tvRearCamera.setText(SpecsDialog.orDash(specs.rearCamera));
        binding.tvFrontCamera.setText(SpecsDialog.orDash(specs.frontCamera));
        binding.tvRom.setText(SpecsDialog.orDash(specs.rom));
        binding.tvChipset.setText(SpecsDialog.orDash(specs.chipset));
    }

    private void allowBuying(boolean inStock) {
        binding.btnBuyNow.setEnabled(inStock);
        binding.btnBuyNow.setText(inStock ? R.string.product_buy_now : R.string.out_of_stock);
        binding.btnAddCart.setEnabled(inStock);
        binding.btnAddCart.setAlpha(inStock ? 1f : UNAVAILABLE_ALPHA);
    }

    private static ProductSpecs specsOf(Product product) {
        return product.specs == null ? new ProductSpecs() : product.specs;
    }
}
