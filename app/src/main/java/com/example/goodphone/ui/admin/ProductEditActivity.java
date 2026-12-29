package com.example.goodphone.ui.admin;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.domain.ProductForm;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;

/** Adds a product, or changes one when started with an id. */
public class ProductEditActivity extends AppCompatActivity {
    private static final String EXTRA_ID = "id";
    private static final String STATE_FILLED = "filled";
    private static final int[] SPEC_FIELDS = {
            R.id.edt_Add_Screen_Size_Product,
            R.id.edt_Add_Screen_Technology_Product,
            R.id.edt_Add_Screen_Feature_Product,
            R.id.edt_Add_Rear_Camera_Product,
            R.id.edt_Add_Video_Rear_Camera_Product,
            R.id.edt_Add_Front_Camera_Product,
            R.id.edt_Add_Video_Front_Camera_Product,
            R.id.edt_Add_Chipset_Product,
            R.id.edt_Add_Ram_Product,
            R.id.edt_Add_Rom_Product,
            R.id.edt_Add_Pin_Product,
            R.id.edt_Add_Charger_Product,
            R.id.edt_Add_Operating_System_Product,
            R.id.edt_Add_Network_Support_Product,
            R.id.edt_Add_Wifi_Product,
            R.id.edt_Add_Bluetooth_Product,
            R.id.edt_Add_GPS_Product,
            R.id.edt_Add_Waterproof_Product,
            R.id.edt_Add_Audio_Technology_Product
    };

    private ProductEditViewModel viewModel;
    private BusyDialog busy;
    /** The form is filled in from the server once; after that it belongs to the user. */
    private boolean filled;
    private ActivityResultLauncher<PickVisualMediaRequest> picker;

    public static Intent create(@NonNull Context context) {
        return new Intent(context, ProductEditActivity.class);
    }

