package com.example.goodphone.ui.common;

import android.graphics.Paint;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.domain.Money;

/** The price before a sale, struck through; hidden when the product is not on sale. */
public final class SalePrice {
    private SalePrice() {
    }

    /** Keeps the line of the price free, so that cards next to each other are equally tall. */
    static void showInCard(@NonNull TextView view, @NonNull ProductSummary product) {
        show(view, product);
        if (product.originalPrice == null) {
            view.setVisibility(View.INVISIBLE);
        }
    }

    public static void show(@NonNull TextView view, @NonNull ProductSummary product) {
        boolean onSale = product.originalPrice != null;
        view.setVisibility(onSale ? View.VISIBLE : View.GONE);
        if (onSale) {
            String before = Money.format(product.originalPrice);
            view.setText(before);
            // A screen reader does not say that the text is struck through.
            view.setContentDescription(
                    view.getResources().getString(R.string.price_before_sale, before));
            view.setPaintFlags(view.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }
}
