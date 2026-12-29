package com.example.goodphone.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/** What a customer thinks of a product they received. */
public class Review {
    public String id;
    public int rating;
    /** Empty when the customer only gave stars. */
    public String comment;
    public String authorName;
    public String createdAt;
    public String updatedAt;
    /** Null while the shop has not answered. */
    @Nullable
    public ReviewReply reply;
    /** Named only in the staff list, which spans all products. */
    @Nullable
    public ProductSummary product;

    /** What the shop answered, empty without an answer. */
    @NonNull
    public String replyText() {
        return reply == null ? "" : reply.text;
    }

    public boolean hasComment() {
        return comment != null && !comment.isEmpty();
    }

    public boolean isEdited() {
        return !Objects.equals(createdAt, updatedAt);
    }

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull Review other) {
        return rating == other.rating
                && Objects.equals(comment, other.comment)
                && replyText().equals(other.replyText())
                && Objects.equals(authorName, other.authorName)
                && Objects.equals(updatedAt, other.updatedAt);
    }
}
