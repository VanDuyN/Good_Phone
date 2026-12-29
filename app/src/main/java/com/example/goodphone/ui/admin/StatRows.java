package com.example.goodphone.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.databinding.ItemStatBinding;

/** The lines that the figures are shown on. */
final class StatRows {
    private StatRows() {
    }

    static View add(@NonNull ViewGroup rows, String label, @Nullable String detail,
                    String value) {
        ItemStatBinding row = ItemStatBinding.inflate(
                LayoutInflater.from(rows.getContext()), rows, true);
        row.tvLabel.setText(label);
        row.tvDetail.setText(detail);
        row.tvValue.setText(value);
        return row.getRoot();
    }
}
