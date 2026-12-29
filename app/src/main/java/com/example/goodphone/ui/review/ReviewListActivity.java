package com.example.goodphone.ui.review;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.databinding.ActivityReviewListBinding;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

@AndroidEntryPoint
public class ReviewListActivity extends AppCompatActivity {
    private ActivityReviewListBinding binding;
    private ReviewListViewModel viewModel;
    private ReviewAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!getIntent().hasExtra(ReviewListViewModel.ARG_PRODUCT)) {
            finish();
            return;
        }
        binding = ActivityReviewListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ReviewListViewModel.class);
        adapter = new ReviewAdapter(viewModel.isStaff(), this::confirmDelete);
        binding.titleBar.tvTitle.setText(R.string.reviews_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.reviewList.setLayoutManager(new LinearLayoutManager(this));
        binding.reviewList.setAdapter(adapter);
        binding.reviewList.addOnScrollListener(new LoadMoreListener(viewModel));

        viewModel.items().observe(this, this::show);
        viewModel.mine().observe(this, this::showMine);
        viewModel.busy().observe(this, busy -> binding.btnWriteReview.setEnabled(!busy));
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showMine(MyReview mine) {
        // A review can outlive the right to write one, and then may still be removed.
        boolean offered = mine.canReview || mine.review != null;
        binding.btnWriteReview.setVisibility(offered ? View.VISIBLE : View.GONE);
        binding.btnWriteReview.setText(
                mine.review == null ? R.string.review_write : R.string.review_edit);
        binding.btnWriteReview.setOnClickListener(view ->
                ReviewDialog.show(this, mine.review, new ReviewDialog.Listener() {
                    @Override
                    public void onSave(int rating, @NonNull String comment) {
                        viewModel.save(rating, comment);
                    }

                    @Override
                    public void onDelete() {
                        Dialogs.confirm(ReviewListActivity.this, R.string.review_delete,
                                R.string.review_delete_mine, R.string.confirm,
                                viewModel::deleteMine);
                    }
                }));
    }

    private void confirmDelete(Review review) {
        Dialogs.confirm(this, R.string.review_delete,
                getString(R.string.review_delete_detail, review.authorName), R.string.confirm,
                () -> viewModel.delete(review));
    }

    private void show(UiState<List<Review>> items) {
        boolean filled = items.data != null && !items.data.isEmpty();
        binding.reviewList.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (items.isLoading()) {
            binding.reviewState.showLoading();
        } else if (items.error != null) {
            binding.reviewState.showError(items.error, viewModel::reload);
        } else if (!filled) {
            binding.reviewState.showEmpty(R.string.reviews_empty);
        } else {
            binding.reviewState.hide();
        }
        if (items.data != null) {
            adapter.submitList(items.data);
        }
    }
}
