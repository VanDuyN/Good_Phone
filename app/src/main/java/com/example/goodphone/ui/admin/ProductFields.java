package com.example.goodphone.ui.admin;

import android.text.InputFilter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.databinding.ActivityProductEditBinding;
import com.example.goodphone.domain.ProductForm;

/** The input fields of the product form: which one holds what. */
final class ProductFields {
    private final ActivityProductEditBinding views;

    ProductFields(@NonNull ActivityProductEditBinding views) {
        this.views = views;
        for (EditText field : specFields()) {
            field.setFilters(new InputFilter[]{
                    new InputFilter.LengthFilter(ProductForm.SPEC_MAX)});
        }
    }

    void show(@NonNull Product product) {
        views.edtAddNameProduct.setText(product.name);
        views.edtAddProductionCompanyProduct.setText(product.brand);
        views.edtModel.setText(product.model);
        views.edtVersionName.setText(product.versionName);
        views.edtAddPriceProduct.setText(String.valueOf(product.price));
        views.edtOriginalPrice.setText(product.originalPrice == null
                ? "" : String.valueOf(product.originalPrice));
        showStock(product.stock);
        views.cbHideProduct.setChecked(product.isHidden);
        if (product.specs != null) {
            show(product.specs);
        }
    }

    void showStock(int stock) {
        views.edtAddQuantityProduct.setText(String.valueOf(stock));
    }

    @NonNull
    ProductForm form() {
        return new ProductForm(typed(views.edtAddNameProduct),
                typed(views.edtAddProductionCompanyProduct),
                typed(views.edtAddPriceProduct), typed(views.edtOriginalPrice),
                typed(views.edtAddQuantityProduct))
                .versionOf(typed(views.edtModel), typed(views.edtVersionName));
    }

    boolean isHidden() {
        return views.cbHideProduct.isChecked();
    }

    /** Points at the field to correct. */
    void reject(@NonNull ProductForm.Problem problem) {
        switch (problem) {
            case NAME:
                reject(views.edtAddNameProduct, R.string.product_name_invalid);
                break;
            case BRAND:
                reject(views.edtAddProductionCompanyProduct, R.string.product_brand_invalid);
                break;
            case MODEL:
                reject(views.edtModel, R.string.product_model_invalid);
                break;
            case VERSION:
                reject(views.edtVersionName, R.string.product_version_invalid);
                break;
            case PRICE:
                reject(views.edtAddPriceProduct, R.string.product_price_invalid);
                break;
            case ORIGINAL_PRICE:
                reject(views.edtOriginalPrice, R.string.product_original_price_invalid);
                break;
            case STOCK:
                reject(views.edtAddQuantityProduct, R.string.product_stock_invalid);
                break;
            default:
        }
    }

    @NonNull
    ProductSpecs specs() {
        ProductSpecs specs = new ProductSpecs();
        specs.screenSize = typed(views.edtAddScreenSizeProduct);
        specs.screenTechnology = typed(views.edtAddScreenTechnologyProduct);
        specs.screenFeature = typed(views.edtAddScreenFeatureProduct);
        specs.rearCamera = typed(views.edtAddRearCameraProduct);
        specs.rearVideo = typed(views.edtAddVideoRearCameraProduct);
        specs.frontCamera = typed(views.edtAddFrontCameraProduct);
        specs.frontVideo = typed(views.edtAddVideoFrontCameraProduct);
        specs.chipset = typed(views.edtAddChipsetProduct);
        specs.ram = typed(views.edtAddRamProduct);
        specs.rom = typed(views.edtAddRomProduct);
        specs.battery = typed(views.edtAddPinProduct);
        specs.charger = typed(views.edtAddChargerProduct);
        specs.operatingSystem = typed(views.edtAddOperatingSystemProduct);
        specs.network = typed(views.edtAddNetworkSupportProduct);
        specs.wifi = typed(views.edtAddWifiProduct);
        specs.bluetooth = typed(views.edtAddBluetoothProduct);
        specs.gps = typed(views.edtAddGPSProduct);
        specs.waterproof = typed(views.edtAddWaterproofProduct);
        specs.audio = typed(views.edtAddAudioTechnologyProduct);
        return specs;
    }

    private void show(ProductSpecs specs) {
        views.edtAddScreenSizeProduct.setText(specs.screenSize);
        views.edtAddScreenTechnologyProduct.setText(specs.screenTechnology);
        views.edtAddScreenFeatureProduct.setText(specs.screenFeature);
        views.edtAddRearCameraProduct.setText(specs.rearCamera);
        views.edtAddVideoRearCameraProduct.setText(specs.rearVideo);
        views.edtAddFrontCameraProduct.setText(specs.frontCamera);
        views.edtAddVideoFrontCameraProduct.setText(specs.frontVideo);
        views.edtAddChipsetProduct.setText(specs.chipset);
        views.edtAddRamProduct.setText(specs.ram);
        views.edtAddRomProduct.setText(specs.rom);
        views.edtAddPinProduct.setText(specs.battery);
        views.edtAddChargerProduct.setText(specs.charger);
        views.edtAddOperatingSystemProduct.setText(specs.operatingSystem);
        views.edtAddNetworkSupportProduct.setText(specs.network);
        views.edtAddWifiProduct.setText(specs.wifi);
        views.edtAddBluetoothProduct.setText(specs.bluetooth);
        views.edtAddGPSProduct.setText(specs.gps);
        views.edtAddWaterproofProduct.setText(specs.waterproof);
        views.edtAddAudioTechnologyProduct.setText(specs.audio);
    }

    private EditText[] specFields() {
        return new EditText[]{
                views.edtAddScreenSizeProduct,
                views.edtAddScreenTechnologyProduct,
                views.edtAddScreenFeatureProduct,
                views.edtAddRearCameraProduct,
                views.edtAddVideoRearCameraProduct,
                views.edtAddFrontCameraProduct,
                views.edtAddVideoFrontCameraProduct,
                views.edtAddChipsetProduct,
                views.edtAddRamProduct,
                views.edtAddRomProduct,
                views.edtAddPinProduct,
                views.edtAddChargerProduct,
                views.edtAddOperatingSystemProduct,
                views.edtAddNetworkSupportProduct,
                views.edtAddWifiProduct,
                views.edtAddBluetoothProduct,
                views.edtAddGPSProduct,
                views.edtAddWaterproofProduct,
                views.edtAddAudioTechnologyProduct
        };
    }

    private static void reject(EditText field, @StringRes int message) {
        field.setError(field.getContext().getString(message));
        field.requestFocus();
    }

    private static String typed(EditText field) {
        return field.getText().toString().trim();
    }
}
