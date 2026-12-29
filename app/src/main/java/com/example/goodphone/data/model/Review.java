package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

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
                && Objects.equals(authorName, other.authorName)
                && Objects.equals(updatedAt, other.updatedAt);
    }
}
