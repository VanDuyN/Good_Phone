package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.ui.common.BottomBarFragment;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfileActivity extends AppCompatActivity {
    private ProfileViewModel viewModel;
    private View editButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        editButton = findViewById(R.id.btn_editProfile);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.layout_profile, new InfoProfileFragment())
                    .commit();
            if (!viewModel.isAdmin()) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nevigation_bar, new BottomBarFragment())
                        .commit();
            }
        }

        View exit = findViewById(R.id.btn_Exit_Profile);
        exit.setVisibility(viewModel.isAdmin() ? View.VISIBLE : View.GONE);
        exit.setOnClickListener(view -> finish());

        editButton.setOnClickListener(view -> getSupportFragmentManager().beginTransaction()
                .replace(R.id.layout_profile, new EditProfileFragment())
                .addToBackStack(null)
                .commit());
        getSupportFragmentManager().addOnBackStackChangedListener(this::showEditButton);
        showEditButton();

        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditButton() {
        FragmentManager fragments = getSupportFragmentManager();
        boolean editing = fragments.getBackStackEntryCount() > 0;
        if (!viewModel.isSignedIn()) {
            editButton.setVisibility(View.GONE);
        } else {
            editButton.setVisibility(editing ? View.INVISIBLE : View.VISIBLE);
        }
    }
}
