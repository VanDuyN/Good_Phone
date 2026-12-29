package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.ViewModels;

public class ProfileActivity extends AppCompatActivity {
    private View editButton;

    static ProfileViewModel viewModel(@NonNull AppCompatActivity activity) {
        AppContainer app = AppContainer.of(activity);
        return ViewModels.get(activity, ProfileViewModel.class,
                () -> new ProfileViewModel(app.auth, app.addresses, app.sessions));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        SessionManager sessions = AppContainer.of(this).sessions;
        editButton = findViewById(R.id.btn_editProfile);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.layout_profile, new InfoProfileFragment())
                    .commit();
            if (!sessions.isAdmin()) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nevigation_bar, new BottomBarFragment())
                        .commit();
            }
        }

        View exit = findViewById(R.id.btn_Exit_Profile);
        exit.setVisibility(sessions.isAdmin() ? View.VISIBLE : View.GONE);
        exit.setOnClickListener(view -> finish());

        editButton.setOnClickListener(view -> getSupportFragmentManager().beginTransaction()
                .replace(R.id.layout_profile, new EditProfileFragment())
                .addToBackStack(null)
                .commit());
        getSupportFragmentManager().addOnBackStackChangedListener(this::showEditButton);
        showEditButton();

        viewModel(this).message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditButton() {
        FragmentManager fragments = getSupportFragmentManager();
        boolean editing = fragments.getBackStackEntryCount() > 0;
        if (!AppContainer.of(this).sessions.isSignedIn()) {
            editButton.setVisibility(View.GONE);
        } else {
            editButton.setVisibility(editing ? View.INVISIBLE : View.VISIBLE);
        }
    }
}
