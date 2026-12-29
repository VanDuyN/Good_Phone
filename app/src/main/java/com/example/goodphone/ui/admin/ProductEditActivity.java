package com.example.goodphone.ui.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.databinding.ActivityProductEditBinding;
import com.example.goodphone.domain.ProductForm;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductImages;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Adds a product, or changes one when started with an id. */
@AndroidEntryPoint
public class ProductEditActivity extends AppCompatActivity {
    private static final String STATE_FILLED = "filled";

    private ActivityProductEditBinding binding;
    private ProductFields fields;
    private ProductEditViewModel viewModel;
    private BusyDialog busy;
    /** The form is filled in from the server once; after that it belongs to the user. */
    private boolean filled;
    private ActivityResultLauncher<PickVisualMediaRequest> picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        fields = new ProductFields(binding);
        filled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_FILLED);
        viewModel = new ViewModelProvider(this).get(ProductEditViewModel.class);
        busy = new BusyDialog(this, R.string.product_saving);
        picker = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                this::readPhoto);

        if (viewModel.isEditing()) {
            binding.tvProductEditTitle.setText(R.string.product_edit);
            binding.btnSave.setText(R.string.save);
            binding.btnPhotos.setVisibility(View.VISIBLE);
            binding.btnPhotos.setOnClickListener(view -> Navigator.openProductPhotos(this,
                    getIntent().getStringExtra(ProductEditViewModel.ARG_ID)));
            binding.btnHistory.setVisibility(View.VISIBLE);
            binding.btnHistory.setOnClickListener(view -> Navigator.openProductHistory(this,
                    getIntent().getStringExtra(ProductEditViewModel.ARG_ID)));
        }
        binding.btnClose.setOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> save());
        binding.btnAddImageProduct.setOnClickListener(view ->
                picker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        if (viewModel.image() != null) {
            preview(viewModel.image());
        }

        viewModel.product().observe(this, this::show);
        viewModel.busy().observe(this, busy::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                toast(text);
            }
        });
        viewModel.newStock().observe(this, event -> {
            Integer stock = event.take();
            if (stock != null) {
                fields.showStock(stock);
            }
        });
        viewModel.done().observe(this, done -> {
            if (done) {
                finish();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(STATE_FILLED, filled);
    }

    private void show(UiState<Product> loaded) {
        StateView state = binding.productEditState;
        binding.addProductFragment.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else {
            state.hide();
            binding.btnReviews.setVisibility(View.VISIBLE);
            binding.btnReviews.setOnClickListener(view -> {
                if (loaded.data.isHidden) {
                    Navigator.openHiddenProductReviews(this, loaded.data.id);
                } else {
                    Navigator.openReviews(this, loaded.data.id);
                }
            });
            if (viewModel.image() == null) {
                ProductImages.load(binding.btnAddImageProduct, loaded.data.imageUrl);
            }
            if (!filled) {
                filled = true;
                fields.show(loaded.data);
            }
        }
    }

    private void readPhoto(@Nullable Uri photo) {
        if (photo == null) {
            return;
        }
        PickedImage.read(this, photo, jpeg -> {
            if (jpeg == null) {
                toast(R.string.product_image_unreadable);
                return;
            }
            viewModel.setImage(jpeg);
            if (!isDestroyed()) {
                preview(jpeg);
            }
        });
    }

    private void preview(byte[] jpeg) {
        ProductImages.load(binding.btnAddImageProduct, jpeg);
    }

    private void save() {
        ProductForm form = fields.form();
        ProductForm.Problem problem = form.check();
        if (problem == ProductForm.Problem.NONE) {
            ProductInput input = form.toInput(fields.specs());
            input.isHidden = fields.isHidden();
            viewModel.save(input);
        } else {
            fields.reject(problem);
        }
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
