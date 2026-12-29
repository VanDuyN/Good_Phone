package com.example.goodphone.ui.common;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.FragmentBottomBarBinding;

import dagger.hilt.android.AndroidEntryPoint;

/** Tabs of the customer screens. Home stays at the bottom of the stack, the others replace each other. */
@AndroidEntryPoint
public class BottomBarFragment extends Fragment {
    private BottomBarViewModel viewModel;

    public BottomBarFragment() {
        super(R.layout.fragment_bottom_bar);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(BottomBarViewModel.class);
        FragmentBottomBarBinding binding = FragmentBottomBarBinding.bind(view);
        bind(binding.btnBarHome, Navigator.Tab.HOME, false);
        bind(binding.btnBarCart, Navigator.Tab.CART, true);
        bind(binding.btnBarConvert, Navigator.Tab.ORDERS, true);
        bind(binding.btnBarProfile, Navigator.Tab.PROFILE, false);
    }

    private void bind(View button, Navigator.Tab tab, boolean needsAccount) {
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
