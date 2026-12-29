package com.example.goodphone.ui.admin;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.repo.OrderFilter;
import com.example.goodphone.data.repo.OrderFilter.Buyer;
import com.example.goodphone.data.repo.OrderFilter.Period;
import com.example.goodphone.data.repo.OrderFilter.Sort;
import com.example.goodphone.databinding.ViewOrderFiltersBinding;
import com.example.goodphone.ui.common.Choices;

import java.util.Arrays;
import java.util.function.Function;

/** The row above the staff order list: its order, the days and the kind of customer. */
final class OrderFilterBar {
    private final ViewOrderFiltersBinding views;
    private final AdminOrdersViewModel list;

    private OrderFilterBar(ViewOrderFiltersBinding views, AdminOrdersViewModel list) {
        this.views = views;
        this.list = list;
    }

    static void bind(@NonNull ViewOrderFiltersBinding views, @NonNull AdminOrdersViewModel list) {
        OrderFilterBar bar = new OrderFilterBar(views, list);
        bar.showChosen();
        views.btnOrderSort.setOnClickListener(view -> bar.choose(R.string.sort_title,
                Sort.values(), list.filter().sort, OrderFilterBar::label,
                sort -> list.filter().withSort(sort)));
        views.btnPeriod.setOnClickListener(view -> bar.choose(R.string.order_period_title,
                Period.values(), list.filter().period, OrderFilterBar::label,
                period -> list.filter().withPeriod(period)));
        views.btnBuyer.setOnClickListener(view -> bar.choose(R.string.order_buyer_title,
                Buyer.values(), list.filter().buyer, OrderFilterBar::label,
                buyer -> list.filter().withBuyer(buyer)));
        views.btnBuyer.setVisibility(
                list.filter().customerId == null ? View.VISIBLE : View.GONE);
    }

    private <T> void choose(@StringRes int title, T[] choices, T chosen,
                            Function<T, Integer> label, Function<T, OrderFilter> pick) {
        Choices.ask(views.getRoot().getContext(), title, Arrays.asList(choices), chosen, label,
                choice -> {
                    list.filter(pick.apply(choice));
                    showChosen();
                });
    }

    private void showChosen() {
        Context context = views.getRoot().getContext();
        OrderFilter filter = list.filter();
        views.btnOrderSort.setText(context.getString(R.string.sort_by,
                context.getString(label(filter.sort))));
        views.btnPeriod.setText(context.getString(R.string.order_period,
                context.getString(label(filter.period))));
        views.btnBuyer.setText(context.getString(R.string.order_buyer,
                context.getString(label(filter.buyer))));
    }

    @StringRes
    private static int label(Sort sort) {
        switch (sort) {
            case OLDEST:
                return R.string.sort_oldest;
            case HIGHEST_TOTAL:
                return R.string.sort_highest_total;
            default:
                return R.string.sort_newest;
        }
    }

    @StringRes
    private static int label(Period period) {
        switch (period) {
            case TODAY:
                return R.string.period_today;
            case LAST_7_DAYS:
                return R.string.period_7_days;
            case LAST_30_DAYS:
                return R.string.period_30_days;
            default:
                return R.string.period_all;
        }
    }

    @StringRes
    private static int label(Buyer buyer) {
        switch (buyer) {
            case WITH_ACCOUNT:
                return R.string.buyer_with_account;
            case GUEST:
                return R.string.buyer_guest;
            default:
                return R.string.buyer_anyone;
        }
    }
}
