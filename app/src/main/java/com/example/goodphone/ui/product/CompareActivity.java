package com.example.goodphone.ui.product;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityCompareBinding;
import com.example.goodphone.databinding.ItemCompareBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.PhoneComparison;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.SalePrice;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** The specification sheets of two phones side by side, with the lines that differ marked. */
@AndroidEntryPoint
public class CompareActivity extends AppCompatActivity {
    private ActivityCompareBinding binding;
    private CompareViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCompareBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CompareViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.compare_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnChooseOther.setOnClickListener(view -> {
            Navigator.chooseToCompare(this, viewModel.firstId());
            finish();
        });
        binding.cbOnlyDifferences.setChecked(viewModel.isOnlyDifferences());
        binding.cbOnlyDifferences.setOnCheckedChangeListener(
                (box, checked) -> viewModel.showOnlyDifferences(checked));

        viewModel.comparison().observe(this, this::show);
        viewModel.rows().observe(this, this::showRows);
    }

    private void show(UiState<PhoneComparison> loaded) {
        binding.compareContent.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.compareState.showLoading();
        } else if (loaded.error != null) {
            binding.compareState.showError(loaded.error, viewModel::load);
        } else {
            binding.compareState.hide();
            showPhones(loaded.data);
        }
    }

    private void showPhones(PhoneComparison phones) {
        binding.tvFirstName.setText(phones.first.name);
        binding.tvSecondName.setText(phones.second.name);
        ProductImages.load(binding.imgFirst, phones.first.imageUrl);
        ProductImages.load(binding.imgSecond, phones.second.imageUrl);
        binding.tvFirstPrice.setText(Money.format(phones.first.price));
        binding.tvSecondPrice.setText(Money.format(phones.second.price));
        SalePrice.show(binding.tvFirstOriginalPrice, phones.first);
        SalePrice.show(binding.tvSecondOriginalPrice, phones.second);
    }

    private void showRows(List<PhoneComparison.Row> rows) {
        binding.compareRows.removeAllViews();
        for (PhoneComparison.Row row : rows) {
            ItemCompareBinding line =
                    ItemCompareBinding.inflate(getLayoutInflater(), binding.compareRows, true);
            // The label of the memory line is broken in two for the narrow table on the sheet.
            String label = getString(label(row.field)).replace('\n', ' ');
            line.tvLabel.setText(label);
            showValue(line.tvFirst, row.first, row.isDifferent);
            showValue(line.tvSecond, row.second, row.isDifferent);
            if (row.isDifferent) {
                line.getRoot().setBackgroundResource(R.color.green_light);
                line.tvLabel.setContentDescription(getString(R.string.compare_different, label));
            }
        }
        binding.tvNoRows.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        binding.tvNoRows.setText(viewModel.isOnlyDifferences()
                ? R.string.compare_no_differences : R.string.compare_no_specs);
    }

    private static void showValue(TextView view, String value, boolean different) {
        view.setText(SpecsDialog.orDash(value));
        if (different) {
            view.setTypeface(view.getTypeface(), Typeface.BOLD);
        }
    }

    @StringRes
    private static int label(PhoneComparison.Field field) {
        switch (field) {
            case SCREEN_SIZE:
                return R.string.specs_screen_size;
            case SCREEN_TECHNOLOGY:
                return R.string.specs_screen_technology;
            case SCREEN_FEATURE:
                return R.string.specs_screen_feature;
            case REAR_CAMERA:
                return R.string.specs_rear_camera;
            case REAR_VIDEO:
                return R.string.specs_rear_video;
            case FRONT_CAMERA:
                return R.string.specs_front_camera;
            case FRONT_VIDEO:
                return R.string.specs_front_video;
            case CHIPSET:
                return R.string.specs_chipset;
            case RAM:
                return R.string.specs_ram;
            case ROM:
                return R.string.specs_rom;
            case BATTERY:
                return R.string.specs_battery;
            case CHARGER:
                return R.string.specs_charger;
            case OPERATING_SYSTEM:
                return R.string.specs_operating_system;
            case NETWORK:
                return R.string.specs_network;
            case WIFI:
                return R.string.specs_wifi;
            case BLUETOOTH:
                return R.string.specs_bluetooth;
            case GPS:
                return R.string.specs_gps;
            case WATERPROOF:
                return R.string.specs_waterproof;
            case AUDIO:
                return R.string.specs_audio;
            default:
                throw new IllegalArgumentException(field.name());
        }
    }
}
