package com.example.goodphone.data.model;

import androidx.annotation.Nullable;

/** Body of a request that writes a review. */
public class ReviewInput {
    public final int rating;
    public final String comment;

    public ReviewInput(int rating, @Nullable String comment) {
        this.rating = rating;
        String text = comment == null ? "" : comment.trim();
        this.comment = text.isEmpty() ? null : text;
    }
}
