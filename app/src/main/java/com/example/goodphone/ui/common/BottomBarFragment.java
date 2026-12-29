package com.example.goodphone.ui.common;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.cart.CartActivity;
import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.ui.order.OrdersActivity;
import com.example.goodphone.ui.profile.ProfileActivity;

import dagger.hilt.android.AndroidEntryPoint;

/** Tabs of the customer screens. Home stays at the bottom of the stack, the others replace each other. */
@AndroidEntryPoint
public class BottomBarFragment extends Fragment {
    private BottomBarViewModel viewModel;

    public BottomBarFragment() {
        super(R.layout.fragment_navigation_bar);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(BottomBarViewModel.class);
        bind(view, R.id.btnBar_Home, HomeActivity.class, false);
        bind(view, R.id.btnBar_Cart, CartActivity.class, true);
        bind(view, R.id.btnBar_Convert, OrdersActivity.class, true);
        bind(view, R.id.btnBar_Profile, ProfileActivity.class, false);
    }

    private void bind(View bar, @IdRes int id, Class<? extends Activity> screen,
                      boolean needsAccount) {
        View tab = bar.findViewById(id);
        boolean current = screen.isInstance(requireActivity());
        tab.setSelected(current);
        tab.setBackgroundColor(ContextCompat.getColor(requireContext(),
                current ? R.color.green_dark : R.color.white));
        tab.setOnClickListener(view -> {
            if (current) {
                return;
            }
            if (!viewModel.mayOpen(needsAccount)) {
                askToSignIn();
            } else {
                open(screen);
            }
        });
    }

    private void askToSignIn() {
        Dialogs.confirm(requireContext(), R.string.sign_in_required_title,
                R.string.sign_in_required_detail, R.string.sign_in,
                () -> startActivity(new Intent(requireContext(), LoginActivity.class)));
    }

    private void open(Class<? extends Activity> screen) {
        Activity from = requireActivity();
        if (screen == HomeActivity.class) {
            from.startActivity(new Intent(from, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP
                            | Intent.FLAG_ACTIVITY_NO_ANIMATION));
            return;
        }
        from.startActivity(new Intent(from, screen).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION));
        if (!(from instanceof HomeActivity)) {
            from.finish();
        }
    }
}
