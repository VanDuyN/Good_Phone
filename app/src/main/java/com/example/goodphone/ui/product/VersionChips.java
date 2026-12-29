package com.example.goodphone.ui.product;

import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductVersion;
import com.example.goodphone.databinding.ItemVersionBinding;
import com.example.goodphone.domain.Money;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/** The versions of a phone to choose between; the one on screen is ticked. */
final class VersionChips {
    interface Listener {
        void onChosen(@NonNull String productId);
    }

    private VersionChips() {
    }

    static void show(@NonNull ChipGroup group, @NonNull Product product,
                     @NonNull Listener listener) {
        group.removeAllViews();
        group.setVisibility(product.hasOtherVersions() ? View.VISIBLE : View.GONE);
        if (!product.hasOtherVersions()) {
            return;
        }
        for (ProductVersion version : product.versions) {
            boolean current = version.id.equals(product.id);
            Chip chip = ItemVersionBinding.inflate(
                    LayoutInflater.from(group.getContext()), group, false).getRoot();
            chip.setId(View.generateViewId());
            chip.setText(group.getContext().getString(R.string.version_choice,
                    version.versionName, Money.format(version.price)));
            chip.setChecked(current);
            if (!current) {
                chip.setOnClickListener(view -> listener.onChosen(version.id));
            }
            group.addView(chip);
        }
    }
}
