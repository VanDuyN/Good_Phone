package com.example.goodphone.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.example.goodphone.R;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductQuery.Sort;
import com.example.goodphone.databinding.ViewProductFiltersBinding;

/** The row above a product list: how it is sorted, and whether sold-out products show. */
public final class ProductFilterBar {
    public interface Listener {
        void onSort(@NonNull Sort sort);

        void onInStockOnly(boolean only);
    }

    private final ViewProductFiltersBinding views;
    private final Sort[] choices;
    private final Listener listener;
    private Sort chosen;

    private ProductFilterBar(ViewProductFiltersBinding views, Sort[] choices, Sort chosen,
                             Listener listener) {
        this.views = views;
        this.choices = choices;
        this.chosen = chosen;
        this.listener = listener;
    }

    public static void bind(@NonNull ViewProductFiltersBinding views, @NonNull ProductQuery query,
                            @NonNull Listener listener, @NonNull Sort... choices) {
        ProductFilterBar bar = new ProductFilterBar(views, choices, query.sort, listener);
        bar.showChosen();
        views.btnSort.setOnClickListener(view -> bar.choose());
        views.cbInStock.setChecked(query.inStockOnly);
        // Not saved with the views: the query in the ViewModel is what the list shows.
        views.cbInStock.setSaveEnabled(false);
        views.cbInStock.setOnCheckedChangeListener(
                (button, checked) -> listener.onInStockOnly(checked));
    }

    private void choose() {
        Context context = views.getRoot().getContext();
        CharSequence[] labels = new CharSequence[choices.length];
        int current = -1;
        for (int i = 0; i < choices.length; i++) {
            labels[i] = context.getText(label(choices[i]));
            if (choices[i] == chosen) {
                current = i;
            }
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.sort_title)
                .setSingleChoiceItems(labels, current, (dialog, index) -> {
                    dialog.dismiss();
                    chosen = choices[index];
                    showChosen();
                    listener.onSort(chosen);
                })
                .show();
    }

    private void showChosen() {
        Context context = views.getRoot().getContext();
        views.btnSort.setText(context.getString(R.string.sort_by,
                context.getString(label(chosen))));
    }

    @StringRes
    private static int label(Sort sort) {
        switch (sort) {
            case BEST_SELLING:
                return R.string.sort_best_selling;
            case PRICE_ASC:
                return R.string.sort_price_asc;
            case PRICE_DESC:
                return R.string.sort_price_desc;
            case NAME:
                return R.string.sort_name;
            case STOCK_ASC:
                return R.string.sort_stock_asc;
            default:
                return R.string.sort_newest;
        }
    }
}