    public static Intent edit(@NonNull Context context, @NonNull String productId) {
        return create(context).putExtra(EXTRA_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_edit);
        filled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_FILLED);
        String id = getIntent().getStringExtra(EXTRA_ID);
        viewModel = ViewModels.get(this, ProductEditViewModel.class,
                () -> new ProductEditViewModel(AppContainer.of(this).products, id));
        busy = new BusyDialog(this, R.string.product_saving);
        picker = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                this::readPhoto);

        if (id != null) {
            ((TextView) findViewById(R.id.tv_product_edit_title)).setText(R.string.product_edit);
            ((TextView) findViewById(R.id.btn_Save)).setText(R.string.save);
        }
        for (int field : SPEC_FIELDS) {
            field(field).setFilters(new InputFilter[]{
                    new InputFilter.LengthFilter(ProductForm.SPEC_MAX)});
        }
        findViewById(R.id.btn_Close).setOnClickListener(view -> finish());
        findViewById(R.id.btn_Save).setOnClickListener(view -> save());
        findViewById(R.id.btn_Add_Image_Product).setOnClickListener(view ->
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
                fill(R.id.edt_Add_Quantity_Product, String.valueOf(stock));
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
        StateView state = findViewById(R.id.product_edit_state);
        findViewById(R.id.add_Product_Fragment)
                .setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else {
            state.hide();
            if (viewModel.image() == null) {
                ProductImages.load(findViewById(R.id.btn_Add_Image_Product),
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
        ImageView button = findViewById(R.id.btn_Add_Image_Product);
        Glide.with(this).load(jpeg).into(button);
    }

    private void save() {
        ProductForm form = new ProductForm(typed(R.id.edt_Add_Name_Product),
                typed(R.id.edt_Add_Production_Company_Product),
                typed(R.id.edt_Add_Price_Product), typed(R.id.edt_Add_Quantity_Product));
        switch (form.check()) {
            case NAME:
                reject(R.id.edt_Add_Name_Product, R.string.product_name_invalid);
                break;
            case BRAND:
                reject(R.id.edt_Add_Production_Company_Product, R.string.product_brand_invalid);
                break;
            case PRICE:
                reject(R.id.edt_Add_Price_Product, R.string.product_price_invalid);
                break;
            case STOCK:
                reject(R.id.edt_Add_Quantity_Product, R.string.product_stock_invalid);
                break;
            default:
                viewModel.save(form.toInput(specs()));
        }
    }

    private void reject(@IdRes int id, @StringRes int message) {
        field(id).setError(getString(message));
        field(id).requestFocus();
    }

    private ProductSpecs specs() {
        ProductSpecs specs = new ProductSpecs();
        specs.screenSize = typed(R.id.edt_Add_Screen_Size_Product);
        specs.screenTechnology = typed(R.id.edt_Add_Screen_Technology_Product);
        specs.screenFeature = typed(R.id.edt_Add_Screen_Feature_Product);
        specs.rearCamera = typed(R.id.edt_Add_Rear_Camera_Product);
        specs.rearVideo = typed(R.id.edt_Add_Video_Rear_Camera_Product);
        specs.frontCamera = typed(R.id.edt_Add_Front_Camera_Product);
        specs.frontVideo = typed(R.id.edt_Add_Video_Front_Camera_Product);
        specs.chipset = typed(R.id.edt_Add_Chipset_Product);
        specs.ram = typed(R.id.edt_Add_Ram_Product);
        specs.rom = typed(R.id.edt_Add_Rom_Product);
        specs.battery = typed(R.id.edt_Add_Pin_Product);
        specs.charger = typed(R.id.edt_Add_Charger_Product);
        specs.operatingSystem = typed(R.id.edt_Add_Operating_System_Product);
        specs.network = typed(R.id.edt_Add_Network_Support_Product);
        specs.wifi = typed(R.id.edt_Add_Wifi_Product);
        specs.bluetooth = typed(R.id.edt_Add_Bluetooth_Product);
        specs.gps = typed(R.id.edt_Add_GPS_Product);
        specs.waterproof = typed(R.id.edt_Add_Waterproof_Product);
        specs.audio = typed(R.id.edt_Add_Audio_Technology_Product);
        return specs;
    }

    private void fill(Product product) {
        fill(R.id.edt_Add_Name_Product, product.name);
        fill(R.id.edt_Add_Production_Company_Product, product.brand);
        fill(R.id.edt_Add_Price_Product, String.valueOf(product.price));
        fill(R.id.edt_Add_Quantity_Product, String.valueOf(product.stock));
        ProductSpecs specs = product.specs;
        if (specs == null) {
            return;
        }
        fill(R.id.edt_Add_Screen_Size_Product, specs.screenSize);
        fill(R.id.edt_Add_Screen_Technology_Product, specs.screenTechnology);
        fill(R.id.edt_Add_Screen_Feature_Product, specs.screenFeature);
        fill(R.id.edt_Add_Rear_Camera_Product, specs.rearCamera);
        fill(R.id.edt_Add_Video_Rear_Camera_Product, specs.rearVideo);
        fill(R.id.edt_Add_Front_Camera_Product, specs.frontCamera);
        fill(R.id.edt_Add_Video_Front_Camera_Product, specs.frontVideo);
        fill(R.id.edt_Add_Chipset_Product, specs.chipset);
        fill(R.id.edt_Add_Ram_Product, specs.ram);
        fill(R.id.edt_Add_Rom_Product, specs.rom);
        fill(R.id.edt_Add_Pin_Product, specs.battery);
        fill(R.id.edt_Add_Charger_Product, specs.charger);
        fill(R.id.edt_Add_Operating_System_Product, specs.operatingSystem);
        fill(R.id.edt_Add_Network_Support_Product, specs.network);
        fill(R.id.edt_Add_Wifi_Product, specs.wifi);
        fill(R.id.edt_Add_Bluetooth_Product, specs.bluetooth);
        fill(R.id.edt_Add_GPS_Product, specs.gps);
        fill(R.id.edt_Add_Waterproof_Product, specs.waterproof);
        fill(R.id.edt_Add_Audio_Technology_Product, specs.audio);
    }

    private void fill(@IdRes int id, String value) {
        field(id).setText(value);
    }

    private EditText field(@IdRes int id) {
        return findViewById(id);
    }

    private String typed(@IdRes int id) {
        return field(id).getText().toString().trim();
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
