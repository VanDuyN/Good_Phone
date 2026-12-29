package com.example.goodphone.ui.review;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.databinding.ActivityStaffReviewsBinding;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** Where staff answer the reviews of all products, or of one that is hidden from the shop. */
@AndroidEntryPoint
public class StaffReviewsActivity extends AppCompatActivity {
    private ActivityStaffReviewsBinding binding;
    private StaffReviewsViewModel viewModel;
    private ReviewAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStaffReviewsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(StaffReviewsViewModel.class);
        adapter = new ReviewAdapter(true, new ReviewActions(this, viewModel));
        binding.titleBar.tvTitle.setText(R.string.reviews_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.reviewList.setLayoutManager(new LinearLayoutManager(this));
        binding.reviewList.setAdapter(adapter);
        binding.reviewList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);
        binding.cbUnanswered.setChecked(viewModel.unansweredOnly());
        binding.cbUnanswered.setOnCheckedChangeListener(
                (box, checked) -> viewModel.showUnansweredOnly(checked));

        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void show(UiState<List<Review>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.reviewState.showLoading();
        } else if (loaded.error != null) {
            binding.reviewState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.reviewState.showEmpty(viewModel.unansweredOnly()
                    ? R.string.reviews_all_answered : R.string.reviews_empty);
        } else {
            binding.reviewState.hide();
        }
    }
}
