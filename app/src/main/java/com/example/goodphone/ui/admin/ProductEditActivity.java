package com.example.goodphone.ui.admin;

import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.databinding.ActivityProductEditBinding;
import com.example.goodphone.domain.ProductForm;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Adds a product, or changes one when started with an id. */
@AndroidEntryPoint
public class ProductEditActivity extends AppCompatActivity {
    private ActivityProductEditBinding binding;
    private static final String STATE_FILLED = "filled";

    private ProductEditViewModel viewModel;
    private BusyDialog busy;
    /** The form is filled in from the server once; after that it belongs to the user. */
    private boolean filled;
    private ActivityResultLauncher<PickVisualMediaRequest> picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        filled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_FILLED);
        viewModel = new ViewModelProvider(this).get(ProductEditViewModel.class);
        busy = new BusyDialog(this, R.string.product_saving);
        picker = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                this::readPhoto);

        if (viewModel.isEditing()) {
            binding.tvProductEditTitle.setText(R.string.product_edit);
            binding.btnSave.setText(R.string.save);
        }
        for (EditText field : specFields()) {
            field.setFilters(new InputFilter[]{
                    new InputFilter.LengthFilter(ProductForm.SPEC_MAX)});
        }
        binding.btnClose.setOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> save());
        binding.btnAddImageProduct.setOnClickListener(view ->
                picker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        if (viewModel.image() != null) {
            preview(viewModel.image());
        }

        viewModel.product().observe(this, this::show);
        viewModel.busy().observe(this, busy::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                toast(text);
            }
        });
        viewModel.newStock().observe(this, event -> {
            Integer stock = event.take();
            if (stock != null) {
                fill(binding.edtAddQuantityProduct, String.valueOf(stock));
            }
        });
        viewModel.done().observe(this, done -> {
            if (done) {
                finish();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(STATE_FILLED, filled);
    }

    private void show(UiState<Product> loaded) {
        StateView state = binding.productEditState;
        binding.addProductFragment
                .setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else {
            state.hide();
            if (viewModel.image() == null) {
                ProductImages.load(binding.btnAddImageProduct,
                        loaded.data.imageUrl);
            }
            if (!filled) {
                filled = true;
                fill(loaded.data);
            }
        }
    }

    private void readPhoto(@Nullable Uri photo) {
        if (photo == null) {
            return;
        }
        PickedImage.read(this, photo, jpeg -> {
            if (jpeg == null) {
                toast(R.string.product_image_unreadable);
                return;
            }
            viewModel.setImage(jpeg);
            if (!isDestroyed()) {
                preview(jpeg);
            }
        });
    }

    private void preview(byte[] jpeg) {
        ImageView button = binding.btnAddImageProduct;
        Glide.with(this).load(jpeg).into(button);
    }

    private void save() {
        ProductForm form = new ProductForm(typed(binding.edtAddNameProduct),
                typed(binding.edtAddProductionCompanyProduct),
                typed(binding.edtAddPriceProduct), typed(binding.edtAddQuantityProduct));
        switch (form.check()) {
            case NAME:
                reject(binding.edtAddNameProduct, R.string.product_name_invalid);
                break;
            case BRAND:
                reject(binding.edtAddProductionCompanyProduct, R.string.product_brand_invalid);
                break;
            case PRICE:
                reject(binding.edtAddPriceProduct, R.string.product_price_invalid);
                break;
            case STOCK:
                reject(binding.edtAddQuantityProduct, R.string.product_stock_invalid);
                break;
            default:
                viewModel.save(form.toInput(specs()));
        }
    }

    private EditText[] specFields() {
        return new EditText[]{
                binding.edtAddScreenSizeProduct,
                binding.edtAddScreenTechnologyProduct,
                binding.edtAddScreenFeatureProduct,
                binding.edtAddRearCameraProduct,
                binding.edtAddVideoRearCameraProduct,
                binding.edtAddFrontCameraProduct,
                binding.edtAddVideoFrontCameraProduct,
                binding.edtAddChipsetProduct,
                binding.edtAddRamProduct,
                binding.edtAddRomProduct,
                binding.edtAddPinProduct,
                binding.edtAddChargerProduct,
                binding.edtAddOperatingSystemProduct,
                binding.edtAddNetworkSupportProduct,
                binding.edtAddWifiProduct,
                binding.edtAddBluetoothProduct,
                binding.edtAddGPSProduct,
                binding.edtAddWaterproofProduct,
                binding.edtAddAudioTechnologyProduct
        };
    }

    private void reject(EditText field, @StringRes int message) {
        field.setError(getString(message));
        field.requestFocus();
    }

    private ProductSpecs specs() {
        ProductSpecs specs = new ProductSpecs();
        specs.screenSize = typed(binding.edtAddScreenSizeProduct);
        specs.screenTechnology = typed(binding.edtAddScreenTechnologyProduct);
        specs.screenFeature = typed(binding.edtAddScreenFeatureProduct);
        specs.rearCamera = typed(binding.edtAddRearCameraProduct);
        specs.rearVideo = typed(binding.edtAddVideoRearCameraProduct);
        specs.frontCamera = typed(binding.edtAddFrontCameraProduct);
        specs.frontVideo = typed(binding.edtAddVideoFrontCameraProduct);
        specs.chipset = typed(binding.edtAddChipsetProduct);
        specs.ram = typed(binding.edtAddRamProduct);
        specs.rom = typed(binding.edtAddRomProduct);
        specs.battery = typed(binding.edtAddPinProduct);
        specs.charger = typed(binding.edtAddChargerProduct);
        specs.operatingSystem = typed(binding.edtAddOperatingSystemProduct);
        specs.network = typed(binding.edtAddNetworkSupportProduct);
        specs.wifi = typed(binding.edtAddWifiProduct);
        specs.bluetooth = typed(binding.edtAddBluetoothProduct);
        specs.gps = typed(binding.edtAddGPSProduct);
        specs.waterproof = typed(binding.edtAddWaterproofProduct);
        specs.audio = typed(binding.edtAddAudioTechnologyProduct);
        return specs;
    }

    private void fill(Product product) {
        fill(binding.edtAddNameProduct, product.name);
        fill(binding.edtAddProductionCompanyProduct, product.brand);
        fill(binding.edtAddPriceProduct, String.valueOf(product.price));
        fill(binding.edtAddQuantityProduct, String.valueOf(product.stock));
        ProductSpecs specs = product.specs;
        if (specs == null) {
            return;
        }
        fill(binding.edtAddScreenSizeProduct, specs.screenSize);
        fill(binding.edtAddScreenTechnologyProduct, specs.screenTechnology);
        fill(binding.edtAddScreenFeatureProduct, specs.screenFeature);
        fill(binding.edtAddRearCameraProduct, specs.rearCamera);
        fill(binding.edtAddVideoRearCameraProduct, specs.rearVideo);
        fill(binding.edtAddFrontCameraProduct, specs.frontCamera);
        fill(binding.edtAddVideoFrontCameraProduct, specs.frontVideo);
        fill(binding.edtAddChipsetProduct, specs.chipset);
        fill(binding.edtAddRamProduct, specs.ram);
        fill(binding.edtAddRomProduct, specs.rom);
        fill(binding.edtAddPinProduct, specs.battery);
        fill(binding.edtAddChargerProduct, specs.charger);
        fill(binding.edtAddOperatingSystemProduct, specs.operatingSystem);
        fill(binding.edtAddNetworkSupportProduct, specs.network);
        fill(binding.edtAddWifiProduct, specs.wifi);
        fill(binding.edtAddBluetoothProduct, specs.bluetooth);
        fill(binding.edtAddGPSProduct, specs.gps);
        fill(binding.edtAddWaterproofProduct, specs.waterproof);
        fill(binding.edtAddAudioTechnologyProduct, specs.audio);
    }

    private void fill(EditText field, String value) {
        field.setText(value);
    }

    private String typed(EditText field) {
        return field.getText().toString().trim();
    }

    private void toast(@StringRes int text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        busy.dismiss();
        super.onDestroy();
    }
}
