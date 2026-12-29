package com.example.goodphone.ui.review;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.databinding.ItemReviewBinding;
import com.example.goodphone.domain.Timestamps;

class ReviewAdapter extends ListAdapter<Review, ReviewAdapter.Holder> {
    interface Listener {
        void onDelete(@NonNull Review review);

        void onReply(@NonNull Review review);
    }

    private static final DiffUtil.ItemCallback<Review> DIFF = new DiffUtil.ItemCallback<Review>() {
        @Override
        public boolean areItemsTheSame(@NonNull Review one, @NonNull Review other) {
            return one.id.equals(other.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Review one, @NonNull Review other) {
            return one.hasSameContent(other);
        }
    };

    private final boolean staff;
    private final Listener listener;

    ReviewAdapter(boolean staff, @NonNull Listener listener) {
        super(DIFF);
        this.staff = staff;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemReviewBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemReviewBinding binding;

        Holder(@NonNull ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Review review) {
            String time = Timestamps.format(review.updatedAt);
            binding.tvAuthor.setText(review.authorName);
            binding.ratingStars.setRating(review.rating);
            binding.tvTime.setText(review.isEdited()
                    ? itemView.getResources().getString(R.string.review_edited, time) : time);
            binding.tvComment.setText(review.comment);
            binding.tvComment.setVisibility(review.hasComment() ? View.VISIBLE : View.GONE);
            binding.tvProduct.setVisibility(review.product == null ? View.GONE : View.VISIBLE);
            binding.tvProduct.setText(review.product == null ? null : review.product.name);
            binding.tvReply.setVisibility(review.reply == null ? View.GONE : View.VISIBLE);
            binding.tvReply.setText(itemView.getResources()
                    .getString(R.string.review_reply_shown, review.replyText()));
            binding.btnReply.setVisibility(staff ? View.VISIBLE : View.GONE);
            binding.btnReply.setText(
                    review.reply == null ? R.string.review_reply : R.string.review_reply_edit);
            binding.btnReply.setOnClickListener(view -> listener.onReply(review));
            binding.btnDelete.setVisibility(staff ? View.VISIBLE : View.GONE);
            binding.btnDelete.setOnClickListener(view -> listener.onDelete(review));
        }
    }
}
