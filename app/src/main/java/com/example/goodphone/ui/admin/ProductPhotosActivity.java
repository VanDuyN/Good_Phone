package com.example.goodphone.ui.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Photo;
import com.example.goodphone.databinding.ActivityProductPhotosBinding;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** Staff add and remove the photos customers can swipe through. */
@AndroidEntryPoint
public class ProductPhotosActivity extends AppCompatActivity {
    private ActivityProductPhotosBinding binding;
    private ProductPhotosViewModel viewModel;
    private ProductPhotoAdapter adapter;
    private BusyDialog busy;
    private ActivityResultLauncher<PickVisualMediaRequest> picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductPhotosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ProductPhotosViewModel.class);
        busy = new BusyDialog(this, R.string.product_saving);
        picker = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                this::readPhoto);
        adapter = new ProductPhotoAdapter(photo -> Dialogs.confirm(this, R.string.photos_delete,
                R.string.photos_delete_detail, R.string.photos_delete, () -> viewModel.delete(photo)));

        binding.titleBar.tvTitle.setText(R.string.photos_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.photoList.setLayoutManager(new LinearLayoutManager(this));
        binding.photoList.setAdapter(adapter);
        binding.btnAddPhoto.setOnClickListener(view ->
                picker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        viewModel.photos().observe(this, this::show);
        viewModel.busy().observe(this, busy::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                toast(text);
            }
        });
    }

    private void show(UiState<List<Photo>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.btnAddPhoto.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        binding.photoList.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (loaded.isLoading()) {
            binding.photoState.showLoading();
        } else if (loaded.error != null) {
            binding.photoState.showError(loaded.error, viewModel::load);
        } else if (!filled) {
            binding.photoState.showEmpty(R.string.photos_empty);
        } else {
            binding.photoState.hide();
        }
        if (loaded.data != null) {
            adapter.submitList(loaded.data);
        }
    }

    private void readPhoto(@Nullable Uri photo) {
        if (photo == null) {
            return;
        }
        PickedImage.read(this, photo, jpeg -> {
            if (jpeg == null) {
                toast(R.string.product_image_unreadable);
            } else {
                viewModel.add(jpeg);
            }
        });
    }

    private void toast(@StringRes int text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        busy.dismiss();
        super.onDestroy();
    }
}
