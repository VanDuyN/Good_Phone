package com.example.goodphone.ui.common;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;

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
        bind(view, R.id.btnBar_Home, Navigator.Tab.HOME, false);
        bind(view, R.id.btnBar_Cart, Navigator.Tab.CART, true);
        bind(view, R.id.btnBar_Convert, Navigator.Tab.ORDERS, true);
        bind(view, R.id.btnBar_Profile, Navigator.Tab.PROFILE, false);
    }

    private void bind(View bar, @IdRes int id, Navigator.Tab tab, boolean needsAccount) {
        View button = bar.findViewById(id);
        boolean current = tab.isShownBy(requireActivity());
        button.setSelected(current);
        button.setBackgroundColor(ContextCompat.getColor(requireContext(),
                current ? R.color.green_dark : R.color.white));
        button.setOnClickListener(view -> {
            if (current) {
                return;
            }
            if (!viewModel.mayOpen(needsAccount)) {
                askToSignIn();
            } else {
                Navigator.openTab(requireActivity(), tab);
            }
        });
    }

    private void askToSignIn() {
        Dialogs.confirm(requireContext(), R.string.sign_in_required_title,
                R.string.sign_in_required_detail, R.string.sign_in,
                () -> Navigator.openLogin(requireContext()));
    }
}
